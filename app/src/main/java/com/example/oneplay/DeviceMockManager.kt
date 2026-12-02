package com.example.oneplay

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.lang.reflect.Proxy

enum class MockDeviceType(
    val label: String,
    val payloadDevice: String,
    val resolution: String
) {
    AUTO("Auto (Real)", "android_mobile", "1920x720"),
    MOBILE("Mobile", "android_mobile", "1920x720"),
    TV("Android TV", "android_tv", "1920x1080"),
    AUTOMOTIVE("Automotive", "android_auto", "1920x720")
}

object DeviceMockManager {
    private const val TAG = "DeviceMockManager"

    var currentMock: MockDeviceType = MockDeviceType.AUTO
        private set

    private var isHooked = false
    private var originalIPackageManager: Any? = null
    private var packageManagerField: Field? = null

    /**
     * Unseals hidden APIs and installs dynamic proxies on IPackageManager and UiModeManager
     * so that hasSystemFeature and getCurrentModeType return mocked device results.
     */
    fun init(context: Context) {
        try {
            currentMock = SessionPreferences.getMockDevice(context)
        } catch (_: Throwable) {}
        if (isHooked) return
        try {
            unsealHiddenApi()
            hookPackageManager(context.applicationContext)
            hookUiModeManager(context.applicationContext)
            isHooked = true
            Log.d(TAG, "DeviceMockManager initialized with mock=$currentMock and hooked successfully.")
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to initialize DeviceMockManager hooks: ${t.message}", t)
        }
    }

    fun setMock(context: Context, type: MockDeviceType) {
        currentMock = type
        try {
            SessionPreferences.setMockDevice(context, type)
        } catch (_: Throwable) {}
        if (!isHooked) {
            init(context)
        }
        Log.d(TAG, "Switched device mock to: ${type.name} (${type.payloadDevice})")
    }

    fun isTvMode(context: Context): Boolean {
        return when (currentMock) {
            MockDeviceType.AUTO -> `in`.oneplay.backend.utils.hardware.DeviceUtils.isTv(context)
            MockDeviceType.TV -> true
            MockDeviceType.AUTOMOTIVE, MockDeviceType.MOBILE -> false
        }
    }

    fun getEffectivePayloadDevice(context: Context): String {
        return when (currentMock) {
            MockDeviceType.AUTO -> {
                if (`in`.oneplay.backend.utils.hardware.DeviceUtils.isTv(context)) "android_tv"
                else if (`in`.oneplay.backend.utils.hardware.DeviceUtils.isAutomotive(context)) "android_auto"
                else "android_mobile"
            }
            MockDeviceType.TV -> "android_tv"
            MockDeviceType.AUTOMOTIVE -> "android_auto"
            MockDeviceType.MOBILE -> "android_mobile"
        }
    }

    fun getEffectiveResolution(context: Context): String {
        return when (currentMock) {
            MockDeviceType.AUTO -> if (`in`.oneplay.backend.utils.hardware.DeviceUtils.isTv(context)) "1920x1080" else "1920x720"
            MockDeviceType.TV -> "1920x1080"
            MockDeviceType.AUTOMOTIVE, MockDeviceType.MOBILE -> "1920x720"
        }
    }

    private fun hookPackageManager(context: Context) {
        try {
            val pm = context.packageManager
            val pmClass = pm.javaClass

            var field: Field? = null
            var clazz: Class<*>? = pmClass
            while (clazz != null && field == null) {
                try {
                    field = clazz.getDeclaredField("mPM")
                } catch (_: NoSuchFieldException) {
                    clazz = clazz.superclass
                }
            }

            if (field == null) {
                Log.w(TAG, "Could not find mPM field in ${pmClass.name}")
                return
            }

            field.isAccessible = true
            val originalPM = field.get(pm) ?: return
            originalIPackageManager = originalPM
            packageManagerField = field

            val interfaces = getAllInterfaces(originalPM.javaClass)
            val proxy = Proxy.newProxyInstance(
                pmClass.classLoader,
                interfaces
            ) { _, method, args ->
                if (method.name == "hasSystemFeature") {
                    val featureName = args?.getOrNull(0) as? String
                    val mocked = mockSystemFeature(featureName)
                    if (mocked != null) {
                        return@newProxyInstance mocked
                    }
                }
                try {
                    method.invoke(originalPM, *(args ?: emptyArray()))
                } catch (e: java.lang.reflect.InvocationTargetException) {
                    throw e.targetException
                }
            }

            field.set(pm, proxy)
            Log.d(TAG, "Successfully installed PackageManager mPM proxy.")
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to hook PackageManager: ${t.message}", t)
        }
    }

    private fun hookUiModeManager(context: Context) {
        try {
            val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) ?: return
            val clazz = uiModeManager.javaClass

            var field: Field? = null
            var curr: Class<*>? = clazz
            while (curr != null && field == null) {
                try {
                    field = curr.getDeclaredField("mService")
                } catch (_: NoSuchFieldException) {
                    curr = curr.superclass
                }
            }

            if (field == null) return
            field.isAccessible = true
            val originalService = field.get(uiModeManager) ?: return

            val interfaces = getAllInterfaces(originalService.javaClass)
            val proxy = Proxy.newProxyInstance(
                clazz.classLoader,
                interfaces
            ) { _, method, args ->
                if (method.name == "getCurrentModeType") {
                    when (currentMock) {
                        MockDeviceType.TV -> return@newProxyInstance 4 // Configuration.UI_MODE_TYPE_TELEVISION
                        MockDeviceType.AUTOMOTIVE -> return@newProxyInstance 3 // Configuration.UI_MODE_TYPE_CAR
                        MockDeviceType.MOBILE -> return@newProxyInstance 1 // Configuration.UI_MODE_TYPE_NORMAL
                        MockDeviceType.AUTO -> {}
                    }
                }
                try {
                    method.invoke(originalService, *(args ?: emptyArray()))
                } catch (e: java.lang.reflect.InvocationTargetException) {
                    throw e.targetException
                }
            }

            field.set(uiModeManager, proxy)
            Log.d(TAG, "Successfully installed UiModeManager mService proxy.")
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to hook UiModeManager: ${t.message}", t)
        }
    }

    private fun mockSystemFeature(featureName: String?): Boolean? {
        if (featureName == null || currentMock == MockDeviceType.AUTO) return null

        return when (currentMock) {
            MockDeviceType.TV -> when (featureName) {
                "android.software.leanback",
                "amazon.hardware.fire_tv" -> true
                "android.hardware.type.automotive" -> false
                "android.hardware.touchscreen" -> false
                else -> null
            }
            MockDeviceType.AUTOMOTIVE -> when (featureName) {
                "android.hardware.type.automotive" -> true
                "android.software.leanback",
                "amazon.hardware.fire_tv" -> false
                "android.hardware.touchscreen" -> true
                else -> null
            }
            MockDeviceType.MOBILE -> when (featureName) {
                "android.software.leanback",
                "amazon.hardware.fire_tv",
                "android.hardware.type.automotive" -> false
                "android.hardware.touchscreen" -> true
                else -> null
            }
            MockDeviceType.AUTO -> null
        }
    }

    private fun getAllInterfaces(clazz: Class<*>): Array<Class<*>> {
        val result = mutableSetOf<Class<*>>()
        var c: Class<*>? = clazz
        while (c != null) {
            result.addAll(c.interfaces)
            c = c.superclass
        }
        return result.toTypedArray()
    }

    private fun unsealHiddenApi() {
        try {
            val forName = Class::class.java.getDeclaredMethod("forName", String::class.java)
            val getDeclaredMethod = Class::class.java.getDeclaredMethod(
                "getDeclaredMethod",
                String::class.java,
                arrayOf<Class<*>>()::class.java
            )
            val vmRuntimeClass = forName.invoke(null, "dalvik.system.VMRuntime") as Class<*>
            val getRuntime = getDeclaredMethod.invoke(vmRuntimeClass, "getRuntime", null) as Method
            val vmRuntime = getRuntime.invoke(null)
            val setHiddenApiExemptions = getDeclaredMethod.invoke(
                vmRuntimeClass,
                "setHiddenApiExemptions",
                arrayOf(Array<String>::class.java)
            ) as Method
            setHiddenApiExemptions.invoke(vmRuntime, arrayOf("L"))
        } catch (t: Throwable) {
            Log.w(TAG, "Hidden API unseal warning: ${t.message}")
        }
    }

    fun getStatus(context: Context): String {
        return try {
            val isTv = `in`.oneplay.backend.utils.hardware.DeviceUtils.isTv(context)
            val isAuto = `in`.oneplay.backend.utils.hardware.DeviceUtils.isAutomotive(context)
            val devType = `in`.oneplay.backend.utils.hardware.DeviceUtils.getDeviceType(context)
            val clientType = `in`.oneplay.backend.utils.hardware.DeviceUtils.getClientType(context)
            "Type=$devType | Client=$clientType | TV=$isTv | Auto=$isAuto"
        } catch (e: Throwable) {
            "SDK: ${e.message}"
        }
    }
}

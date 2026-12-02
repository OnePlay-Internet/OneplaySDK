//package com.example.oneplay;
//
//
//import static android.view.MotionEvent.BUTTON_SECONDARY;
//import static androidx.core.view.ViewCompat.setPointerIcon;
//import static in.oneplay.MainActivity.deeplinking;
//import static in.oneplay.nvstream.http.NvHTTP.DEFAULT_HTTP_PORT;
//import static in.oneplay.utils.PrimeOSDetector.isPrimeOS;
//
//import android.annotation.SuppressLint;
//import android.annotation.TargetApi;
//import android.app.Activity;
//import android.app.AlertDialog;
//import android.app.PictureInPictureParams;
//import android.app.Service;
//import android.content.ComponentName;
//import android.content.Context;
//import android.content.Intent;
//import android.content.ServiceConnection;
//import android.content.SharedPreferences;
//import android.content.pm.ActivityInfo;
//import android.content.pm.PackageManager;
//import android.content.res.Configuration;
//import android.graphics.Point;
//import android.graphics.Rect;
//import android.hardware.input.InputManager;
//import android.media.AudioManager;
//import android.net.ConnectivityManager;
//import android.net.Uri;
//import android.net.wifi.WifiManager;
//import android.os.Build;
//import android.os.Bundle;
//import android.os.Handler;
//import android.os.IBinder;
//import android.util.Base64;
//import android.util.DisplayMetrics;
//import android.util.Log;
//import android.util.Rational;
//import android.view.Display;
//import android.view.InputDevice;
//import android.view.KeyCharacterMap;
//import android.view.KeyEvent;
//import android.view.Menu;
//import android.view.MenuItem;
//import android.view.MotionEvent;
//import android.view.PointerIcon;
//import android.view.ScaleGestureDetector;
//import android.view.Surface;
//import android.view.SurfaceHolder;
//import android.view.View;
//import android.view.View.OnGenericMotionListener;
//import android.view.View.OnSystemUiVisibilityChangeListener;
//import android.view.View.OnTouchListener;
//import android.view.ViewGroup;
//import android.view.Window;
//import android.view.WindowManager;
//import android.widget.ImageButton;
//import android.widget.ImageView;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.RequiresApi;
//import androidx.appcompat.view.menu.MenuBuilder;
//import androidx.appcompat.widget.AppCompatImageButton;
//import androidx.core.view.PointerIconCompat;
//
//import org.json.JSONException;
//import org.xmlpull.v1.XmlPullParserException;
//
//import java.io.ByteArrayInputStream;
//import java.io.FileNotFoundException;
//import java.io.IOException;
//import java.io.UnsupportedEncodingException;
//import java.lang.reflect.InvocationTargetException;
//import java.lang.reflect.Method;
//import java.net.UnknownHostException;
//import java.security.cert.CertificateException;
//import java.security.cert.CertificateFactory;
//import java.security.cert.X509Certificate;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Collections;
//import java.util.Comparator;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Locale;
//import java.util.Map;
//import java.util.Timer;
//import java.util.TimerTask;
//import java.util.concurrent.atomic.AtomicInteger;
//import java.util.function.BiConsumer;
//
//import in.oneplay.DeepLinkingActivity;
//import in.oneplay.LimeLog;
//import in.oneplay.adapter.RLMyAdapter;
//import in.oneplay.backend.AuthService;
//import in.oneplay.backend.NotificationInterface;
//import in.oneplay.backend.NotificationService;
//import in.oneplay.backend.UserSession;
//import in.oneplay.backend.countly.Event;
//import in.oneplay.backend.exit.ExitMessageResponse;
//import in.oneplay.backend.exit.ExitMessageService;
//import in.oneplay.backend.heartbeat.HeartbeatListener;
//import in.oneplay.backend.heartbeat.HeartbeatResponse;
//import in.oneplay.backend.heartbeat.HeartbeatService;
//import in.oneplay.backend.stream.ResponseModel;
//import in.oneplay.backend.stream.StreamAPIServices;
//import in.oneplay.backend.stream.StreamDataResponce;
//import in.oneplay.backend.stream.StreamRetrofitClient;
//import in.oneplay.backend.utils.hardware.DeviceUtils;
//import in.oneplay.backend.utils.hardware.NetworkUtils;
//import in.oneplay.binding.PlatformBinding;
//import in.oneplay.binding.audio.AndroidAudioRenderer;
//import in.oneplay.binding.crypto.AndroidCryptoProvider;
//import in.oneplay.binding.input.ControllerHandler;
//import in.oneplay.binding.input.ControllerListener;
//import in.oneplay.binding.input.KeyboardTranslator;
//import in.oneplay.binding.input.capture.InputCaptureManager;
//import in.oneplay.binding.input.capture.InputCaptureProvider;
//import in.oneplay.binding.input.driver.UsbDriverService;
//import in.oneplay.binding.input.evdev.EvdevListener;
//import in.oneplay.binding.input.touch.AbsoluteTouchContext;
//import in.oneplay.binding.input.touch.RelativeTouchContext;
//import in.oneplay.binding.input.touch.TouchContext;
//import in.oneplay.binding.input.virtual_controller.VirtualController;
//import in.oneplay.binding.video.CrashListener;
//import in.oneplay.binding.video.MediaCodecDecoderRenderer;
//import in.oneplay.binding.video.MediaCodecHelper;
//import in.oneplay.binding.video.PerfOverlayListener;
//import in.oneplay.nvstream.NvConnection;
//import in.oneplay.nvstream.NvConnectionListener;
//import in.oneplay.nvstream.StreamConfiguration;
//import in.oneplay.nvstream.http.ComputerDetails;
//import in.oneplay.nvstream.http.HostHttpResponseException;
//import in.oneplay.nvstream.http.NvApp;
//import in.oneplay.nvstream.input.KeyboardPacket;
//import in.oneplay.nvstream.input.MouseButtonPacket;
//import in.oneplay.nvstream.jni.MoonBridge;
//import in.oneplay.preferences.GlPreferences;
//import in.oneplay.preferences.PreferenceConfiguration;
//import in.oneplay.sdk.OnePlayResponseData;
//import in.oneplay.sdk.OneplayGame;
//import in.oneplay.sdk.OneplayGameFactory;
//import in.oneplay.sdk.OneplayGameSessionListener;
//import in.oneplay.ui.GameGestures;
//import in.oneplay.ui.StreamView;
//import in.oneplay.utils.DisplayUtils;
//import in.oneplay.utils.ServerHelper;
//import in.oneplay.utils.UiHelper;
//import io.sentry.Sentry;
//import io.sentry.SentryEvent;
//import okhttp3.MultipartBody;
//import retrofit2.Call;
//import retrofit2.Callback;
//import retrofit2.Response;
//
//public class GameCus extends Activity implements SurfaceHolder.Callback,
//        OnGenericMotionListener, OnTouchListener, NvConnectionListener, EvdevListener,
//        OnSystemUiVisibilityChangeListener, GameGestures, StreamView.InputCallbacks,
//        PerfOverlayListener, UsbDriverService.UsbDriverStateListener, View.OnKeyListener,
//        ControllerListener, HeartbeatListener, View.OnClickListener, RLMyAdapter.OnItemClickListener, NotificationInterface {
//    private static final long HEARTBEAT_LTL_NOTIFICATION_POLICY = 60 * 5L; // 5 minutes left
//
//    private int lastButtonState = 0;
//    private ScaleGestureDetector scaleGestureDetector;
//
//
//    // Only 2 touches
//    private final TouchContext[] touchContextMap = new TouchContext[2];
//    private long threeFingerDownTime = 0;
//    private static final long SHOW_MENU_CLICK_INTERVAL = 1000;
//    private static final int SHOW_MENU_MAX_CLICKS = 3;
//    private long showMenuStartIntervalTime;
//    private int showMenuClicksCount = 1;
//
//    private static final int REFERENCE_HORIZ_RES = 1280;
//    private static final int REFERENCE_VERT_RES = 720;
//
//    private static final int STYLUS_DOWN_DEAD_ZONE_DELAY = 100;
//    private static final int STYLUS_DOWN_DEAD_ZONE_RADIUS = 20;
//
//    private static final int STYLUS_UP_DEAD_ZONE_DELAY = 150;
//    private static final int STYLUS_UP_DEAD_ZONE_RADIUS = 50;
//
//    private static final int THREE_FINGER_TAP_THRESHOLD = 300;
//    private static final int TWO_FINGER_TAP_THRESHOLD = 250;
//    //We shouldn't use local variable to this
//    private static int gamepadPressedDpadButton = 0;
//
//    private ControllerHandler controllerHandler;
//    private KeyboardTranslator keyboardTranslator;
//    private VirtualController virtualController;
//
//    private PreferenceConfiguration prefConfig;
//    private SharedPreferences tombstonePrefs;
//
//    private NvConnection conn;
//    private boolean displayedFailureDialog = false;
//    private boolean connecting = false;
//    private boolean connected = false;
//    private boolean autoEnterPip = false;
//    private boolean surfaceCreated = false;
//    private boolean attemptedConnection = false;
//    private int suppressPipRefCount = 0;
//    private String pcName;
//    private String appName;
//    private float desiredRefreshRate;
//
//    private InputCaptureProvider inputCaptureProvider;
//    private int modifierFlags = 0;
//    private boolean grabbedInput = true;
//    private boolean grabComboDown = false;
//    private StreamView streamView;
//    private long lastAbsTouchUpTime = 0;
//    private long lastAbsTouchDownTime = 0;
//    private float lastAbsTouchUpX, lastAbsTouchUpY;
//    private float lastAbsTouchDownX, lastAbsTouchDownY;
//
//
//    private MediaCodecDecoderRenderer decoderRenderer;
//    private boolean reportedCrash;
//
//    private WifiManager.WifiLock highPerfWifiLock;
//    private WifiManager.WifiLock lowLatencyWifiLock;
//
//    private boolean isNeedRefresh = false;
//
//    private boolean connectedToUsbDriverService = false;
//
//    private static final long IDLE_TIMEOUT = 5 * 60 * 1000; // 5 minutes in milliseconds
//    private Handler idleHandler;
//    private Runnable idleRunnable;
//
//    private float initialTouchX;
//    private float initialTouchY;
//
//
//
//    public boolean controllerConnectedFlag = false;
//
//    private ServiceConnection usbDriverServiceConnection = new ServiceConnection() {
//        @Override
//        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
//            UsbDriverService.UsbDriverBinder binder = (UsbDriverService.UsbDriverBinder) iBinder;
//            binder.setListener(controllerHandler);
//            binder.setStateListener(GameCus.this);
//            binder.start();
//            connectedToUsbDriverService = true;
//        }
//
//        @Override
//        public void onServiceDisconnected(ComponentName componentName) {
//            connectedToUsbDriverService = false;
//        }
//    };
//
//    private Intent currentIntent;
//    private HeartbeatService heartbeatService;
//    private NotificationService notificationService;
//    private Event.QuitReason quitReason = Event.QuitReason.userAction;
//    private TextView performanceOverlayView;
//    private View performanceOverlayBg;
//    public static final String EXTRA_HOST = "Host";
//    public static final String EXTRA_PORT = "Port";
//    public static final String EXTRA_HTTPS_PORT = "HttpsPort";
//    public static final String EXTRA_APP_NAME = "AppName";
//    public static final String EXTRA_APP_ID = "AppId";
//    public static final String EXTRA_UNIQUE_ID = "UniqueId";
//    public static final String EXTRA_PC_UUID = "UUID";
//    public static final String EXTRA_PC_NAME = "PcName";
//    public static final String EXTRA_APP_HDR = "HDR";
//    public static final String EXTRA_SERVER_CERT = "ServerCert";
//    public static final String EXTRA_SESSION_KEY = "SessionKey";
//    public static final String EXTRA_USER_ID = "UserID";
//
//
//    public static final String STREAM_STOP = "STREAM_STOP";
//    public static final String STREAM_START = "STREAM_START";
//    public static final String STREAM_RUNNING = "STREAM_RUNNING";
//    public static final String STREAM_OFFLINE = "STREAM_OFFLINE";
//    public String stream_status = "";
//
//    public int streamSelectedbyRadioButton = -1;
//    private AppCompatImageButton logoutButton;
//    private boolean isScrolling = false;
//    private ImageView progressBar;
//    private ViewGroup actualRootContainer;
//    float cursorX = -1;
//    float cursorY = -1;
//    float lastScreenX = -1;
//    float lastScreenY = -1;
//
//    //3# fix touchpad android 15 (Fix tap)
//    private static final long TAP_TIMEOUT_MS = 200;
//    private static final float TAP_SLOP_PX = 10f;
//    private static final long DOUBLE_TAP_TIMEOUT = 250;
//    private long lastEventTime = System.currentTimeMillis();
//    private long lastTapTime = 0;
//    private boolean doubleTapActive = false;
//
//    private float lastScrollX = 0f;
//    private float lastScrollY = 0f;
//    private static final float SCROLL_SENSITIVITY = 1.9f;
//    private long lastScrollEventTime = -1;
//
//    private boolean ignoreNextMoveAfterScroll = false;
//
//    private long lastDownTime = 0;
//    private long lastMoveTime = 0;
//    private boolean dragPending = false;
//    private boolean mouseDownSent = false;
//    private float downX, downY;
//    private boolean maybeTap = false;
//    private boolean twoFingerMaybeTap = false;
//    private long lastTwoFingerDownTime = 0L;
//    private float lastTwoFingerDownX = 0f;
//    private float lastTwoFingerDownY = 0f;
//    private long doubleTapDragStartTime = 0;
//    private static final float TWO_FINGER_TAP_SLOP_PX = 24f; // tunable
//    private boolean isDraggingActive = false;
//    private boolean ignoreTapEvent = false;
//
//    @RequiresApi(api = Build.VERSION_CODES.N)
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        scaleGestureDetector = new ScaleGestureDetector(this, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
//
//
//            @Override
//            public boolean onScale(@NonNull ScaleGestureDetector detector) {
//                float scaleFactor = detector.getScaleFactor();
//                Log.i("aa", " onScale scaleFactor = " + scaleFactor);
//                float focusX = detector.getFocusX(); // Focus point X
//                float focusY = detector.getFocusY(); // Focus point Y
//                sendPinchZoomEvent(focusX, focusY);
//                Log.i("aa" , "onScale -- ");
//                return true;
//            }
//
//            @Override
//            public boolean onScaleBegin(@NonNull ScaleGestureDetector detector) {
//                Log.i("aa", " onScale Begin = ");
//                return true;
//            }
//
//            @Override
//            public void onScaleEnd(@NonNull ScaleGestureDetector detector) {
//                Log.i("aa", " onScale End = ");
//            }
//        });
//
//        new Thread(() -> {
//            // Force a keypair to be generated early to avoid discovery delays
//            new AndroidCryptoProvider(GameCus.this).getClientCertificate();
//        }).start();
//
//        String decodingSupport = DisplayUtils.getVideoDecodingSupport(this);
//
//        Log.d("device =====", decodingSupport);
//
//        currentIntent = getIntent();
//
//
//        UiHelper.setLocale(this);
//
//        // We don't want a title bar
//        requestWindowFeature(Window.FEATURE_NO_TITLE);
//
//        // Full-screen
//        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
//
//        // If we're going to use immersive mode, we want to have
//        // the entire screen
//        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
//            getWindow().getDecorView().setSystemUiVisibility(
//                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
//                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
//                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
//
//            getWindow().addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
//        }
//
//        // Listen for UI visibility events
//        getWindow().getDecorView().setOnSystemUiVisibilityChangeListener(this);
//        // Change volume button behavior
//        setVolumeControlStream(AudioManager.STREAM_MUSIC);
//
//        // Inflate the content
//        setContentView(R.layout.activity_game);
//
//        // Start the spinner
//        //spinner = SpinnerDialog.displayDialog(this, getResources().getString(in.oneplay.R.string.conn_establishing_title),
//        //        getResources().getString(in.oneplay.R.string.conn_establishing_msg), true);
//
//        // Read the stream preferences
//        prefConfig = PreferenceConfiguration.readPreferences(this);
//        tombstonePrefs = GameCus.this.getSharedPreferences("DecoderTombstone", 0);
//        performanceOverlayView = findViewById(R.id.performanceOverlay);
//        performanceOverlayBg = findViewById(R.id.performanceOverlayBg);
//        if (prefConfig.enablePerfOverlay) {
//            performanceOverlayView.setVisibility(View.VISIBLE);
//            performanceOverlayBg.setVisibility(View.VISIBLE);
//        }
//        // Enter landscape unless we're on a square screen
//        setPreferredOrientationForCurrentDisplay();
//
//        if (prefConfig.stretchVideo || shouldIgnoreInsetsForResolution(prefConfig.width, prefConfig.height)) {
//            // Allow the activity to layout under notches if the fill-screen option
//            // was turned on by the user or it's a full-screen native resolution
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//                getWindow().getAttributes().layoutInDisplayCutoutMode =
//                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
//            }
//            else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
//                getWindow().getAttributes().layoutInDisplayCutoutMode =
//                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
//            }
//        }
//
//        // Listen for non-touch events on the game surface
//        streamView = findViewById(R.id.surfaceView);
//        logoutButton = findViewById(R.id.logout);
//        logoutButton.setOnClickListener(this);
//        streamView.setOnGenericMotionListener(this);
//        logoutButton.setOnGenericMotionListener(this);
//        streamView.setOnKeyListener(this);
//        streamView.setInputCallbacks(this);
//        setPointerIcon(logoutButton, PointerIconCompat.getSystemIcon(this, PointerIcon.TYPE_ARROW));
//
//        // Listen for touch events on the background touch view to enable trackpad mode
//        // to work on areas outside of the StreamView itself. We use a separate View
//        // for this rather than just handling it at the Activity level, because that
//        // allows proper touch splitting, which the OSC relies upon.
//        View backgroundTouchView = findViewById(R.id.backgroundTouchView);
//        backgroundTouchView.setOnTouchListener(this);
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            // Request unbuffered input event dispatching for all input classes we handle here.
//            // Without this, input events are buffered to be delivered in lock-step with VBlank,
//            // artificially increasing input latency while streaming.
//            streamView.requestUnbufferedDispatch(
//                    InputDevice.SOURCE_CLASS_BUTTON | // Keyboards
//                            InputDevice.SOURCE_CLASS_JOYSTICK | // Gamepads
//                            InputDevice.SOURCE_CLASS_POINTER | // Touchscreens and mice (w/o pointer capture)
//                            InputDevice.SOURCE_CLASS_POSITION | // Touchpads
//                            InputDevice.SOURCE_CLASS_TRACKBALL // Mice (pointer capture)
//            );
//            backgroundTouchView.requestUnbufferedDispatch(
//                    InputDevice.SOURCE_CLASS_BUTTON | // Keyboards
//                            InputDevice.SOURCE_CLASS_JOYSTICK | // Gamepads
//                            InputDevice.SOURCE_CLASS_POINTER | // Touchscreens and mice (w/o pointer capture)
//                            InputDevice.SOURCE_CLASS_POSITION | // Touchpads
//                            InputDevice.SOURCE_CLASS_TRACKBALL // Mice (pointer capture)
//            );
//        }
//
//        inputCaptureProvider = InputCaptureManager.getInputCaptureProvider(this, this);
//        inputCaptureProvider.hideCursor();
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            streamView.setOnCapturedPointerListener(new View.OnCapturedPointerListener() {
//                @Override
//                public boolean onCapturedPointer(View view, MotionEvent motionEvent) {
//                    return handleMotionEvent(view, motionEvent);
//                }
//            });
//        }
//
//        gameInitializerNewMethod();
//
//        heartbeatService = HeartbeatService.getInstance();
//        heartbeatService.addHeartbeatListener(this);
//        notificationService = new NotificationService(this, this);
//
//        // The connection will be started when the surface gets created
//        streamView.getHolder().addCallback(this);
//
//
//
//        // ideal screen for 10 min
//        // Initialize the Handler and Runnable
//
//        // Set up touch listener to reset the idle timer
//        View rootView = findViewById(android.R.id.content);
//        rootView.setOnTouchListener(new View.OnTouchListener() {
//
//            @Override
//            public boolean onTouch(View v, MotionEvent event) {
//                // Reset the idle timer
//                //Log.d("Toast..", "Display touch...");
//
//                //resetIdleTimer();
//
//                return false;
//            }
//        });
//
//
//        // Start the idle timer
//        //startIdleTimer();
//
//
//        //Stream data
////        apiCallForStream();
//
//    }
//
//    private byte getLiTouchTypeFromEvent(MotionEvent event) {
//        switch (event.getActionMasked()) {
//            case MotionEvent.ACTION_DOWN:
//            case MotionEvent.ACTION_POINTER_DOWN:
//                return MoonBridge.LI_TOUCH_EVENT_DOWN;
//
//            case MotionEvent.ACTION_UP:
//            case MotionEvent.ACTION_POINTER_UP:
//                if ((event.getFlags() & MotionEvent.FLAG_CANCELED) != 0) {
//                    return MoonBridge.LI_TOUCH_EVENT_CANCEL;
//                }
//                else {
//                    return MoonBridge.LI_TOUCH_EVENT_UP;
//                }
//
//            case MotionEvent.ACTION_MOVE:
//                return MoonBridge.LI_TOUCH_EVENT_MOVE;
//
//            case MotionEvent.ACTION_CANCEL:
//                // ACTION_CANCEL applies to *all* pointers in the gesture, so it maps to CANCEL_ALL
//                // rather than CANCEL. For a single pointer cancellation, that's indicated via
//                // FLAG_CANCELED on a ACTION_POINTER_UP.
//                // https://developer.android.com/develop/ui/views/touch-and-input/gestures/multi
//                return MoonBridge.LI_TOUCH_EVENT_CANCEL_ALL;
//
//            case MotionEvent.ACTION_HOVER_ENTER:
//            case MotionEvent.ACTION_HOVER_MOVE:
//                return MoonBridge.LI_TOUCH_EVENT_HOVER;
//
//            case MotionEvent.ACTION_HOVER_EXIT:
//                return MoonBridge.LI_TOUCH_EVENT_HOVER_LEAVE;
//
//            case MotionEvent.ACTION_BUTTON_PRESS:
//            case MotionEvent.ACTION_BUTTON_RELEASE:
//                return MoonBridge.LI_TOUCH_EVENT_BUTTON_ONLY;
//
//            default:
//                return -1;
//        }
//    }
//
//    private float[] getStreamViewRelativeNormalizedXY(View view, MotionEvent event, int pointerIndex) {
//        float normalizedX = event.getX(pointerIndex);
//        float normalizedY = event.getY(pointerIndex);
//
//        // For the containing background view, we must subtract the origin
//        // of the StreamView to get video-relative coordinates.
//        if (view != streamView) {
//            normalizedX -= streamView.getX();
//            normalizedY -= streamView.getY();
//        }
//
//        normalizedX = Math.max(normalizedX, 0.0f);
//        normalizedY = Math.max(normalizedY, 0.0f);
//
//        normalizedX = Math.min(normalizedX, streamView.getWidth());
//        normalizedY = Math.min(normalizedY, streamView.getHeight());
//
//        normalizedX /= streamView.getWidth();
//        normalizedY /= streamView.getHeight();
//
//        return new float[] { normalizedX, normalizedY };
//    }
//
//    private static float normalizeValueInRange(float value, InputDevice.MotionRange range) {
//        return (value - range.getMin()) / range.getRange();
//    }
//
//    private static float getPressureOrDistance(MotionEvent event, int pointerIndex) {
//        InputDevice dev = event.getDevice();
//        switch (event.getActionMasked()) {
//            case MotionEvent.ACTION_HOVER_ENTER:
//            case MotionEvent.ACTION_HOVER_MOVE:
//            case MotionEvent.ACTION_HOVER_EXIT:
//                // Hover events report distance
//                if (dev != null) {
//                    InputDevice.MotionRange distanceRange = dev.getMotionRange(MotionEvent.AXIS_DISTANCE, event.getSource());
//                    if (distanceRange != null) {
//                        return normalizeValueInRange(event.getAxisValue(MotionEvent.AXIS_DISTANCE, pointerIndex), distanceRange);
//                    }
//                }
//                return 0.0f;
//
//            default:
//                // Other events report pressure
//                return event.getPressure(pointerIndex);
//        }
//    }
//
//    private static short getRotationDegrees(MotionEvent event, int pointerIndex) {
//        InputDevice dev = event.getDevice();
//        if (dev != null) {
//            if (dev.getMotionRange(MotionEvent.AXIS_ORIENTATION, event.getSource()) != null) {
//                short rotationDegrees = (short) Math.toDegrees(event.getOrientation(pointerIndex));
//                if (rotationDegrees < 0) {
//                    rotationDegrees += 360;
//                }
//                return rotationDegrees;
//            }
//        }
//        return MoonBridge.LI_ROT_UNKNOWN;
//    }
//
//    private static float[] polarToCartesian(float r, float theta) {
//        return new float[] { (float)(r * Math.cos(theta)), (float)(r * Math.sin(theta)) };
//    }
//
//    private static float cartesianToR(float[] point) {
//        return (float)Math.sqrt(Math.pow(point[0], 2) + Math.pow(point[1], 2));
//    }
//
//    private float[] getStreamViewNormalizedContactArea(MotionEvent event, int pointerIndex) {
//        float orientation;
//
//        // If the orientation is unknown, we'll just assume it's at a 45 degree angle and scale it by
//        // X and Y scaling factors evenly.
//        if (event.getDevice() == null || event.getDevice().getMotionRange(MotionEvent.AXIS_ORIENTATION, event.getSource()) == null) {
//            orientation = (float)(Math.PI / 4);
//        }
//        else {
//            orientation = event.getOrientation(pointerIndex);
//        }
//
//        float contactAreaMajor, contactAreaMinor;
//        switch (event.getActionMasked()) {
//            // Hover events report the tool size
//            case MotionEvent.ACTION_HOVER_ENTER:
//            case MotionEvent.ACTION_HOVER_MOVE:
//            case MotionEvent.ACTION_HOVER_EXIT:
//                contactAreaMajor = event.getToolMajor(pointerIndex);
//                contactAreaMinor = event.getToolMinor(pointerIndex);
//                break;
//
//            // Other events report contact area
//            default:
//                contactAreaMajor = event.getTouchMajor(pointerIndex);
//                contactAreaMinor = event.getTouchMinor(pointerIndex);
//                break;
//        }
//
//        // The contact area major axis is parallel to the orientation, so we simply convert
//        // polar to cartesian coordinates using the orientation as theta.
//        float[] contactAreaMajorCartesian = polarToCartesian(contactAreaMajor, orientation);
//
//        // The contact area minor axis is perpendicular to the contact area major axis (and thus
//        // the orientation), so rotate the orientation angle by 90 degrees.
//        float[] contactAreaMinorCartesian = polarToCartesian(contactAreaMinor, (float)(orientation + (Math.PI / 2)));
//
//        // Normalize the contact area to the stream view size
//        contactAreaMajorCartesian[0] = Math.min(Math.abs(contactAreaMajorCartesian[0]), streamView.getWidth()) / streamView.getWidth();
//        contactAreaMinorCartesian[0] = Math.min(Math.abs(contactAreaMinorCartesian[0]), streamView.getWidth()) / streamView.getWidth();
//        contactAreaMajorCartesian[1] = Math.min(Math.abs(contactAreaMajorCartesian[1]), streamView.getHeight()) / streamView.getHeight();
//        contactAreaMinorCartesian[1] = Math.min(Math.abs(contactAreaMinorCartesian[1]), streamView.getHeight()) / streamView.getHeight();
//
//        // Convert the normalized values back into polar coordinates
//        return new float[] { cartesianToR(contactAreaMajorCartesian), cartesianToR(contactAreaMinorCartesian) };
//    }
//
//
//    private boolean sendTouchEventForPointer(View view, MotionEvent event, byte eventType, int pointerIndex) {
//        float[] normalizedCoords = getStreamViewRelativeNormalizedXY(view, event, pointerIndex);
//        float[] normalizedContactArea = getStreamViewNormalizedContactArea(event, pointerIndex);
//        return conn.sendTouchEvent(eventType, event.getPointerId(pointerIndex),
//                normalizedCoords[0], normalizedCoords[1],
//                getPressureOrDistance(event, pointerIndex),
//                normalizedContactArea[0], normalizedContactArea[1],
//                getRotationDegrees(event, pointerIndex)) != MoonBridge.LI_ERR_UNSUPPORTED;
//    }
//
//    private boolean trySendTouchEvent(View view, MotionEvent event) {
//        byte eventType = getLiTouchTypeFromEvent(event);
//        if (eventType < 0) {
//            return false;
//        }
//
//        if (event.getActionMasked() == MotionEvent.ACTION_MOVE) {
//            // Move events may impact all active pointers
//            for (int i = 0; i < event.getPointerCount(); i++) {
//                if (!sendTouchEventForPointer(view, event, eventType, i)) {
//                    LimeLog.info("sendTouchEventForPointer false");
//                    return false;
//                }
//            }
//            return true;
//        }
//        else if (event.getPointerCount() != 2) {
//            // Cancel impacts all active pointers
//            LimeLog.info("sendTouchEventForPointer cancel");
//            return conn.sendTouchEvent(MoonBridge.LI_TOUCH_EVENT_CANCEL_ALL, 0,
//                    0, 0, 0, 0, 0,
//                    MoonBridge.LI_ROT_UNKNOWN) != MoonBridge.LI_ERR_UNSUPPORTED;
//        }
//        else {
//            LimeLog.info("sendTouchEventForPointer else");
//            // Up, Down, and Hover events are specific to the action index
//            return sendTouchEventForPointer(view, event, eventType, event.getActionIndex());
//        }
//    }
//
//
//    private void sendPinchZoomEvent(float focusX, float focusY) {
//        float pressureOrDistance = 1.0f;  // Default pressure, change if needed
//        float contactAreaMajor = 0.0f;  // Example value, adjust as needed
//        float contactAreaMinor = 0.0f;  // Example value, adjust as needed
//        short rotation = (short) 65535;  // Rotation if needed, use 0 if no rotation
//
//        conn.sendTouchEvent((byte) 3,0, focusX,focusY,pressureOrDistance, contactAreaMajor, contactAreaMinor, rotation);
//    }
//
//
//    private StreamAPIServices streamAPIServices;
//    public String streamAPIServicesPrefered = "";
//    ArrayList<StreamDataResponce> streamDataResponces = new ArrayList<StreamDataResponce>();
//
//    public int maxLengthForStream = 0;
//    public String maxLengthForStreamText = "";
//
//
//
//
//    public static ArrayList<StreamDataResponce> sortArrayListByBooleanField(ArrayList<StreamDataResponce> list) {
//        Collections.sort(list, new Comparator<StreamDataResponce>() {
//            @Override
//            public int compare(StreamDataResponce obj1, StreamDataResponce obj2) {
//                // Convert boolean values to integers for comparison
//                int bool1 = obj1.isIs_custom() ? 1 : 0;
//                int bool2 = obj2.isIs_custom() ? 1 : 0;
//                // Compare the integer values
//                return Integer.compare(bool1, bool2);
//            }
//        });
//
//        return list;
//    }
//
//    public void twoMinuteTimerForTrueStatus(){
//
//        try {
//            Timer timer = new Timer(false);
//            TimerTask timerTask = new TimerTask() {
//                @Override
//                public void run() {
//                    runOnUiThread(() -> {
//
//                        if(flagStreamStrted){
//                            //Toast.makeText(GameCus.this, "changes", Toast.LENGTH_SHORT).show();
//                            flagStreamStrted = false;
//                            stream_status = STREAM_START;
//                        }
//                    });
//
//                }
//            };
//            timer.schedule(timerTask, 200000, 200000);
//        } catch (Exception e) {
//            e.getMessage();
//        }
//
//
//    }
//
//
//
//    private void startIdleTimer() {
//        idleHandler.postDelayed(idleRunnable, IDLE_TIMEOUT);
//    }
//
//    private void resetIdleTimer() {
//        idleHandler.removeCallbacks(idleRunnable);
//    }
//
//    @Override
//    public void onUserInteraction() {
//        // Reset the idle timer when user interacts with the screen
//        //Log.d("Toast","Display touch");
//        //resetIdleTimer();
//
//        /*if (DeviceUtils.isTv(v.getContext())) {
//            visibilityChangeMainPopUpTV(false);
//            visibilityChangeAdvPopUpTV(false);
//        } else {*/
//           /* if(mainPopupVisibilityflag){
//                visibilityChangeMainPopUp(false);
//            }
//            if(mainMenuPopupVisibilityflag){
//                visibilityChangeAdvPopUp(false);
//            }*/
//
//        //}
//        //changeVisibilityStreamPopupReport(false, false, false);
//
//    }
//
//    private void setPreferredOrientationForCurrentDisplay() {
//        Display display = getWindowManager().getDefaultDisplay();
//
//        // For semi-square displays, we use more complex logic to determine which orientation to use (if any)
//        if (PreferenceConfiguration.isSquarishScreen(display)) {
//            int desiredOrientation = Configuration.ORIENTATION_UNDEFINED;
//
//            // OSC doesn't properly support portrait displays, so don't use it in portrait mode by default
//            if (prefConfig.onscreenController) {
//                desiredOrientation = Configuration.ORIENTATION_LANDSCAPE;
//            }
//
//            // For native resolution, we will lock the orientation to the one that matches the specified resolution
//            if (PreferenceConfiguration.isNativeResolution(prefConfig.width, prefConfig.height)) {
//                if (prefConfig.width > prefConfig.height) {
//                    desiredOrientation = Configuration.ORIENTATION_LANDSCAPE;
//                } else {
//                    desiredOrientation = Configuration.ORIENTATION_PORTRAIT;
//                }
//            }
//
//            if (desiredOrientation == Configuration.ORIENTATION_LANDSCAPE) {
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
//                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE);
//                }
//                else {
//                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
//                }
//            }
//            else if (desiredOrientation == Configuration.ORIENTATION_PORTRAIT) {
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
//                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT);
//                }
//                else {
//                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT);
//                }
//            }
//            else {
//                // If we don't have a reason to lock to portrait or landscape, allow any orientation
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
//                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_USER);
//                }
//                else {
//                    setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR);
//                }
//            }
//        }
//        else {
//            // For regular displays, we always request landscape
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
//                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE);
//            }
//            else {
//                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
//            }
//        }
//    }
//
//    @Override
//    public void onConfigurationChanged(Configuration newConfig) {
//        super.onConfigurationChanged(newConfig);
//    }
//
//    @TargetApi(Build.VERSION_CODES.O)
//    private PictureInPictureParams getPictureInPictureParams(boolean autoEnter) {
//        PictureInPictureParams.Builder builder =
//                new PictureInPictureParams.Builder()
//                        .setAspectRatio(new Rational(prefConfig.width, prefConfig.height))
//                        .setSourceRectHint(new Rect(
//                                streamView.getLeft(), streamView.getTop(),
//                                streamView.getRight(), streamView.getBottom()));
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//            builder.setAutoEnterEnabled(autoEnter);
//            builder.setSeamlessResizeEnabled(true);
//        }
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            if (appName != null) {
//                builder.setTitle(appName);
//                if (pcName != null) {
//                    builder.setSubtitle(pcName);
//                }
//            } else if (pcName != null) {
//                builder.setTitle(pcName);
//            }
//        }
//
//        return builder.build();
//    }
//
//
//    private void updatePipAutoEnter() {
//        if (!prefConfig.enablePip) {
//            return;
//        }
//
//        boolean autoEnter = connected && suppressPipRefCount == 0;
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//            setPictureInPictureParams(getPictureInPictureParams(autoEnter));
//        } else {
//            autoEnterPip = autoEnter;
//        }
//    }
//
//    public void setMetaKeyCaptureState(boolean enabled) {
//        // This uses custom APIs present on some Samsung devices to allow capture of
//        // meta key events while streaming.
//        try {
//            Class<?> semWindowManager = Class.forName("com.samsung.android.view.SemWindowManager");
//            Method getInstanceMethod = semWindowManager.getMethod("getInstance");
//            Object manager = getInstanceMethod.invoke(null);
//
//            if (manager != null) {
//                Class<?>[] parameterTypes = new Class<?>[2];
//                parameterTypes[0] = ComponentName.class;
//                parameterTypes[1] = boolean.class;
//                Method requestMetaKeyEventMethod = semWindowManager.getDeclaredMethod("requestMetaKeyEvent", parameterTypes);
//                requestMetaKeyEventMethod.invoke(manager, this.getComponentName(), enabled);
//            } else {
//                LimeLog.warning("SemWindowManager.getInstance() returned null");
//            }
//        } catch (ClassNotFoundException e) {
//            LimeLog.warning(e);
//        } catch (NoSuchMethodException e) {
//            LimeLog.warning(e);
//        } catch (InvocationTargetException e) {
//            LimeLog.warning(e);
//        } catch (IllegalAccessException e) {
//            LimeLog.warning(e);
//        }
//    }
//
//    @Override
//    public void onUserLeaveHint() {
//        super.onUserLeaveHint();
//
//        // PiP is only supported on Oreo and later, and we don't need to manually enter PiP on
//        // Android S and later. On Android R, we will use onPictureInPictureRequested() instead.
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
//            if (autoEnterPip) {
//                try {
//                    // This has thrown all sorts of weird exceptions on Samsung devices
//                    // running Oreo. Just eat them and close gracefully on leave, rather
//                    // than crashing.
//                    enterPictureInPictureMode(getPictureInPictureParams(false));
//                } catch (Exception e) {
//                    LimeLog.warning(e);
//                }
//            }
//        }
//    }
//
//    @Override
//    @TargetApi(Build.VERSION_CODES.R)
//    public boolean onPictureInPictureRequested() {
//        // Enter PiP when requested unless we're on Android 12 which supports auto-enter.
//        if (autoEnterPip && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
//            enterPictureInPictureMode(getPictureInPictureParams(false));
//        }
//        return true;
//    }
//
//    @Override
//    public void onWindowFocusChanged(boolean hasFocus) {
//        super.onWindowFocusChanged(hasFocus);
//
//        // We can't guarantee the state of modifiers keys which may have
//        // lifted while focus was not on us. Clear the modifier state.
//        this.modifierFlags = 0;
//
//        // With Android native pointer capture, capture is lost when focus is lost,
//        // so it must be requested again when focus is regained.
//        inputCaptureProvider.onWindowFocusChanged(hasFocus);
//    }
//
//    private boolean isRefreshRateEqualMatch(float refreshRate) {
//        return refreshRate >= prefConfig.fps &&
//                refreshRate <= prefConfig.fps + 3;
//    }
//
//    private boolean isRefreshRateGoodMatch(float refreshRate) {
//        return refreshRate >= prefConfig.fps &&
//                Math.round(refreshRate) % prefConfig.fps <= 3;
//    }
//
//    private boolean shouldIgnoreInsetsForResolution(int width, int height) {
//        // Never ignore insets for non-native resolutions
//        if (!PreferenceConfiguration.isNativeResolution(width, height)) {
//            return false;
//        }
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            Display display = getWindowManager().getDefaultDisplay();
//            for (Display.Mode candidate : display.getSupportedModes()) {
//                // Ignore insets if this is an exact match for the display resolution
//                if ((width == candidate.getPhysicalWidth() && height == candidate.getPhysicalHeight()) ||
//                        (height == candidate.getPhysicalWidth() && width == candidate.getPhysicalHeight())) {
//                    return true;
//                }
//            }
//        }
//
//        return false;
//    }
//
///*
//    private boolean mayReduceRefreshRate() {
//        return prefConfig.framePacing == PreferenceConfiguration.FRAME_PACING_CAP_FPS ||
//                prefConfig.framePacing == PreferenceConfiguration.FRAME_PACING_MAX_SMOOTHNESS ||
//                (prefConfig.framePacing == PreferenceConfiguration.FRAME_PACING_BALANCED && prefConfig.reduceRefreshRate);
//    }
//*/
//
//    private float prepareDisplayForRendering() {
//        Display display = getWindowManager().getDefaultDisplay();
//        WindowManager.LayoutParams windowLayoutParams = getWindow().getAttributes();
//        float displayRefreshRate;
//
//        // On M, we can explicitly set the optimal display mode
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            Display.Mode bestMode = display.getMode();
//            boolean isNativeResolutionStream = PreferenceConfiguration.isNativeResolution(prefConfig.width, prefConfig.height);
//            boolean refreshRateIsGood = isRefreshRateGoodMatch(bestMode.getRefreshRate());
//            boolean refreshRateIsEqual = isRefreshRateEqualMatch(bestMode.getRefreshRate());
//
//            LimeLog.info("Current display mode: " + bestMode.getPhysicalWidth() + "x" +
//                    bestMode.getPhysicalHeight() + "x" + bestMode.getRefreshRate());
//
//            for (Display.Mode candidate : display.getSupportedModes()) {
//                boolean refreshRateReduced = candidate.getRefreshRate() < bestMode.getRefreshRate();
//                boolean resolutionReduced = candidate.getPhysicalWidth() < bestMode.getPhysicalWidth() ||
//                        candidate.getPhysicalHeight() < bestMode.getPhysicalHeight();
//                boolean resolutionFitsStream = candidate.getPhysicalWidth() >= prefConfig.width &&
//                        candidate.getPhysicalHeight() >= prefConfig.height;
//
//                LimeLog.info("Examining display mode: " + candidate.getPhysicalWidth() + "x" +
//                        candidate.getPhysicalHeight() + "x" + candidate.getRefreshRate());
//
//                if (candidate.getPhysicalWidth() > 4096 && prefConfig.width <= 4096) {
//                    // Avoid resolutions options above 4K to be safe
//                    continue;
//                }
//
//                // On non-4K streams, we force the resolution to never change unless it's above
//                // 60 FPS, which may require a resolution reduction due to HDMI bandwidth limitations,
//                // or it's a native resolution stream.
//                if (prefConfig.width < 3840 && prefConfig.fps <= 60 && !isNativeResolutionStream) {
//                    if (display.getMode().getPhysicalWidth() != candidate.getPhysicalWidth() ||
//                            display.getMode().getPhysicalHeight() != candidate.getPhysicalHeight()) {
//                        continue;
//                    }
//                }
//
//                // Make sure the resolution doesn't regress unless if it's over 60 FPS
//                // where we may need to reduce resolution to achieve the desired refresh rate.
//                if (resolutionReduced && !(prefConfig.fps > 60 && resolutionFitsStream)) {
//                    continue;
//                }
//
//             /*   if (mayReduceRefreshRate() && refreshRateIsEqual && !isRefreshRateEqualMatch(candidate.getRefreshRate())) {
//                    // If we had an equal refresh rate and this one is not, skip it. In min latency
//                    // mode, we want to always prefer the highest frame rate even though it may cause
//                    // microstuttering.
//                    continue;
//                }
//                else if (refreshRateIsGood) {
//                    // We've already got a good match, so if this one isn't also good, it's not
//                    // worth considering at all.
//                    if (!isRefreshRateGoodMatch(candidate.getRefreshRate())) {
//                        continue;
//                    }
//
//                    if (mayReduceRefreshRate()) {
//                        // User asked for the lowest possible refresh rate, so don't raise it if we
//                        // have a good match already
//                        if (candidate.getRefreshRate() > bestMode.getRefreshRate()) {
//                            continue;
//                        }
//                    }
//                    else {
//                        // User asked for the highest possible refresh rate, so don't reduce it if we
//                        // have a good match already
//                        if (refreshRateReduced) {
//                            continue;
//                        }
//                    }
//                }
//                else if (!isRefreshRateGoodMatch(candidate.getRefreshRate())) {
//                    // We didn't have a good match and this match isn't good either, so just don't
//                    // reduce the refresh rate.
//                    if (refreshRateReduced) {
//                        continue;
//                    }
//                } else {
//                    // We didn't have a good match and this match is good. Prefer this refresh rate
//                    // even if it reduces the refresh rate. Lowering the refresh rate can be beneficial
//                    // when streaming a 60 FPS stream on a 90 Hz device. We want to select 60 Hz to
//                    // match the frame rate even if the active display mode is 90 Hz.
//                }*/
//
//                bestMode = candidate;
//                refreshRateIsGood = isRefreshRateGoodMatch(candidate.getRefreshRate());
//                refreshRateIsEqual = isRefreshRateEqualMatch(candidate.getRefreshRate());
//            }
//
//            LimeLog.info("Best display mode: "+bestMode.getPhysicalWidth()+"x"+
//                    bestMode.getPhysicalHeight()+"x"+bestMode.getRefreshRate());
//
//            // Only apply new window layout parameters if we've actually changed the display mode
//            if (display.getMode().getModeId() != bestMode.getModeId()) {
//                // If we only changed refresh rate and we're on an OS that supports Surface.setFrameRate()
//                // use that instead of using preferredDisplayModeId to avoid the possibility of triggering
//                // bugs that can cause the system to switch from 4K60 to 4K24 on Chromecast 4K.
//                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
//                        display.getMode().getPhysicalWidth() != bestMode.getPhysicalWidth() ||
//                        display.getMode().getPhysicalHeight() != bestMode.getPhysicalHeight()) {
//                    // Apply the display mode change
//                    windowLayoutParams.preferredDisplayModeId = bestMode.getModeId();
//                    getWindow().setAttributes(windowLayoutParams);
//                }
//                else {
//                    LimeLog.info("Using setFrameRate() instead of preferredDisplayModeId due to matching resolution");
//                }
//            }
//            else {
//                LimeLog.info("Current display mode is already the best display mode");
//            }
//
//            displayRefreshRate = bestMode.getRefreshRate();
//        }
//        // On L, we can at least tell the OS that we want a refresh rate
//        else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            float bestRefreshRate = display.getRefreshRate();
//            for (float candidate : display.getSupportedRefreshRates()) {
//                LimeLog.info("Examining refresh rate: "+candidate);
//
//                if (candidate > bestRefreshRate) {
//                    // Ensure the frame rate stays around 60 Hz for <= 60 FPS streams
//                    if (prefConfig.fps <= 60) {
//                        if (candidate >= 63) {
//                            continue;
//                        }
//                    }
//
//                    bestRefreshRate = candidate;
//                }
//            }
//
//            LimeLog.info("Selected refresh rate: " + bestRefreshRate);
//            windowLayoutParams.preferredRefreshRate = bestRefreshRate;
//            displayRefreshRate = bestRefreshRate;
//
//            // Apply the refresh rate change
//            getWindow().setAttributes(windowLayoutParams);
//        } else {
//            // Otherwise, the active display refresh rate is just
//            // whatever is currently in use.
//            displayRefreshRate = display.getRefreshRate();
//        }
//
//        // From 4.4 to 5.1 we can't ask for a 4K display mode, so we'll
//        // need to hint the OS to provide one.
//        boolean aspectRatioMatch = false;
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT &&
//                Build.VERSION.SDK_INT <= Build.VERSION_CODES.LOLLIPOP_MR1) {
//            // On KitKat and later (where we can use the whole screen via immersive mode), we'll
//            // calculate whether we need to scale by aspect ratio or not. If not, we'll use
//            // setFixedSize so we can handle 4K properly. The only known devices that have
//            // >= 4K screens have exactly 4K screens, so we'll be able to hit this good path
//            // on these devices. On Marshmallow, we can start changing to 4K manually but no
//            // 4K devices run 6.0 at the moment.
//            Point screenSize = new Point(0, 0);
//            display.getSize(screenSize);
//
//            double screenAspectRatio = ((double)screenSize.y) / screenSize.x;
//            double streamAspectRatio = ((double)prefConfig.height) / prefConfig.width;
//            if (Math.abs(screenAspectRatio - streamAspectRatio) < 0.001) {
//                LimeLog.info("Stream has compatible aspect ratio with output display");
//                aspectRatioMatch = true;
//            }
//        }
//
//        if (prefConfig.stretchVideo || aspectRatioMatch) {
//            // Set the surface to the size of the video
//            streamView.getHolder().setFixedSize(prefConfig.width, prefConfig.height);
//        }
//        else {
//            // Set the surface to scale based on the aspect ratio of the stream
//            streamView.setDesiredAspectRatio((double)prefConfig.width / (double)prefConfig.height);
//        }
//
//        // Set the desired refresh rate that will get passed into setFrameRate() later
//        desiredRefreshRate = displayRefreshRate;
//
//        if (getPackageManager().hasSystemFeature(PackageManager.FEATURE_TELEVISION) ||
//                getPackageManager().hasSystemFeature(PackageManager.FEATURE_LEANBACK)) {
//            // TVs may take a few moments to switch refresh rates, and we can probably assume
//            // it will be eventually activated.
//            // TODO: Improve this
//            return displayRefreshRate;
//        } else {
//            // Use the lower of the current refresh rate and the selected refresh rate.
//            // The preferred refresh rate may not actually be applied (ex: Battery Saver mode).
//            return Math.min(getWindowManager().getDefaultDisplay().getRefreshRate(), displayRefreshRate);
//        }
//    }
//
//
//    @SuppressLint("InlinedApi")
//    private final Runnable hideSystemUi = new Runnable() {
//        @Override
//        public void run() {
//            // TODO: Do we want to use WindowInsetsController here on R+ instead of
//            // SYSTEM_UI_FLAG_IMMERSIVE_STICKY? They seem to do the same thing as of S...
//
//            // In multi-window mode on N+, we need to drop our layout flags or we'll
//            // be drawing underneath the system UI.
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInMultiWindowMode()) {
//                GameCus.this.getWindow().getDecorView().setSystemUiVisibility(
//                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
//            }
//            // Use immersive mode on 4.4+ or standard low profile on previous builds
//            else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
//                GameCus.this.getWindow().getDecorView().setSystemUiVisibility(
//                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
//                                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
//                                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
//                                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
//                                View.SYSTEM_UI_FLAG_FULLSCREEN |
//                                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
//            }
//            else {
//                GameCus.this.getWindow().getDecorView().setSystemUiVisibility(
//                        View.SYSTEM_UI_FLAG_FULLSCREEN |
//                                View.SYSTEM_UI_FLAG_LOW_PROFILE);
//            }
//        }
//    };
//
//    private void hideSystemUi(int delay) {
//        Handler h = getWindow().getDecorView().getHandler();
//        if (h != null) {
//            h.removeCallbacks(hideSystemUi);
//            h.postDelayed(hideSystemUi, delay);
//        }
//    }
//
//    @Override
//    @TargetApi(Build.VERSION_CODES.N)
//    public void onMultiWindowModeChanged(boolean isInMultiWindowMode) {
//        super.onMultiWindowModeChanged(isInMultiWindowMode);
//
//        // In multi-window, we don't want to use the full-screen layout
//        // flag. It will cause us to collide with the system UI.
//        // This function will also be called for PiP so we can cover
//        // that case here too.
//        if (isInMultiWindowMode) {
//            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
//
//            // Disable performance optimizations for foreground
//            getWindow().setSustainedPerformanceMode(false);
//            decoderRenderer.notifyVideoBackground();
//        } else {
//            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
//
//            // Enable performance optimizations for foreground
//            getWindow().setSustainedPerformanceMode(true);
//            decoderRenderer.notifyVideoForeground();
//        }
//
//        // Correct the system UI visibility flags
//        hideSystemUi(50);
//    }
//
//    @Override
//    protected void onNewIntent(Intent intent) {
//        super.onNewIntent(intent);
//        currentIntent = intent;
//    }
//
//    public void gameInitializerNewMethod(){
//        // Warn the user if they're on a metered connection
//        ConnectivityManager connMgr = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
//        if (connMgr.isActiveNetworkMetered()) {
//            displayTransientMessage(getResources().getString(in.oneplay.R.string.conn_metered));
//        }
//
//        // Make sure Wi-Fi is fully powered up
//        WifiManager wifiMgr = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
//        try {
//            highPerfWifiLock = wifiMgr.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Moonlight High Perf Lock");
//            highPerfWifiLock.setReferenceCounted(false);
//            highPerfWifiLock.acquire();
//
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                lowLatencyWifiLock = wifiMgr.createWifiLock(WifiManager.WIFI_MODE_FULL_LOW_LATENCY, "Moonlight Low Latency Lock");
//                lowLatencyWifiLock.setReferenceCounted(false);
//                lowLatencyWifiLock.acquire();
//            }
//        } catch (SecurityException e) {
//            // Some Samsung Galaxy S10+/S10e devices throw a SecurityException from
//            // WifiLock.acquire() even though we have android.permission.WAKE_LOCK in our manifest.
//            LimeLog.warning(e);
//        }
//
//        appName = currentIntent.getStringExtra(EXTRA_APP_NAME);
//        pcName = currentIntent.getStringExtra(EXTRA_PC_NAME);
//
//        String host = currentIntent.getStringExtra(EXTRA_HOST);
//        int appId = currentIntent.getIntExtra(EXTRA_APP_ID, StreamConfiguration.INVALID_APP_ID);
//        String uniqueId = currentIntent.getStringExtra(EXTRA_UNIQUE_ID);
//        String uuid = currentIntent.getStringExtra(EXTRA_PC_UUID);
//        boolean appSupportsHdr = currentIntent.getBooleanExtra(EXTRA_APP_HDR, false);
//        X509Certificate derCert = (X509Certificate) currentIntent.getSerializableExtra(EXTRA_SERVER_CERT);
//
//        X509Certificate serverCert = null;
//        try {
//            if (derCert != null) {
//                serverCert = (X509Certificate) CertificateFactory.getInstance("X.509")
//                        .generateCertificate(new ByteArrayInputStream(derCert.getEncoded()));
//            }
//        } catch (CertificateException e) {
//            LimeLog.warning(e);
//        }
//
//        if (appId == StreamConfiguration.INVALID_APP_ID) {
//            finish();
//            return;
//        }
//
//        // Update the stream preferences
//        prefConfig = PreferenceConfiguration.readPreferences(this);
//
//        // Initialize the MediaCodec helper before creating the decoder
//        GlPreferences glPrefs = GlPreferences.readPreferences(this);
//        LimeLog.info("glRenderer    "+glPrefs.glRenderer);
//
//        MediaCodecHelper.initialize(this, glPrefs.glRenderer);
//
//
//        // Check if the user has enabled HDR
//        boolean willStreamHdr = false;
//        if (prefConfig.enableHdr) {
//            // Start our HDR checklist
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                Display display = getWindowManager().getDefaultDisplay();
//                Display.HdrCapabilities hdrCaps = display.getHdrCapabilities();
//
//                // We must now ensure our display is compatible with HDR10
//                if (hdrCaps != null) {
//                    // getHdrCapabilities() returns null on Lenovo Lenovo Mirage Solo (vega), Android 8.0
//                    for (int hdrType : hdrCaps.getSupportedHdrTypes()) {
//                        if (hdrType == Display.HdrCapabilities.HDR_TYPE_HDR10) {
//                            willStreamHdr = true;
//                            break;
//                        }
//                    }
//                }
//
//                if (!willStreamHdr) {
//                    // Nope, no HDR for us :(
//                    Toast.makeText(this, in.oneplay.R.string.display_does_not_support, Toast.LENGTH_LONG).show();
//                }
//            } else {
//                Toast.makeText(this, in.oneplay.R.string.hrd_requires, Toast.LENGTH_LONG).show();
//            }
//        }
//
//
//        decoderRenderer = new MediaCodecDecoderRenderer(
//                this,
//                prefConfig,
//                new CrashListener() {
//                    @Override
//                    public void notifyCrash(Exception e) {
//                        // The MediaCodec instance is going down due to a crash
//                        // let's tell the user something when they open the app again
//
//                        // We must use commit because the app will crash when we return from this function
//                        tombstonePrefs.edit().putInt("CrashCount", tombstonePrefs.getInt("CrashCount", 0) + 1).commit();
//                        reportedCrash = true;
//                    }
//                },
//                tombstonePrefs.getInt("CrashCount", 0),
//                connMgr.isActiveNetworkMetered(),
//                willStreamHdr,
//                glPrefs.glRenderer,
//                this);
//
//        // Don't stream HDR if the decoder can't support it
//        if (willStreamHdr && !decoderRenderer.isHevcMain10Hdr10Supported() && !decoderRenderer.isAv1Main10Supported()) {
//            willStreamHdr = false;
//            Toast.makeText(this, in.oneplay.R.string.decoder_not_support, Toast.LENGTH_LONG).show();
//        }
//
//        // Display a message to the user if HEVC was forced on but we still didn't find a decoder
//        if (prefConfig.videoFormat == PreferenceConfiguration.FormatOption.FORCE_HEVC && !decoderRenderer.isHevcSupported()) {
//            Toast.makeText(this,  in.oneplay.R.string.no_hevc, Toast.LENGTH_LONG).show();
//        }
//
//        // Display a message to the user if AV1 was forced on but we still didn't find a decoder
//        if (prefConfig.videoFormat == PreferenceConfiguration.FormatOption.FORCE_AV1 && !decoderRenderer.isAv1Supported()) {
//            Toast.makeText(this, in.oneplay.R.string.no_av1, Toast.LENGTH_LONG).show();
//        }
//
//        // H.264 is always supported
//        int supportedVideoFormats = MoonBridge.VIDEO_FORMAT_H264;
//        if (decoderRenderer.isHevcSupported()) {
//            supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_H265;
//            if (willStreamHdr && decoderRenderer.isHevcMain10Hdr10Supported()) {
//                supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_H265_MAIN10;
//            }
//        }
//        if (decoderRenderer.isAv1Supported()) {
//            supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_AV1_MAIN8;
//            if (willStreamHdr && decoderRenderer.isAv1Main10Supported()) {
//                supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_AV1_MAIN10;
//            }
//        }
//
//        int gamepadMask = ControllerHandler.getAttachedControllerMask(this);
//        if (!prefConfig.multiController) {
//            // Always set gamepad 1 present for when multi-controller is
//            // disabled for games that don't properly support detection
//            // of gamepads removed and replugged at runtime.
//            gamepadMask = 1;
//        }
//        if (prefConfig.onscreenController) {
//            // If we're using OSC, always set at least gamepad 1.
//            gamepadMask |= 1;
//        }
//
//        // Set to the optimal mode for streaming
//        float displayRefreshRate = prepareDisplayForRendering();
//        LimeLog.info("Display refresh rate: "+displayRefreshRate);
//
//        // If the user requested frame pacing using a capped FPS, we will need to change our
//        // desired FPS setting here in accordance with the active display refresh rate.
//        int roundedRefreshRate = Math.round(displayRefreshRate);
//        int chosenFrameRate = prefConfig.fps;
///*
//        if (prefConfig.framePacing == PreferenceConfiguration.FRAME_PACING_CAP_FPS) {
//            if (prefConfig.fps >= roundedRefreshRate) {
//                if (prefConfig.fps > roundedRefreshRate + 3) {
//                    // Use frame drops when rendering above the screen frame rate
//                    prefConfig.framePacing = PreferenceConfiguration.FRAME_PACING_BALANCED;
//                    LimeLog.info("Using drop mode for FPS > Hz");
//                } else if (roundedRefreshRate <= 49) {
//                    // Let's avoid clearly bogus refresh rates and fall back to legacy rendering
//                    prefConfig.framePacing = PreferenceConfiguration.FRAME_PACING_BALANCED;
//                    LimeLog.info("Bogus refresh rate: " + roundedRefreshRate);
//                }
//                else {
//                    chosenFrameRate = roundedRefreshRate - 1;
//                    LimeLog.info("Adjusting FPS target for screen to " + chosenFrameRate);
//                }
//            }
//        }
//*/
//
//
//        int maxPacketSize = 1024; // Moonlight default for remote (see NvConnection startApp())
//
//        UserSession currentSession = getSession();
//
//        if (currentSession != null) {
//            int serverMaxPacketSize = currentSession.getConfig().getAdvanceDetails().getPacketSize();
//            if (serverMaxPacketSize > 0) {
//                maxPacketSize = serverMaxPacketSize;
//            }
//        }
//
//
//        StreamConfiguration config = new StreamConfiguration.Builder()
//                .setResolution(prefConfig.width, prefConfig.height)
//                .setLaunchRefreshRate(prefConfig.fps)
//                .setRefreshRate(chosenFrameRate)
//                .setApp(new NvApp(appName != null ? appName : "app", appId, appSupportsHdr))
//                .setBitrate(prefConfig.bitrate)
//                .setEnableSops(prefConfig.enableSops)
//                .enableLocalAudioPlayback(prefConfig.playHostAudio)
//                .setMaxPacketSize(1392)
//                .setRemoteConfiguration(StreamConfiguration.STREAM_CFG_AUTO) // NvConnection will perform LAN and VPN detection
//                .setSupportedVideoFormats(supportedVideoFormats)
//                .setAttachedGamepadMask(gamepadMask)
//                .setClientRefreshRateX100((int)(displayRefreshRate * 100))
//                .setAudioConfiguration(prefConfig.audioConfiguration)
//                .setColorSpace(decoderRenderer.getPreferredColorSpace())
//                .setColorRange(decoderRenderer.getPreferredColorRange())
//                .setPersistGamepadsAfterDisconnect(!prefConfig.multiController)
//                .build();
//
//        // Initialize the connection
//        conn = new NvConnection(getApplicationContext(),
//                new ComputerDetails.AddressTuple(host, prefConfig.httpPort),
//                prefConfig.httpsPort, uniqueId, config,
//                PlatformBinding.getCryptoProvider(this), serverCert);
//
//        controllerHandler = new ControllerHandler(this, conn, this, prefConfig, this);
//        keyboardTranslator = new KeyboardTranslator();
//
//        try {
//            InputManager inputManager = (InputManager) getSystemService(Context.INPUT_SERVICE);
//            inputManager.registerInputDeviceListener(controllerHandler, null);
//            inputManager.registerInputDeviceListener(keyboardTranslator, null);
//        } catch (Exception e) {
//            Log.d("input manager",e.getMessage());
//        }
//
//        // Initialize touch contexts
//        for (int i = 0; i < touchContextMap.length; i++) {
//            if (!prefConfig.touchscreenTrackpad) {
//                touchContextMap[i] = new AbsoluteTouchContext(conn, i, streamView);
//            } else {
//                touchContextMap[i] = new RelativeTouchContext(conn, i,
//                        REFERENCE_HORIZ_RES, REFERENCE_VERT_RES,
//                        streamView, prefConfig);
//            }
//        }
//
//        // Use sustained performance mode on N+ to ensure consistent
//        // CPU availability
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//            getWindow().setSustainedPerformanceMode(true);
//        }
//
//        if (prefConfig.usbDriver) {
//            // Start the USB driver
//            bindService(new Intent(this, UsbDriverService.class),
//                    usbDriverServiceConnection, Service.BIND_AUTO_CREATE);
//        }
//
//        if (!decoderRenderer.isAvcSupported()) {
//            /*if (spinner != null) {
//                spinner.dismiss();
//                spinner = null;
//            }*/
//
//            // If we can't find an AVC decoder, we can't proceed
//           /* Dialog.displayDialog(this, getResources().getString(in.oneplay.R.string.conn_error_title),
//                    "This device or ROM doesn't support hardware accelerated H.264 playback.", true);*/
//            Toast.makeText(this, "This device or ROM doesn't support hardware accelerated H.264 playback.", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // The connection will be started when the surface gets created
//        //streamView.getHolder().addCallback(this);
//
//        // Update GameManager state to indicate we're "loading" while connecting
//        UiHelper.notifyStreamConnecting(GameCus.this);
//
//        decoderRenderer.setRenderTarget(streamView.getHolder());
//        conn.start(new AndroidAudioRenderer(GameCus.this, prefConfig.enableAudioFx),
//                decoderRenderer, GameCus.this);
//    }
//
//    private UserSession getSession() {
//        return AuthService.getInstance().getCurrentSession();
//    }
//    private OneplayGameSessionListener listener;
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//
//
//        if (attemptedConnection) {
//            return;
//        } else {
//            attemptedConnection = true;
//        }
//        listener = OneplayGame.InterfaceHolder.INSTANCE.getListener();
//
//        /*// Warn the user if they're on a metered connection
//        ConnectivityManager connMgr = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
//        if (connMgr.isActiveNetworkMetered()) {
//            displayTransientMessage(getResources().getString(in.oneplay.R.string.conn_metered));
//        }
//
//        // Make sure Wi-Fi is fully powered up
//        WifiManager wifiMgr = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
//        try {
//            highPerfWifiLock = wifiMgr.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Moonlight High Perf Lock");
//            highPerfWifiLock.setReferenceCounted(false);
//            highPerfWifiLock.acquire();
//
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                lowLatencyWifiLock = wifiMgr.createWifiLock(WifiManager.WIFI_MODE_FULL_LOW_LATENCY, "Moonlight Low Latency Lock");
//                lowLatencyWifiLock.setReferenceCounted(false);
//                lowLatencyWifiLock.acquire();
//            }
//        } catch (SecurityException e) {
//            // Some Samsung Galaxy S10+/S10e devices throw a SecurityException from
//            // WifiLock.acquire() even though we have android.permission.WAKE_LOCK in our manifest.
//            LimeLog.warning(e);
//        }
//
//        appName = currentIntent.getStringExtra(EXTRA_APP_NAME);
//        pcName = currentIntent.getStringExtra(EXTRA_PC_NAME);
//
//        String host = currentIntent.getStringExtra(EXTRA_HOST);
//        int appId = currentIntent.getIntExtra(EXTRA_APP_ID, StreamConfiguration.INVALID_APP_ID);
//        String uniqueId = currentIntent.getStringExtra(EXTRA_UNIQUE_ID);
//        String uuid = currentIntent.getStringExtra(EXTRA_PC_UUID);
//        boolean appSupportsHdr = currentIntent.getBooleanExtra(EXTRA_APP_HDR, false);
//        X509Certificate derCert = (X509Certificate) currentIntent.getSerializableExtra(EXTRA_SERVER_CERT);
//
//        X509Certificate serverCert = null;
//        try {
//            if (derCert != null) {
//                serverCert = (X509Certificate) CertificateFactory.getInstance("X.509")
//                        .generateCertificate(new ByteArrayInputStream(derCert.getEncoded()));
//            }
//        } catch (CertificateException e) {
//            LimeLog.warning(e);
//        }
//
//        if (appId == StreamConfiguration.INVALID_APP_ID) {
//            //finish();
//            if (deeplinking) {
//                        *//*finishAffinity();
//                        System.exit(0);*//*
//                Intent intent_new = new Intent(this, MainActivity.class);
//                currentIntent = new Intent(Intent.ACTION_MAIN);
//                startActivity(intent_new);
//                finish();
//            } else {
//                this.finish();
//            }
//            return;
//        }
//
//        // Update the stream preferences
//        prefConfig = PreferenceConfiguration.readPreferences(this);
//
//        // Initialize the MediaCodec helper before creating the decoder
//        GlPreferences glPrefs = GlPreferences.readPreferences(this);
//        MediaCodecHelper.initialize(this, glPrefs.glRenderer);
//
//        // Check if the user has enabled HDR
//        boolean willStreamHdr = false;
//        if (prefConfig.enableHdr) {
//            // Start our HDR checklist
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                Display display = getWindowManager().getDefaultDisplay();
//                Display.HdrCapabilities hdrCaps = display.getHdrCapabilities();
//
//                // We must now ensure our display is compatible with HDR10
//                if (hdrCaps != null) {
//                    // getHdrCapabilities() returns null on Lenovo Lenovo Mirage Solo (vega), Android 8.0
//                    for (int hdrType : hdrCaps.getSupportedHdrTypes()) {
//                        if (hdrType == Display.HdrCapabilities.HDR_TYPE_HDR10) {
//                            willStreamHdr = true;
//                            break;
//                        }
//                    }
//                }
//
//                if (!willStreamHdr) {
//                    // Nope, no HDR for us :(
//                    Toast.makeText(this, in.oneplay.R.string.display_does_not_support, Toast.LENGTH_LONG).show();
//                }
//            } else {
//                Toast.makeText(this, in.oneplay.R.string.hrd_requires, Toast.LENGTH_LONG).show();
//            }
//        }
//
//        // Check if the user has enabled performance stats overlay
//        if (prefConfig.enablePerfOverlay) {
//            performanceOverlayView.setVisibility(View.VISIBLE);
//            performanceOverlayBg.setVisibility(View.VISIBLE);
//        }
//
//        decoderRenderer = new MediaCodecDecoderRenderer(
//                this,
//                prefConfig,
//                new CrashListener() {
//                    @Override
//                    public void notifyCrash(Exception e) {
//                        // The MediaCodec instance is going down due to a crash
//                        // let's tell the user something when they open the app again
//
//                        // We must use commit because the app will crash when we return from this function
//                        tombstonePrefs.edit().putInt("CrashCount", tombstonePrefs.getInt("CrashCount", 0) + 1).commit();
//                        reportedCrash = true;
//                    }
//                },
//                tombstonePrefs.getInt("CrashCount", 0),
//                connMgr.isActiveNetworkMetered(),
//                willStreamHdr,
//                glPrefs.glRenderer,
//                this);
//
//        // Don't stream HDR if the decoder can't support it
//        if (willStreamHdr && !decoderRenderer.isHevcMain10Hdr10Supported() && !decoderRenderer.isAv1Main10Supported()) {
//            willStreamHdr = false;
//            Toast.makeText(this, in.oneplay.R.string.decoder_not_support, Toast.LENGTH_LONG).show();
//        }
//
//        // Display a message to the user if HEVC was forced on but we still didn't find a decoder
//        if (prefConfig.videoFormat == PreferenceConfiguration.FormatOption.FORCE_HEVC && !decoderRenderer.isHevcSupported()) {
//            Toast.makeText(this,  in.oneplay.R.string.no_hevc, Toast.LENGTH_LONG).show();
//        }
//
//        // Display a message to the user if AV1 was forced on but we still didn't find a decoder
//        if (prefConfig.videoFormat == PreferenceConfiguration.FormatOption.FORCE_AV1 && !decoderRenderer.isAv1Supported()) {
//            Toast.makeText(this, in.oneplay.R.string.no_av1, Toast.LENGTH_LONG).show();
//        }
//
//        // H.264 is always supported
//        int supportedVideoFormats = MoonBridge.VIDEO_FORMAT_H264;
//        if (decoderRenderer.isHevcSupported()) {
//            supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_H265;
//            if (willStreamHdr && decoderRenderer.isHevcMain10Hdr10Supported()) {
//                supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_H265_MAIN10;
//            }
//        }
//        if (decoderRenderer.isAv1Supported()) {
//            supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_AV1_MAIN8;
//            if (willStreamHdr && decoderRenderer.isAv1Main10Supported()) {
//                supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_AV1_MAIN10;
//            }
//        }
//
//        int gamepadMask = ControllerHandler.getAttachedControllerMask(this);
//        if (!prefConfig.multiController) {
//            // Always set gamepad 1 present for when multi-controller is
//            // disabled for games that don't properly support detection
//            // of gamepads removed and replugged at runtime.
//            gamepadMask = 1;
//        }
//        if (prefConfig.onscreenController) {
//            // If we're using OSC, always set at least gamepad 1.
//            gamepadMask |= 1;
//        }
//
//        // Set to the optimal mode for streaming
//        float displayRefreshRate = prepareDisplayForRendering();
//        LimeLog.info("Display refresh rate: "+displayRefreshRate);
//
//        // If the user requested frame pacing using a capped FPS, we will need to change our
//        // desired FPS setting here in accordance with the active display refresh rate.
//        int roundedRefreshRate = Math.round(displayRefreshRate);
//        int chosenFrameRate = prefConfig.fps;
//        if (prefConfig.framePacing == PreferenceConfiguration.FRAME_PACING_CAP_FPS) {
//            if (prefConfig.fps >= roundedRefreshRate) {
//                if (prefConfig.fps > roundedRefreshRate + 3) {
//                    // Use frame drops when rendering above the screen frame rate
//                    prefConfig.framePacing = PreferenceConfiguration.FRAME_PACING_BALANCED;
//                    LimeLog.info("Using drop mode for FPS > Hz");
//                } else if (roundedRefreshRate <= 49) {
//                    // Let's avoid clearly bogus refresh rates and fall back to legacy rendering
//                    prefConfig.framePacing = PreferenceConfiguration.FRAME_PACING_BALANCED;
//                    LimeLog.info("Bogus refresh rate: " + roundedRefreshRate);
//                }
//                else {
//                    chosenFrameRate = roundedRefreshRate - 1;
//                    LimeLog.info("Adjusting FPS target for screen to " + chosenFrameRate);
//                }
//            }
//        }
//
//
//        int maxPacketSize = 1024; // Moonlight default for remote (see NvConnection startApp())
//
//        UserSession currentSession = AuthService.getInstance().getCurrentSession();
//
//        if (currentSession != null) {
//            int serverMaxPacketSize = currentSession.getConfig().getAdvanceDetails().getPacketSize();
//            if (serverMaxPacketSize > 0) {
//                maxPacketSize = serverMaxPacketSize;
//            }
//        }
//
//        *//*StreamConfiguration config = new StreamConfiguration.Builder()
//                .setResolution(prefConfig.width, prefConfig.height)
//                .setLaunchRefreshRate(prefConfig.fps)
//                .setRefreshRate(chosenFrameRate)
//                .setApp(new NvApp(appName != null ? appName : "app", appId, appSupportsHdr))
//                .setBitrate(prefConfig.bitrate)
//                .setEnableSops(prefConfig.enableSops)
//                .enableLocalAudioPlayback(prefConfig.playHostAudio)
//                .setMaxPacketSize(maxPacketSize) // Get packet size from API
//                .setRemoteConfiguration(StreamConfiguration.STREAM_CFG_REMOTE) // Always use remote connection
//                .setHevcBitratePercentageMultiplier(75)
//                .setHevcSupported(decoderRenderer.isHevcSupported())
//                .setEnableHdr(willStreamHdr)
//                .setAttachedGamepadMask(gamepadMask)
//                .setClientRefreshRateX100((int)(displayRefreshRate * 100))
//                .setAudioConfiguration(prefConfig.audioConfiguration)
//                .setAudioEncryption(true)
//                .setColorSpace(decoderRenderer.getPreferredColorSpace())
//                .setColorRange(decoderRenderer.getPreferredColorRange())
//                .setPersistGamepadsAfterDisconnect(!prefConfig.multiController)
//                .setHttpPort(prefConfig.httpPort)
//                .setHttpsPort(prefConfig.httpsPort)
//                .setAudioPort(prefConfig.audioPort)
//                .setVideoPort(prefConfig.videoPort)
//                .setControlPort(prefConfig.controlPort)
//                .setRtspPort(prefConfig.rtspPort)
//                .build();
//
//        // Initialize the connection
//        conn = new NvConnection(getApplicationContext(),
//                new ComputerDetails.AddressTuple(host, prefConfig.httpPort),
//                prefConfig.httpsPort, uniqueId, config,
//                PlatformBinding.getCryptoProvider(this), serverCert);*//*
//
//        StreamConfiguration config = new StreamConfiguration.Builder()
//                .setResolution(prefConfig.width, prefConfig.height)
//                .setLaunchRefreshRate(prefConfig.fps)
//                .setRefreshRate(chosenFrameRate)
//                .setApp(new NvApp(appName != null ? appName : "app", appId, appSupportsHdr))
//                .setBitrate(prefConfig.bitrate)
//                .setEnableSops(prefConfig.enableSops)
//                .enableLocalAudioPlayback(prefConfig.playHostAudio)
//                .setMaxPacketSize(1392)
//                .setRemoteConfiguration(StreamConfiguration.STREAM_CFG_AUTO) // NvConnection will perform LAN and VPN detection
//                .setHevcBitratePercentageMultiplier(75)
//                .setAv1BitratePercentageMultiplier(75)
//                .setSupportedVideoFormats(supportedVideoFormats)
//                .setAttachedGamepadMask(gamepadMask)
//                .setClientRefreshRateX100((int)(displayRefreshRate * 100))
//                .setAudioConfiguration(prefConfig.audioConfiguration)
//                .setAudioEncryption(true)
//                .setColorSpace(decoderRenderer.getPreferredColorSpace())
//                .setColorRange(decoderRenderer.getPreferredColorRange())
//                .setPersistGamepadsAfterDisconnect(!prefConfig.multiController)
//                .setHttpPort(prefConfig.httpPort)
//                .setHttpsPort(prefConfig.httpsPort)
//                .setAudioPort(prefConfig.audioPort)
//                .setVideoPort(prefConfig.videoPort)
//                .setControlPort(prefConfig.controlPort)
//                .setRtspPort(prefConfig.rtspPort)
//                .build();
//
//        // Initialize the connection
//        conn = new NvConnection(getApplicationContext(),
//                new ComputerDetails.AddressTuple(host, prefConfig.httpPort),
//                prefConfig.httpsPort, uniqueId, config,
//                PlatformBinding.getCryptoProvider(this), serverCert);
//
//        controllerHandler = new ControllerHandler(this, conn, this, prefConfig, this);
//        keyboardTranslator = new KeyboardTranslator();
//
//        InputManager inputManager = (InputManager) getSystemService(Context.INPUT_SERVICE);
//        inputManager.registerInputDeviceListener(controllerHandler, null);
//        inputManager.registerInputDeviceListener(keyboardTranslator, null);
//
//        // Initialize touch contexts
//        for (int i = 0; i < touchContextMap.length; i++) {
//            if (!prefConfig.touchscreenTrackpad) {
//                touchContextMap[i] = new AbsoluteTouchContext(conn, i, streamView);
//            } else {
//                touchContextMap[i] = new RelativeTouchContext(conn, i,
//                        REFERENCE_HORIZ_RES, REFERENCE_VERT_RES,
//                        streamView, prefConfig);
//            }
//        }
//
//        // Use sustained performance mode on N+ to ensure consistent
//        // CPU availability
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//            getWindow().setSustainedPerformanceMode(true);
//        }
//
//        if (prefConfig.onscreenController) {
//            createVirtualController();
//        }
//
//        if (prefConfig.usbDriver) {
//            // Start the USB driver
//            bindService(new Intent(this, UsbDriverService.class),
//                    usbDriverServiceConnection, Service.BIND_AUTO_CREATE);
//        }
//
//        if (!decoderRenderer.isAvcSupported()) {
//            if (spinner != null) {
//                spinner.dismiss();
//                spinner = null;
//            }
//
//            // If we can't find an AVC decoder, we can't proceed
//           *//* Dialog.displayDialog(this, getResources().getString(in.oneplay.R.string.conn_error_title),
//                    "This device or ROM doesn't support hardware accelerated H.264 playback.", true);*//*
//            Toast.makeText(this, "This device or ROM doesn't support hardware accelerated H.264 playback.", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // The connection will be started when the surface gets created
//        //streamView.getHolder().addCallback(this);
//
//        // Update GameManager state to indicate we're "loading" while connecting
//        UiHelper.notifyStreamConnecting(GameCus.this);
//
//        decoderRenderer.setRenderTarget(streamView.getHolder());
//        conn.start(new AndroidAudioRenderer(GameCus.this, prefConfig.enableAudioFx),
//                decoderRenderer, GameCus.this);*/
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//
//        InputManager inputManager = (InputManager) getSystemService(Context.INPUT_SERVICE);
//        if (controllerHandler != null) {
//            inputManager.unregisterInputDeviceListener(controllerHandler);
//            controllerHandler.destroy();
//        }
//        if (keyboardTranslator != null) {
//            inputManager.unregisterInputDeviceListener(keyboardTranslator);
//        }
//
//        if (lowLatencyWifiLock != null) {
//            lowLatencyWifiLock.release();
//        }
//        if (highPerfWifiLock != null) {
//            highPerfWifiLock.release();
//        }
//
//        if (connectedToUsbDriverService) {
//            // Unbind from the discovery service
//            unbindService(usbDriverServiceConnection);
//        }
//
//        // Destroy the capture provider
//        inputCaptureProvider.destroy();
//    }
//
//    @Override
//    protected void onStop() {
//        super.onStop();
//
//        //SpinnerDialog.closeDialogs(this);
//        //Dialog.closeDialogs();
//
//        if (virtualController != null) {
//            virtualController.hide();
//        }
//
//        if (conn != null) {
//            int videoFormat = decoderRenderer.getActiveVideoFormat();
//
//            displayedFailureDialog = true;
//            stopConnection();
//
//            // reset toggle to default mode after game play stop
//            //prefConfig.isStretchVideoTvToggled = false;
//            //prefConfig.isStretchVideoToggled = false;
//            if (prefConfig.enableLatencyToast) {
//                int averageEndToEndLat = decoderRenderer.getAverageEndToEndLatency();
//                int averageDecoderLat = decoderRenderer.getAverageDecoderLatency();
//                String message = null;
//                if (averageEndToEndLat > 0) {
//                    message = getResources().getString(in.oneplay.R.string.conn_client_latency)+" "+averageEndToEndLat+" ms";
//                    if (averageDecoderLat > 0) {
//                        message += " ("+getResources().getString(in.oneplay.R.string.conn_client_latency_hw)+" "+averageDecoderLat+" ms)";
//                    }
//                }
//                else if (averageDecoderLat > 0) {
//                    message = getResources().getString(in.oneplay.R.string.conn_hardware_latency)+" "+averageDecoderLat+" ms";
//                }
//
//                // Add the video codec to the post-stream toast
//                if (message != null) {
//                    message += " [";
//
//                    if ((videoFormat & MoonBridge.VIDEO_FORMAT_MASK_H264) != 0) {
//                        message += "H.264";
//                    }
//                    else if ((videoFormat & MoonBridge.VIDEO_FORMAT_MASK_H265) != 0) {
//                        message += "HEVC";
//                    }
//                    else if ((videoFormat & MoonBridge.VIDEO_FORMAT_MASK_AV1) != 0) {
//                        message += "AV1";
//                    }
//                    else {
//                        message += "UNKNOWN";
//                    }
//
//                    if ((videoFormat & MoonBridge.VIDEO_FORMAT_MASK_10BIT) != 0) {
//                        message += " HDR";
//                    }
//
//                    message += "]";
//                }
//
//                if (message != null) {
//                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
//                }
//            }
//
//            // Clear the tombstone count if we terminated normally
//            if (!reportedCrash && tombstonePrefs.getInt("CrashCount", 0) != 0) {
//                tombstonePrefs.edit()
//                        .putInt("CrashCount", 0)
//                        .putInt("LastNotifiedCrashCount", 0)
//                        .apply();
//            }
//        }
//
//        ExitMessageService.getInstance().clearResponse();
//
//        finish();
//        /* if (deeplinking) {
//         *//*finishAffinity();
//                        System.exit(0);*//*
//            Intent intent_new = new Intent(this, MainActivity.class);
//            currentIntent = new Intent(Intent.ACTION_MAIN);
//            startActivity(intent_new);
//            finish();
//        } else {
//
//            //Toast.makeText(GameCus.this, "Onstop", Toast.LENGTH_SHORT).show();
//            //quitApp(() -> stopVm());
//            this.finish();
//        }*/
//    }
//
//    private void quitApp() {
//        String appName = currentIntent.getStringExtra(EXTRA_APP_NAME);
//        listener.sendEvent(new OnePlayResponseData(1002,"quit game", false, 0));
//        LimeLog.info(getString(in.oneplay.R.string.applist_quit_app) + " " + appName + "...");
//        try {
//            if (conn.stopApp()) {
//                LimeLog.info(getString(in.oneplay.R.string.applist_quit_success) + " " + appName);
//            } else {
//                LimeLog.severe(getString(in.oneplay.R.string.applist_quit_fail) + " " + appName, new Throwable());
//            }
//        } catch (HostHttpResponseException e) {
//            if (e.getErrorCode() == 599) {
//                LimeLog.severe("This session wasn't started by this device," +
//                        " so it cannot be quit. End streaming on the original " +
//                        "device or the PC itself. (Error code: " + e.getErrorCode() + ")", e);
//            } else {
//                LimeLog.severe(e);
//            }
//        } catch (UnknownHostException e) {
//            LimeLog.severe(getString(in.oneplay.R.string.error_unknown_host), e);
//        } catch (FileNotFoundException e) {
//            LimeLog.severe(getString(in.oneplay.R.string.error_404), e);
//        } catch (IOException | XmlPullParserException e) {
//            LimeLog.severe(e.getMessage(), e);
//        }
//    }
//
//    private void setInputGrabState(boolean grab) {
//        // Grab/ungrab the mouse cursor
//        if (grab) {
//            inputCaptureProvider.enableCapture();
//
//            // Enabling capture may hide the cursor again, so
//            // we will need to show it again.
//            if (grabComboDown) {
//                inputCaptureProvider.showCursor();
//            }
//        }
//        else {
//            inputCaptureProvider.disableCapture();
//        }
//
//        // Grab/ungrab system keyboard shortcuts
//        setMetaKeyCaptureState(grab);
//
//        grabbedInput = grab;
//    }
//
//    private final Runnable toggleGrab = new Runnable() {
//        @Override
//        public void run() {
//            setInputGrabState(!grabbedInput);
//        }
//    };
//
//    // Returns true if the key stroke was consumed
//    private boolean handleSpecialKeys(int androidKeyCode, boolean down) {
//        Log.d("SpecialKey", androidKeyCode+"");
//        int modifierMask = 0;
//
//        if (androidKeyCode == KeyEvent.KEYCODE_BACK) {
//            notificationService.showQuitDynamicDialog(getString(in.oneplay.R.string.quit_message), getString(in.oneplay.R.string.quit_title_message), true, getString(in.oneplay.R.string.yes), getString(in.oneplay.R.string.cancel));
//        } else if (androidKeyCode == KeyEvent.KEYCODE_CTRL_LEFT ||
//                androidKeyCode == KeyEvent.KEYCODE_CTRL_RIGHT) {
//            modifierMask = KeyboardPacket.MODIFIER_CTRL;
//        } else if (androidKeyCode == KeyEvent.KEYCODE_SHIFT_LEFT ||
//                androidKeyCode == KeyEvent.KEYCODE_SHIFT_RIGHT) {
//            modifierMask = KeyboardPacket.MODIFIER_SHIFT;
//        } else if (androidKeyCode == KeyEvent.KEYCODE_ALT_LEFT ||
//                androidKeyCode == KeyEvent.KEYCODE_ALT_RIGHT) {
//            modifierMask = KeyboardPacket.MODIFIER_ALT;
//        }
//
//        if (down) {
//            this.modifierFlags |= modifierMask;
//        } else {
//            this.modifierFlags &= ~modifierMask;
//        }
//
//        // Check if Ctrl+Alt+Shift+Z is pressed
//        if (androidKeyCode == KeyEvent.KEYCODE_Z &&
//                (modifierFlags & (KeyboardPacket.MODIFIER_CTRL | KeyboardPacket.MODIFIER_ALT | KeyboardPacket.MODIFIER_SHIFT)) ==
//                        (KeyboardPacket.MODIFIER_CTRL | KeyboardPacket.MODIFIER_ALT | KeyboardPacket.MODIFIER_SHIFT)) {
//            if (down) {
//                // Now that we've pressed the magic combo
//                // we'll wait for one of the keys to come up
//                grabComboDown = true;
//            } else {
//                // Toggle the grab if Z comes up
//                Handler h = getWindow().getDecorView().getHandler();
//                if (h != null) {
//                    h.postDelayed(toggleGrab, 250);
//                }
//
//                grabComboDown = false;
//            }
//
//            return true;
//        }
//        // Toggle the grab if control or shift comes up
//        else if (grabComboDown) {
//            Handler h = getWindow().getDecorView().getHandler();
//            if (h != null) {
//                h.postDelayed(toggleGrab, 250);
//            }
//
//            grabComboDown = false;
//            return true;
//        }
//
//        // Not a special combo
//        return false;
//    }
//
//    // We cannot simply use modifierFlags for all key event processing, because
//    // some IMEs will not generate real key events for pressing Shift. Instead
//    // they will simply send key events with isShiftPressed() returning true,
//    // and we will need to send the modifier flag ourselves.
//    private byte getModifierState(KeyEvent event) {
//        // Start with the global modifier state to ensure we cover the case
//        // detailed in https://github.com/moonlight-stream/moonlight-android/issues/840
//        byte modifier = getModifierState();
//        if (event.isShiftPressed()) {
//            modifier |= KeyboardPacket.MODIFIER_SHIFT;
//        }
//        if (event.isCtrlPressed()) {
//            modifier |= KeyboardPacket.MODIFIER_CTRL;
//        }
//        if (event.isAltPressed()) {
//            modifier |= KeyboardPacket.MODIFIER_ALT;
//        }
//        if (event.isMetaPressed()) {
//            modifier |= KeyboardPacket.MODIFIER_META;
//        }
//        return modifier;
//    }
//
//    private byte getModifierState() {
//        return (byte) modifierFlags;
//    }
//
//    @Override
//    public boolean onKeyDown(int keyCode, KeyEvent event) {
//        Log.d("Check down", keyCode+"");
//        // We can add even count handle as well if there a case
//        if (DeviceUtils.isTv(GameCus.this) && keyCode == KeyEvent.KEYCODE_BACK
//            /* && event.getRepeatCount() == 0*/) {
//            event.startTracking();
//            return true;
//        }
//       /* if (event.getKeyCode() == KeyEvent.KEYCODE_META_LEFT) {
//            // Handle Meta Left key press
//            Toast.makeText(this, "Meta Left key pressed", Toast.LENGTH_SHORT).show();
//            return handleSpecialKeys(event.getKeyCode(), true); // Indicate that you handled the event
//        }
//        if (event.getKeyCode() == KeyEvent.KEYCODE_DEL) {
//            Toast.makeText(this, "Delete key pressed", Toast.LENGTH_SHORT).show();
//            return handleSpecialKeys(event.getKeyCode(), true); // Indicate that you handled the event
//        }
//        if (event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
//            Toast.makeText(this, "Escape key pressed", Toast.LENGTH_SHORT).show();
//            return handleSpecialKeys(KeyEvent.KEYCODE_ESCAPE, true); // Indicate that you handled the event
//        }*/
//        return handleKeyDown(event) || super.onKeyDown(keyCode, event);
//    }
//
//   /* @Override
//    public boolean dispatchKeyEvent(KeyEvent event) {
//        Log.d("KeyEvent dispacth", "Key Code: " + event.getKeyCode() + ", Action: " + event.getAction());
//        if (event.getKeyCode() == KeyEvent.KEYCODE_META_LEFT || event.getKeyCode() == KeyEvent.KEYCODE_ESCAPE || event.getKeyCode() == KeyEvent.KEYCODE_DEL) {
//            // Check if it's a key down or key up event
//            short keyMap = keyboardTranslator.translate(event.getKeyCode(), -1);
//            if (event.getAction() == KeyEvent.ACTION_DOWN) {
//                // Meta key pressed
//                conn.sendKeyboardInput(keyMap, KeyboardPacket.KEY_DOWN, getModifierState(), (byte)0);
//                return true; // Indicate that you handled the event
//            } else if (event.getAction() == KeyEvent.ACTION_UP) {
//                // Meta key released
//                conn.sendKeyboardInput(keyMap, KeyboardPacket.KEY_UP, getModifierState(), (byte)0);
//                return true; // Indicate that you handled the event
//            }
//        }
//        // Pass other key events to the system
//        return super.dispatchKeyEvent(event);
//    }*/
//
//    private int pressedButtonEvent = MotionEvent.BUTTON_PRIMARY;
//
//    @Override
//    public boolean dispatchTouchEvent(MotionEvent ev) {
//        Log.d("dispatchTouchEvent", String.valueOf(ev));
//        //scaleGestureDetector.onTouchEvent(ev);
//        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
//            Log.d("dispatchTouchEvent ACTION_DOWN", String.valueOf(ev.getButtonState()));
//            pressedButtonEvent = ev.getButtonState();
//        } else if (ev.getAction() == MotionEvent.ACTION_UP) {
//            switch (pressedButtonEvent) {
//                case MotionEvent.BUTTON_SECONDARY:
//                    Log.d("pressedButtonEvent","RightClick");
//                    conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_RIGHT);
//                    conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_RIGHT);
//                    break;
//                case 0:
//                    Log.d("pressedButtonEvent","MiddleClick");
//                    break;
//                default:
//                    Log.d("pressedButtonEvent", "LeftClick");
//                    break;
//            }
//        }
//        return super.dispatchTouchEvent(ev);
//    }
//
//
//    @Override
//    public boolean handleKeyDown(KeyEvent event) {
//       /* if (event.getKeyCode() == KeyEvent.KEYCODE_META_LEFT) {
//            // Check if it's a key down or key up event
//            if (event.getAction() == KeyEvent.ACTION_DOWN) {
//                // Meta key pressed
//                Toast.makeText(this, "Meta Left key pressed", Toast.LENGTH_SHORT).show();
//                return true; // Indicate that you handled the event
//            } else if (event.getAction() == KeyEvent.ACTION_UP) {
//                // Meta key released
//                Toast.makeText(this, "Meta Left key released", Toast.LENGTH_SHORT).show();
//                return true; // Indicate that you handled the event
//            }
//        }*/
//        heartbeatService.setLastInputTime(System.currentTimeMillis());
//
//        // Pass-through virtual navigation keys
//        if ((event.getFlags() & KeyEvent.FLAG_VIRTUAL_HARD_KEY) != 0) {
//            return false;
//        }
//
//        // Handle a synthetic back button event that some Android OS versions
//        // create as a result of a right-click. This event WILL repeat if
//        // the right mouse button is held down, so we ignore those.
//        int eventSource = event.getSource();
//        LimeLog.info("EventSource" + eventSource);
//        LimeLog.info("EventScanCode" + event.getScanCode());
//        LimeLog.info("EventKeyCode" + event.getKeyCode());
//        if ((eventSource == InputDevice.SOURCE_MOUSE ||
//                eventSource == InputDevice.SOURCE_MOUSE_RELATIVE) &&
//                event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
//
//            // Send the right mouse button event if mouse back and forward
//            // are disabled. If they are enabled, handleMotionEvent() will take
//            // care of this.
//            if (!prefConfig.mouseNavButtons) {
//                conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_RIGHT);
//            }
//
//            // Always return true, otherwise the back press will be propagated
//            // up to the parent and finish the activity.
//            return true;
//        } else if (eventSource != InputDevice.SOURCE_TOUCHSCREEN) {
//            if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER) {
//                long endTime = System.currentTimeMillis();
//                if (showMenuClicksCount < SHOW_MENU_MAX_CLICKS && endTime - showMenuStartIntervalTime < SHOW_MENU_CLICK_INTERVAL) {
//                    showMenuClicksCount++;
//                    showMenuStartIntervalTime = System.currentTimeMillis();
//                } else if (endTime - showMenuStartIntervalTime >= SHOW_MENU_CLICK_INTERVAL) {
//                    showMenuClicksCount = 1;
//                    showMenuStartIntervalTime = System.currentTimeMillis();
//                }
//
//                return true;
//            }
//
//            if (!streamView.hasFocus() && (
//                    event.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT ||
//                            event.getKeyCode() == KeyEvent.KEYCODE_DPAD_UP ||
//                            event.getKeyCode() == KeyEvent.KEYCODE_DPAD_RIGHT ||
//                            event.getKeyCode() == KeyEvent.KEYCODE_DPAD_DOWN
//            )) {
//                return false;
//            }
//        }
//
//        boolean handled = false;
//
//        if (ControllerHandler.isGameControllerDevice(event.getDevice())) {
//            if (streamView.hasFocus()) {
//                // Always try the controller handler first, unless it's an alphanumeric keyboard device.
//                // Otherwise, controller handler will eat keyboard d-pad events.
//                handled = controllerHandler.handleButtonDown(event);
//            } else {
//                if (event.getKeyCode() == KeyEvent.KEYCODE_BUTTON_X) {
//                    return handleKeyDown(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_CENTER));
//                }
//            }
//        }
//
//        // Try the keyboard handler if it wasn't handled as a game controller
//        if (!handled) {
//            // Let this method take duplicate key down events
//            if (handleSpecialKeys(event.getKeyCode(), true)) {
//                return true;
//            }
//
//            // Pass through keyboard input if we're not grabbing
//            if (!grabbedInput) {
//                return false;
//            }
//
//            // We'll send it as a raw key event if we have a key mapping, otherwise we'll send it
//            // as UTF-8 text (if it's a printable character).
//            short translated = keyboardTranslator.translate(event.getKeyCode(), event.getDeviceId());
//            Log.d("translated key", translated+"");
//            if (translated == 0) {
//                // Make sure it has a valid Unicode representation and it's not a dead character
//                // (which we don't support). If those are true, we can send it as UTF-8 text.
//                //
//                // NB: We need to be sure this happens before the getRepeatCount() check because
//                // UTF-8 events don't auto-repeat on the host side.
//                int unicodeChar = event.getUnicodeChar();
//                if ((unicodeChar & KeyCharacterMap.COMBINING_ACCENT) == 0 && (unicodeChar & KeyCharacterMap.COMBINING_ACCENT_MASK) != 0) {
//                    conn.sendUtf8Text(""+(char)unicodeChar);
//                    return true;
//                }
//
//                return false;
//            }
//
//            // Eat repeat down events
//            if (event.getRepeatCount() > 0) {
//                return true;
//            }
//
//            conn.sendKeyboardInput(translated, KeyboardPacket.KEY_DOWN, getModifierState(event),
//                    keyboardTranslator.hasNormalizedMapping(event.getKeyCode(), event.getDeviceId()) ? 0 : MoonBridge.SS_KBE_FLAG_NON_NORMALIZED);
//        }
//
//        return true;
//    }
//
//    @Override
//    public boolean onKeyUp(int keyCode, KeyEvent event) {
//        Log.d("Check up", keyCode+"");
//       /* if (event.getKeyCode() == KeyEvent.KEYCODE_META_LEFT) {
//            // Handle Meta Left key release
//            Toast.makeText(this, "Meta Left key released", Toast.LENGTH_SHORT).show();
//            return true; // Indicate that you handled the event
//        }*/
//        return handleKeyUp(event) || super.onKeyUp(keyCode, event);
//    }
//
//    @Override
//    public boolean handleKeyUp(KeyEvent event) {
//        heartbeatService.setLastInputTime(System.currentTimeMillis());
//
//        // Pass-through virtual navigation keys
//        if ((event.getFlags() & KeyEvent.FLAG_VIRTUAL_HARD_KEY) != 0) {
//            return false;
//        }
//
//        // Handle a synthetic back button event that some Android OS versions
//        // create as a result of a right-click.
//        int eventSource = event.getSource();
//        LimeLog.info("EventSource" + eventSource);
//        LimeLog.info("EventScanCode" + event.getScanCode());
//        LimeLog.info("EventKeyCode" + event.getKeyCode());
//        if ((eventSource == InputDevice.SOURCE_MOUSE ||
//                eventSource == InputDevice.SOURCE_MOUSE_RELATIVE) &&
//                event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
//
//            // Send the right mouse button event if mouse back and forward
//            // are disabled. If they are enabled, handleMotionEvent() will take
//            // care of this.
//            if (!prefConfig.mouseNavButtons) {
//                conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_RIGHT);
//            }
//
//            // Always return true, otherwise the back press will be propagated
//            // up to the parent and finish the activity.
//            return true;
//        }  else if (eventSource != InputDevice.SOURCE_TOUCHSCREEN) {
//            if (event.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER &&
//                    showMenuClicksCount == SHOW_MENU_MAX_CLICKS) {
//                controllerConnectedFlag = true;
//                showMenuClicksCount = 1;
//                showMenuStartIntervalTime = 0;
//
//                return true;
//            }
//
//            if (eventSource != 0x501 && DeviceUtils.isTv(this) && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
//                //notificationService.showQuitDynamicDialog(getString(in.oneplay.R.string.quit_message), getString(in.oneplay.R.string.quit_title_message), true, getString(in.oneplay.R.string.quit_button), getString(in.oneplay.R.string.cancel));
//                return true;
//            }
//
//            if (!streamView.hasFocus() && (
//                    event.getKeyCode() == KeyEvent.KEYCODE_DPAD_LEFT ||
//                            event.getKeyCode() == KeyEvent.KEYCODE_DPAD_UP ||
//                            event.getKeyCode() == KeyEvent.KEYCODE_DPAD_RIGHT ||
//                            event.getKeyCode() == KeyEvent.KEYCODE_DPAD_DOWN
//            )) {
//                return false;
//            }
//        }
//
//        boolean handled = false;
//        if (ControllerHandler.isGameControllerDevice(event.getDevice())) {
//            if (streamView.hasFocus()) {
//                // Always try the controller handler first, unless it's an alphanumeric keyboard device.
//                // Otherwise, controller handler will eat keyboard d-pad events.
//                handled = controllerHandler.handleButtonUp(event);
//            } else {
//                if (event.getKeyCode() == KeyEvent.KEYCODE_BUTTON_B) {
//                   // hideKeyboard();
//                    return true;
//                } else if (event.getKeyCode() == KeyEvent.KEYCODE_BUTTON_X) {
//                    return handleKeyDown(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_CENTER));
//                }
//            }
//        }
//
//        if (!streamView.hasFocus() && event.getKeyCode() == KeyEvent.KEYCODE_BACK && event.getScanCode()!= 158) {
//            //hideKeyboard();
//            return true;
//        }
//
//        // Try the keyboard handler if it wasn't handled as a game controller
//        Log.d("translated key handled", handled+"");
//        if (!handled) {
//            if (handleSpecialKeys(event.getKeyCode(), false)) {
//                return true;
//            }
//
//            // Pass through keyboard input if we're not grabbing
//            if (!grabbedInput) {
//                return false;
//            }
//
//            short translated = keyboardTranslator.translate(event.getKeyCode(), event.getDeviceId());
//            Log.d("translated key up", translated+"");
//            if (translated == 0) {
//                // If we sent this event as UTF-8 on key down, also report that it was handled
//                // when we get the key up event for it.
//                int unicodeChar = event.getUnicodeChar();
//                return (unicodeChar & KeyCharacterMap.COMBINING_ACCENT) == 0 && (unicodeChar & KeyCharacterMap.COMBINING_ACCENT_MASK) != 0;
//            }
//
//            conn.sendKeyboardInput(translated, KeyboardPacket.KEY_UP, getModifierState(event),
//                    keyboardTranslator.hasNormalizedMapping(event.getKeyCode(), event.getDeviceId()) ? 0 : MoonBridge.SS_KBE_FLAG_NON_NORMALIZED);
//        }
//
//        return true;
//    }
//
//    @Override
//    public boolean onKeyMultiple(int keyCode, int repeatCount, KeyEvent event) {
//        return handleKeyMultiple(event) || super.onKeyMultiple(keyCode, repeatCount, event);
//    }
//
//    private boolean handleKeyMultiple(KeyEvent event) {
//        // We can receive keys from a software keyboard that don't correspond to any existing
//        // KEYCODE value. Android will give those to us as an ACTION_MULTIPLE KeyEvent.
//        //
//        // Despite the fact that the Android docs say this is unused since API level 29, these
//        // events are still sent as of Android 13 for the above case.
//        //
//        // For other cases of ACTION_MULTIPLE, we will not report those as handled so hopefully
//        // they will be passed to us again as regular singular key events.
//        LimeLog.info("EventSource" + event.getSource());
//        LimeLog.info("EventScanCode" + event.getScanCode());
//        LimeLog.info("EventKeyCode" + event.getKeyCode());
//        if (event.getKeyCode() != KeyEvent.KEYCODE_UNKNOWN || event.getCharacters() == null) {
//            return false;
//        }
//
//        conn.sendUtf8Text(event.getCharacters());
//        return true;
//    }
//
//    final float SCROLL_REDUCTION_FACTOR = 2.0f;
//    private TouchContext getTouchContext(int actionIndex)
//    {
//        if (actionIndex < touchContextMap.length) {
//            return touchContextMap[actionIndex];
//        }
//        else {
//            return null;
//        }
//    }
//
//    @Override
//    public void toggleKeyboard() {
//        LimeLog.info("Toggling keyboard overlay");
//    }
//
//
//
//    @Override
//    public void showSettings() {
//        controllerConnectedFlag = true;
//    }
//
//    // Returns true if the event was consumed
//    // NB: View is only present if called from a view callback
//    private boolean handleMotionEvent(View view, MotionEvent event) {
//        heartbeatService.setLastInputTime(System.currentTimeMillis());
//        // Pass through keyboard input if we're not grabbing
//        if (!grabbedInput) {
//            return false;
//        }
//
//        int eventSource = event.getSource();
//        if ((eventSource & InputDevice.SOURCE_CLASS_JOYSTICK) != 0) {
//            if (streamView.hasFocus()) {
//                if (controllerHandler != null && controllerHandler.handleMotionEvent(event)) {
//                    return true;
//                }
//            } else {
//                if (event.getAxisValue(MotionEvent.AXIS_HAT_X) > 0) {
//                    gamepadPressedDpadButton = KeyEvent.KEYCODE_DPAD_RIGHT;
//                } else if (event.getAxisValue(MotionEvent.AXIS_HAT_X) < 0) {
//                    gamepadPressedDpadButton = KeyEvent.KEYCODE_DPAD_LEFT;
//                } else if (event.getAxisValue(MotionEvent.AXIS_HAT_Y) > 0) {
//                    gamepadPressedDpadButton = KeyEvent.KEYCODE_DPAD_DOWN;
//                } else if (event.getAxisValue(MotionEvent.AXIS_HAT_Y) < 0) {
//                    gamepadPressedDpadButton = KeyEvent.KEYCODE_DPAD_UP;
//                } else {
//                    gamepadPressedDpadButton = 0;
//
//                    return handleKeyUp(new KeyEvent(KeyEvent.ACTION_UP, gamepadPressedDpadButton));
//                }
//
//                return handleKeyDown(new KeyEvent(KeyEvent.ACTION_DOWN, gamepadPressedDpadButton));
//            }
//        }
//        else if ((eventSource & InputDevice.SOURCE_CLASS_POINTER) != 0 ||
//                (eventSource & InputDevice.SOURCE_CLASS_POSITION) != 0 ||
//                eventSource == InputDevice.SOURCE_MOUSE_RELATIVE)
//        {
//            // This case is for mice and non-finger touch devices
//            if (eventSource == InputDevice.SOURCE_MOUSE ||
//                    (eventSource & InputDevice.SOURCE_CLASS_POSITION) != 0 || // SOURCE_TOUCHPAD
//                    eventSource == InputDevice.SOURCE_MOUSE_RELATIVE ||
//                    (event.getPointerCount() >= 1 &&
//                            (event.getToolType(0) == MotionEvent.TOOL_TYPE_MOUSE ||
//                                    event.getToolType(0) == MotionEvent.TOOL_TYPE_STYLUS ||
//                                    event.getToolType(0) == MotionEvent.TOOL_TYPE_ERASER)) ||
//                    eventSource == 12290) // 12290 = Samsung DeX mode desktop mouse
//            {
//                int buttonState = event.getButtonState();
//                int changedButtons = buttonState ^ lastButtonState;
//
//                // The DeX touchpad on the Fold 4 sends proper right click events using BUTTON_SECONDARY,
//                // but doesn't send BUTTON_PRIMARY for a regular click. Instead it sends ACTION_DOWN/UP,
//                // so we need to fix that up to look like a sane input event to process it correctly.
//                if (eventSource == 12290) {
//                    if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
//                        buttonState |= MotionEvent.BUTTON_PRIMARY;
//                    }
//                    else if (event.getAction() == MotionEvent.ACTION_UP) {
//                        buttonState &= ~MotionEvent.BUTTON_PRIMARY;
//                    }
//                    else {
//                        // We may be faking the primary button down from a previous event,
//                        // so be sure to add that bit back into the button state.
//                        buttonState |= (lastButtonState & MotionEvent.BUTTON_PRIMARY);
//                    }
//
//                    changedButtons = buttonState ^ lastButtonState;
//                }
//
//                // Ignore mouse input if we're not capturing from our input source
//                if (!inputCaptureProvider.isCapturingActive()) {
//                    // We return true here because otherwise the events may end up causing
//                    // Android to synthesize d-pad events.
//                    return true;
//                }
//
//                // Always update the position before sending any button events. If we're
//                // dealing with a stylus without hover support, our position might be
//                // significantly different than before.
//                if (inputCaptureProvider.eventHasRelativeMouseAxes(event)) {
//                    // Send the deltas straight from the motion event
//                    short deltaX = (short)inputCaptureProvider.getRelativeAxisX(event);
//                    short deltaY = (short)inputCaptureProvider.getRelativeAxisY(event);
//
//                    if (deltaX != 0 || deltaY != 0) {
//                        if (prefConfig.absoluteMouseMode) {
//                            conn.sendMouseMoveAsMousePosition(deltaX, deltaY, (short)view.getWidth(), (short)view.getHeight());
//                        }
//                        else {
//                            conn.sendMouseMove(deltaX, deltaY);
//                        }
//                    }else{
//                        if(event.getToolType(0) == MotionEvent.TOOL_TYPE_FINGER){
//                            // 1#fixForAndroid-15 touchpad
//                            handleTouchpadForPrimeOSAndroid15(view,event);
//                        }
//                    }
//                }
//                else if ((eventSource & InputDevice.SOURCE_CLASS_POSITION) != 0) {
//                    // If this input device is not associated with the view itself (like a trackpad),
//                    // we'll convert the device-specific coordinates to use to send the cursor position.
//                    // This really isn't ideal but it's probably better than nothing.
//                    //
//                    // Trackpad on newer versions of Android (Oreo and later) should be caught by the
//                    // relative axes case above. If we get here, we're on an older version that doesn't
//                    // support pointer capture.
//                    InputDevice device = event.getDevice();
//                    if (device != null) {
//                        InputDevice.MotionRange xRange = device.getMotionRange(MotionEvent.AXIS_X, eventSource);
//                        InputDevice.MotionRange yRange = device.getMotionRange(MotionEvent.AXIS_Y, eventSource);
//
//                        // All touchpads coordinate planes should start at (0, 0)
//                        if (xRange != null && yRange != null && xRange.getMin() == 0 && yRange.getMin() == 0) {
//                            int xMax = (int)xRange.getMax();
//                            int yMax = (int)yRange.getMax();
//
//                            // Touchpads must be smaller than (65535, 65535)
//                            if (xMax <= Short.MAX_VALUE && yMax <= Short.MAX_VALUE) {
//                                conn.sendMousePosition((short)event.getX(), (short)event.getY(),
//                                        (short)xMax, (short)yMax);
//                            }
//                        }
//                    }
//                }
//                else if (view != null) {
//                    // Otherwise send absolute position based on the view for SOURCE_CLASS_POINTER
//                    updateMousePosition(view, event);
//                }
//
//                if (event.getActionMasked() == MotionEvent.ACTION_SCROLL) {
//                    // Send the vertical scroll packet
//                    conn.sendMouseHighResScroll((short)(event.getAxisValue(MotionEvent.AXIS_VSCROLL) * 120));
//                    conn.sendMouseHighResHScroll((short)(event.getAxisValue(MotionEvent.AXIS_HSCROLL) * 120));
//                }
//
//                if ((changedButtons & MotionEvent.BUTTON_PRIMARY) != 0) {
//                    if ((buttonState & MotionEvent.BUTTON_PRIMARY) != 0) {
//                        conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_LEFT);
//                    }
//                    else {
//                        conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_LEFT);
//                    }
//                }
//
//                // Mouse secondary or stylus primary is right click (stylus down is left click)
//                if ((changedButtons & (BUTTON_SECONDARY | MotionEvent.BUTTON_STYLUS_PRIMARY)) != 0) {
//                    if ((buttonState & (BUTTON_SECONDARY | MotionEvent.BUTTON_STYLUS_PRIMARY)) != 0) {
//                        conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_RIGHT);
//                    }
//                    else {
//                        conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_RIGHT);
//                    }
//                }
//
//                // Mouse tertiary or stylus secondary is middle click
//                if ((changedButtons & (MotionEvent.BUTTON_TERTIARY | MotionEvent.BUTTON_STYLUS_SECONDARY)) != 0) {
//                    if ((buttonState & (MotionEvent.BUTTON_TERTIARY | MotionEvent.BUTTON_STYLUS_SECONDARY)) != 0) {
//                        conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_MIDDLE);
//                    }
//                    else {
//                        conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_MIDDLE);
//                    }
//                }
//
//                if (prefConfig.mouseNavButtons) {
//                    if ((changedButtons & MotionEvent.BUTTON_BACK) != 0) {
//                        if ((buttonState & MotionEvent.BUTTON_BACK) != 0) {
//                            conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_X1);
//                        }
//                        else {
//                            conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_X1);
//                        }
//                    }
//
//                    if ((changedButtons & MotionEvent.BUTTON_FORWARD) != 0) {
//                        if ((buttonState & MotionEvent.BUTTON_FORWARD) != 0) {
//                            conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_X2);
//                        }
//                        else {
//                            conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_X2);
//                        }
//                    }
//                }
//
//                // Handle stylus presses
//                if (event.getPointerCount() == 1 && event.getActionIndex() == 0) {
//                    if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
//                        if (event.getToolType(0) == MotionEvent.TOOL_TYPE_STYLUS) {
//                            lastAbsTouchDownTime = event.getEventTime();
//                            lastAbsTouchDownX = event.getX(0);
//                            lastAbsTouchDownY = event.getY(0);
//
//                            // Stylus is left click
//                            conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_LEFT);
//                        } else if (event.getToolType(0) == MotionEvent.TOOL_TYPE_ERASER) {
//                            lastAbsTouchDownTime = event.getEventTime();
//                            lastAbsTouchDownX = event.getX(0);
//                            lastAbsTouchDownY = event.getY(0);
//
//                            // Eraser is right click
//                            conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_RIGHT);
//                        }
//                    }
//                    else if (event.getActionMasked() == MotionEvent.ACTION_UP || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
//                        if (event.getToolType(0) == MotionEvent.TOOL_TYPE_STYLUS) {
//                            lastAbsTouchUpTime = event.getEventTime();
//                            lastAbsTouchUpX = event.getX(0);
//                            lastAbsTouchUpY = event.getY(0);
//
//                            // Stylus is left click
//                            conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_LEFT);
//                        } else if (event.getToolType(0) == MotionEvent.TOOL_TYPE_ERASER) {
//                            lastAbsTouchUpTime = event.getEventTime();
//                            lastAbsTouchUpX = event.getX(0);
//                            lastAbsTouchUpY = event.getY(0);
//
//                            // Eraser is right click
//                            conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_RIGHT);
//                        }
//                    }
//                }
//
//                lastButtonState = buttonState;
//            }
//            // This case is for fingers
//            else
//            {
//                LimeLog.info("EventSource else" + event.getSource());
//                if (virtualController != null &&
//                        (virtualController.getControllerMode() == VirtualController.ControllerMode.MoveButtons ||
//                                virtualController.getControllerMode() == VirtualController.ControllerMode.ResizeButtons)) {
//                    // Ignore presses when the virtual controller is being configured
//                    return true;
//                }
//
//
//                if (trySendTouchEvent(view, event)) {
//                    // If this host supports touch events and absolute touch is enabled,
//                    // send it directly as a touch event.
//                    LimeLog.info("Touch.............."+event);
//                    return true;
//                }
//
//
//                // If this is the parent view, we'll offset our coordinates to appear as if they
//                // are relative to the StreamView like our StreamView touch events are.
//                float xOffset, yOffset;
//                // Get previous midpoint (you'll need to store this from the previous event)
//
//                if (view != streamView && !prefConfig.touchscreenTrackpad) {
//                    xOffset = -streamView.getX();
//                    yOffset = -streamView.getY();
//                }
//                else {
//                    xOffset = 0.f;
//                    yOffset = 0.f;
//                }
//
//                int actionIndex = event.getActionIndex();
//
//                int eventX = (int)(event.getX(actionIndex) + xOffset);
//                int eventY = (int)(event.getY(actionIndex) + yOffset);
//
//               /* if (event.getActionButton() != BUTTON_SECONDARY && event.getToolType(0) == MotionEvent.TOOL_TYPE_FINGER) {
//                    byte eventType = getLiTouchTypeFromEvent(event);
//                    sendTouchEventForPointer(view, event, eventType, event.getActionIndex());
//                    return true;
//                }*/
//
//                if (event.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN &&
//                        event.getPointerCount() == 3) { // Special handling for 3 finger gesture
//                    LimeLog.info("check three fingure down" + event.getPointerCount());
//                    // Three fingers down
//                    threeFingerDownTime = event.getEventTime();
//                    // Cancel the first and second touches to avoid
//                    // erroneous events
//                    for (TouchContext aTouchContext : touchContextMap) {
//                        aTouchContext.cancelTouch();
//                    }
//
//                    return true;
//                }
//
//
//                TouchContext context = getTouchContext(actionIndex);
//                if (context == null) {
//                    return false;
//                }
//                LimeLog.info("event.getPointerCount()" + event.getPointerCount());
//                LimeLog.info("event.getActionIndex()" + event.getActionIndex());
//                LimeLog.info("event.getActionButton()" + event.getActionButton());
//                LimeLog.info("event.getActionButton()" + event.getToolType(0));
//                LimeLog.info("event.getActionButton()" + event.getButtonState());
//                LimeLog.info("event.getActionButton() == BUTTON_SECONDARY" + String.valueOf(event.getActionButton() == BUTTON_SECONDARY));
//                LimeLog.info("event" + event);
//
//                boolean twoFingerTapDetected = false;
//                switch (event.getActionMasked())
//                {
//                    case MotionEvent.ACTION_POINTER_DOWN:
//                    case MotionEvent.ACTION_DOWN:
//                        initialTouchX = event.getX();
//                        initialTouchY = event.getY();
//                        for (TouchContext touchContext : touchContextMap) {
//                            touchContext.setPointerCount(event.getPointerCount());
//                        }
//                        context.touchDownEvent(eventX, eventY, event.getEventTime(), true);
//                        break;
//                    case MotionEvent.ACTION_POINTER_UP:
//                    case MotionEvent.ACTION_UP:
//                        LimeLog.info("event.getActionButton()" + event.getActionButton());
//                        if (event.getPointerCount() == 1 &&
//                                (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || (event.getFlags() & MotionEvent.FLAG_CANCELED) == 0)) {
//                            // All fingers up
//                            if (event.getEventTime() - threeFingerDownTime < THREE_FINGER_TAP_THRESHOLD) {
//                                // This is a 3 finger tap to bring up the keyboard
//                                /*if (!isPrimeOS())*/ toggleKeyboard();
//                                return true;
//                            }/* else {
//                                if (event.getAction() == MotionEvent.ACTION_UP && isTwoFingerTap(event)) {
//                                    LimeLog.info("Two-finger tap detected in onGenericMotionEvent.");
//                                    return true;
//                                }
//                            }*/
//                        }
//                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && (event.getFlags() & MotionEvent.FLAG_CANCELED) != 0) {
//                            context.cancelTouch();
//                        }
//                        else {
//                            context.touchUpEvent(eventX, eventY, event.getEventTime());
//                        }
//
//                        for (TouchContext touchContext : touchContextMap) {
//                            touchContext.setPointerCount(event.getPointerCount() - 1);
//                        }
//                        if (actionIndex == 0 && event.getPointerCount() > 1 && !context.isCancelled()) {
//                            // The original secondary touch now becomes primary
//                            context.touchDownEvent(
//                                    (int)(event.getX(1) + xOffset),
//                                    (int)(event.getY(1) + yOffset),
//                                    event.getEventTime(), false);
//                        }
//                        break;
//                    case MotionEvent.ACTION_SCROLL:
//                    case MotionEvent.ACTION_MOVE:
//                        // ACTION_MOVE is special because it always has actionIndex == 0
//                        // We'll call the move handlers for all indexes manually
//                        // First process the historical events
//                        for (int i = 0; i < event.getHistorySize(); i++) {
//                            for (TouchContext aTouchContextMap : touchContextMap) {
//                                if (aTouchContextMap.getActionIndex() < event.getPointerCount())
//                                {
//                                    aTouchContextMap.touchMoveEvent(
//                                            (int)(event.getHistoricalX(aTouchContextMap.getActionIndex(), i) + xOffset),
//                                            (int)(event.getHistoricalY(aTouchContextMap.getActionIndex(), i) + yOffset),
//                                            event.getHistoricalEventTime(i));
//                                }
//                            }
//                        }
//
//                        if (event.getToolType(0) == MotionEvent.TOOL_TYPE_FINGER) {
//                            float deltaX = event.getX() - initialTouchX;
//                            float deltaY = event.getY() - initialTouchY;
//                            // Calculate scroll values with reduction factor
//                            short scrollValueX = (short) ((deltaX / SCROLL_REDUCTION_FACTOR) * 30);
//                            short scrollValueY = (short) ((deltaY / SCROLL_REDUCTION_FACTOR) * 30);
//                            // Check movement direction and threshold
//                            if (Math.abs(deltaY) > Math.abs(deltaX)) {
//                                // Send vertical scroll
//                                Log.d("Scroll event","Vertical scroll");
//                                Log.d("Scroll Value ", "scrollValueX: " + scrollValueX);
//                                Log.d("Scroll Value ", "scrollValueY: " + scrollValueY);
//                                conn.sendMouseHighResScroll(scrollValueY);
//                                conn.sendMouseHighResHScroll((short) 0);
//                            } else if (Math.abs(deltaX) > Math.abs(deltaY)) {
//                                // Send horizontal scroll
//                                Log.d("Scroll event","Horizontal scroll");
//                                Log.d("Scroll Value ", "scrollValueX: " + scrollValueX);
//                                Log.d("Scroll Value ", "scrollValueY: " + scrollValueY);
//                                conn.sendMouseHighResHScroll(scrollValueX);
//                                conn.sendMouseHighResScroll((short) 0);
//                            }
//
//                            // Update initial touch position for next move event
//                            initialTouchX = event.getX();
//                            initialTouchY = event.getY();
//                        }
//                   /*     // Now process the current values
//                        for (TouchContext aTouchContextMap : touchContextMap) {
//                            if (aTouchContextMap.getActionIndex() < event.getPointerCount())
//                            {
//                         *//*   aTouchContextMap.touchMoveEvent(
//                                    (int)(event.getX(aTouchContextMap.getActionIndex()) + xOffset),
//                                    (int)(event.getY(aTouchContextMap.getActionIndex()) + yOffset),
//                                    event.getEventTime());*//*
//
//                                int currentX = (int) (event.getX(aTouchContextMap.getActionIndex()) + xOffset);
//                                int currentY = (int) (event.getY(aTouchContextMap.getActionIndex()) + yOffset);
//                                conn.sendMousePosition((short) initialTouchX, (short) initialTouchY,
//                                        (short) streamView.getWidth(), (short) streamView.getHeight());
//                                processTouchMove(aTouchContextMap, currentX, currentY, event.getEventTime());
//                            }
//                        }*/
//                        break;
//                    case MotionEvent.ACTION_CANCEL:
//                        for (TouchContext aTouchContext : touchContextMap) {
//                            aTouchContext.cancelTouch();
//                            aTouchContext.setPointerCount(0);
//                        }
//                        break;
//                    default:
//                        return false;
//                }
//            }
//
//            // Handled a known source
//            return true;
//        }
//
//        // Unknown class
//        return false;
//    }
//
//
//    //3# fix toucpad for android 15 (fixed tap)
//
//    private void handleTouchpadForPrimeOSAndroid15(View view, MotionEvent event) {
//
//        if(event .getAction() == MotionEvent.ACTION_DOWN){
//            ignoreNextMoveAfterScroll = event.getAction() != MotionEvent.ACTION_DOWN;
//        }
//        if(ignoreNextMoveAfterScroll){
//            return;
//        }
//        int action = event.getActionMasked();
//        int pointers = event.getPointerCount();
//
//        boolean isHover =
//                action == MotionEvent.ACTION_HOVER_MOVE ||
//                        action == MotionEvent.ACTION_HOVER_ENTER ||
//                        action == MotionEvent.ACTION_HOVER_EXIT;
//
//        // ---------------- HOVER ----------------
//        if (isHover && pointers == 1) {
//            handleHoverMove(view, event);
//            return;
//        }
//
//        // ---------------- TWO FINGER SCROLL ----------------
//        if (pointers == 2) {
//            handleTwoFingerScrollingForPrimeOSAndroid15(event);
//            return;
//        }
//
//        switch (action) {
//
//            case MotionEvent.ACTION_DOWN: {
//
//                downX = event.getX();
//                downY = event.getY();
//                lastDownTime = System.currentTimeMillis();
//
//                long now = System.currentTimeMillis();
//                long diff = now - lastTapTime;
//
//                if (diff > 0 && diff <= DOUBLE_TAP_TIMEOUT) {
//                    doubleTapActive = true;
//                    dragPending = true;
//                } else {
//                    doubleTapActive = false;
//                    dragPending = false;
//                }
//
//                lastTapTime = now;
//                mouseDownSent = false;
//                isDraggingActive = false;
//                maybeTap = true;
//                break;
//            }
//
//            case MotionEvent.ACTION_MOVE: {
//
//                float currX = event.getX();
//                float currY = event.getY();
//
//                float dx = currX - downX;
//                float dy = currY - downY;
//                float dist = (float) Math.hypot(dx, dy);
//
//                boolean isPureHover =
//                        !mouseDownSent &&
//                                !doubleTapActive &&
//                                !dragPending &&
//                                !maybeTap &&
//                                event.getPointerCount() == 1;
//
//                if (isPureHover) {
//                    conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_LEFT);
//                }
//
//                // ----- DOUBLE TAP DRAG -----
//                if (doubleTapActive) {
//
//                    if (dragPending && dist > TAP_SLOP_PX) {
//                        dragPending = false;
//                        conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_LEFT);
//                        mouseDownSent = true;
//                        isDraggingActive = true;
//
//                        // ⭐ remember exact drag start time
//                        doubleTapDragStartTime = System.currentTimeMillis();
//                    }
//
//
//                    if (mouseDownSent) {
//
//                        // ⭐ delay only for double-tap drag (fixes desktop & char selection)
//                        long sinceDown = System.currentTimeMillis() - doubleTapDragStartTime;
//                        if (sinceDown < 40) {
//                            break;
//                        }
//
//                        conn.sendMouseMove((short) dx, (short) dy);
//                        downX = currX;
//                        downY = currY;
//                        maybeTap = false;
//                    }
//
//                    break;
//                }
//
//                // ----- NORMAL DRAG -----
//                if (!doubleTapActive && event.getPointerCount() == 1) {
//
//                    if (!mouseDownSent && dist > TAP_SLOP_PX) {
//                        mouseDownSent = true;
//                        isDraggingActive = true;
//                    }
//
//                    if (mouseDownSent) {
//                        conn.sendMouseMove((short) dx, (short) dy);
//                        downX = currX;
//                        downY = currY;
//                        maybeTap = false;
//                    } else {
//                        conn.sendMouseMove((short) dx, (short) dy);
//                        downX = currX;
//                        downY = currY;
//                    }
//                }
//
//                break;
//            }
//
//
//            case MotionEvent.ACTION_UP: {
//
//                if (mouseDownSent || isDraggingActive) {
//                    conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_LEFT);
//
//                } else if (maybeTap
//                        && !ignoreTapEvent
//                        && System.currentTimeMillis() - lastDownTime < TAP_TIMEOUT_MS) {
//
//                    conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_LEFT);
//                    conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_LEFT);
//                }
//
//                doubleTapActive = false;
//                dragPending = false;
//                mouseDownSent = false;
//                isDraggingActive = false;
//                maybeTap = false;
//                ignoreTapEvent = false;
//                break;
//            }
//        }
//    }
//    private void handleHoverMove(View view, MotionEvent event) {
//
//        if (ignoreNextMoveAfterScroll) return;
//        int screenWidth = view.getWidth();
//        int screenHeight = view.getHeight();
//
//        if (cursorX == -1 || cursorY == -1) {
//            cursorX = screenWidth / 2f;
//            cursorY = screenHeight / 2f;
//        }
//
//        InputDevice device = event.getDevice();
//        if (device == null) return;
//
//        InputDevice.MotionRange rangeX = device.getMotionRange(MotionEvent.AXIS_X);
//        InputDevice.MotionRange rangeY = device.getMotionRange(MotionEvent.AXIS_Y);
//        if (rangeX == null || rangeY == null) return;
//
//        float normX = (event.getX() - rangeX.getMin()) / rangeX.getRange();
//        float normY = (event.getY() - rangeY.getMin()) / rangeY.getRange();
//
//        float screenX = normX * screenWidth;
//        float screenY = normY * screenHeight;
//
//        if (lastScreenX == -1 || lastScreenY == -1 ||
//                event.getActionMasked() == MotionEvent.ACTION_HOVER_ENTER ||
//                event.getActionMasked() == MotionEvent.ACTION_DOWN) {
//            lastScreenX = screenX;
//            lastScreenY = screenY;
//            lastEventTime = System.currentTimeMillis();
//            return;
//        }
//
//        float dx = screenX - lastScreenX;
//        float dy = screenY - lastScreenY;
//
//        long currentTime = System.currentTimeMillis();
//        long dt = currentTime - lastEventTime;
//        if (dt == 0) dt = 1;
//
//        float speed = (float) Math.sqrt(dx * dx + dy * dy) / dt;
//
//        float accelerationFactor = 1f + (float) Math.pow(speed, 0.1f);
//        accelerationFactor = Math.min(accelerationFactor, 2.0f);
//
//        cursorX += dx * accelerationFactor;
//        cursorY += dy * accelerationFactor;
//
//        cursorX = Math.max(0, Math.min(cursorX, screenWidth));
//        cursorY = Math.max(0, Math.min(cursorY, screenHeight));
//
//        if(dx!=0 && dy !=0){
//            ignoreTapEvent = true;
//        }
//        conn.sendMousePosition((short) cursorX, (short) cursorY,
//                (short) screenWidth, (short) screenHeight);
//
//        lastScreenX = screenX;
//        lastScreenY = screenY;
//        lastEventTime = currentTime;
//
//    }
//
//    private void handleTwoFingerScrollingForPrimeOSAndroid15(MotionEvent event) {
//
//        if (event.getPointerCount() != 2) return;
//
//        float y1 = event.getY(0);
//        float y2 = event.getY(1);
//        float avgY = (y1 + y2) / 2f;
//
//        float x1 = event.getX(0);
//        float x2 = event.getX(1);
//        float avgX = (x1 + x2) / 2f;
//
//        long now = System.currentTimeMillis();
//
//        switch (event.getActionMasked()) {
//
//            case MotionEvent.ACTION_POINTER_DOWN: {
//                // Mark potential two-finger tap (no movement yet)
//                twoFingerMaybeTap = true;
//                lastTwoFingerDownTime = now;
//                lastTwoFingerDownX = avgX;
//                lastTwoFingerDownY = avgY;
//
//                lastScrollY = avgY;
//                lastScrollX = avgX;
//                lastScrollEventTime = now;
//
//                // block single-finger move handling right after a two-finger gesture
//                break;
//            }
//
//            case MotionEvent.ACTION_MOVE: {
//                float dy = avgY - lastScrollY;
//                float dx = avgX - lastScrollX;
//
//                // if fingers drift enough, cancel the two-finger-tap intent
//                float moved = (float) Math.hypot(avgX - lastTwoFingerDownX, avgY - lastTwoFingerDownY);
//                if (moved > TWO_FINGER_TAP_SLOP_PX) {
//                    twoFingerMaybeTap = false;
//                }
//
//                long dt = now - lastScrollEventTime;
//                if (dt < 1) dt = 1;
//
//                float velocityY = Math.abs(dy) / dt;
//                float velocityX = Math.abs(dx) / dt;
//
//                float boostY = 1f + Math.min((float) Math.pow(velocityY, 1.3f), 2.5f);
//                float boostX = 1f + Math.min((float) Math.pow(velocityX, 1.3f), 2.5f);
//
//                // Only treat as scroll if the movement is meaningful
//                if (Math.abs(dy) > 2) {
//                    conn.sendMouseHighResScroll((short) (dy * SCROLL_SENSITIVITY * boostY));
//                    lastScrollY = avgY;
//                    // once we scroll, it's not a tap
//                    twoFingerMaybeTap = false;
//                }
//
//                if (Math.abs(dx) > 2) {
//                    conn.sendMouseHighResHScroll((short) (dx * SCROLL_SENSITIVITY * boostX));
//                    lastScrollX = avgX;
//                    twoFingerMaybeTap = false;
//                }
//
//                lastScrollEventTime = now;
//                break;
//            }
//
//            case MotionEvent.ACTION_POINTER_UP: {
//                // ACTION_POINTER_UP may be received with pointerCount still == 2 by some devices,
//                // so compute time using stored down time.
//                long delta = now - lastTwoFingerDownTime;
//
//                // If it stayed within time threshold and fingers didn't move much -> treat as right-click
//                float moved = (float) Math.hypot(avgX - lastTwoFingerDownX, avgY - lastTwoFingerDownY);
//
//                boolean withinTime = delta > 0 && delta < TAP_TIMEOUT_MS;
//                boolean smallMove = moved <= TWO_FINGER_TAP_SLOP_PX;
//
//                if (twoFingerMaybeTap && withinTime && smallMove) {
//                    // two-finger tap == RIGHT CLICK
//                    conn.sendMouseButtonDown(MouseButtonPacket.BUTTON_RIGHT);
//                    conn.sendMouseButtonUp(MouseButtonPacket.BUTTON_RIGHT);
//                }
//
//                // reset scroll/tap state
//                twoFingerMaybeTap = false;
//                lastScrollX = 0;
//                lastScrollY = 0;
//                ignoreNextMoveAfterScroll = true;
//                lastTwoFingerDownTime = 0;
//                lastTwoFingerDownX = 0f;
//                lastTwoFingerDownY = 0f;
//                break;
//            }
//
//            case MotionEvent.ACTION_CANCEL: {
//                twoFingerMaybeTap = false;
//                ignoreNextMoveAfterScroll = false;
//                lastTwoFingerDownTime = 0;
//                lastTwoFingerDownX = lastTwoFingerDownY = 0f;
//                break;
//            }
//        }
//    }
//
//    private Map<TouchContext, Point> previousPositions = new HashMap<>();
//
//    private void processTouchMove(TouchContext touchContext, int currentX, int currentY, long eventTime) {
//        Point previousPosition = previousPositions.getOrDefault(touchContext, new Point(0, 0));
//
//        if (previousPosition.x == 0 && previousPosition.y == 0) {
//            // First move event, initialize previous position
//            previousPositions.put(touchContext, new Point(currentX, currentY));
//        } else {
//            // Calculate scroll distance and send scroll events
//            calculateAndSendScroll(currentX, currentY, previousPosition, eventTime);
//
//            // Update previous position
//            previousPositions.put(touchContext, new Point(currentX, currentY));
//        }
//
//        touchContext.touchMoveEvent(currentX, currentY, eventTime);
//    }
//
//    private void calculateAndSendScroll(int currentX, int currentY, Point previousPosition, long eventTime) {
//        int scrollDistanceX = currentX - previousPosition.x;
//        int scrollDistanceY = currentY - previousPosition.y;
//        int scrollValueX = Integer.compare(scrollDistanceX, 0);
//        int scrollValueY = Integer.compare(scrollDistanceY, 0);
//        conn.sendMouseHighResScroll((short) (scrollValueY * 30));
//        conn.sendMouseHighResHScroll((short) (scrollValueX * 30));
//    }
//
//    @Override
//    public boolean onGenericMotionEvent(MotionEvent event) {
//        return handleMotionEvent(null, event) || super.onGenericMotionEvent(event);
//    }
//
//    private boolean isTwoFingerTap(MotionEvent event) {
//        long eventTime = event.getEventTime();
//        // Example: check the time between touches is within a tap threshold
//        LimeLog.info("eventTime - event.getDownTime() < TWO_FINGER_TAP_THRESHOLD" + (eventTime - event.getDownTime()));
//        return (eventTime - event.getDownTime() >=81 && eventTime - event.getDownTime() < TWO_FINGER_TAP_THRESHOLD);
//    }
//
//
//    private void updateMousePosition(View touchedView, MotionEvent event) {
//        // X and Y are already relative to the provided view object
//        float eventX, eventY;
//
//        // For our StreamView itself, we can use the coordinates unmodified.
//        if (touchedView == streamView) {
//            eventX = event.getX(0);
//            eventY = event.getY(0);
//        }
//        else {
//            // For the containing background view, we must subtract the origin
//            // of the StreamView to get video-relative coordinates.
//            eventX = event.getX(0) - streamView.getX();
//            eventY = event.getY(0) - streamView.getY();
//        }
//
//        if (event.getPointerCount() == 1 && event.getActionIndex() == 0 &&
//                (event.getToolType(0) == MotionEvent.TOOL_TYPE_ERASER ||
//                        event.getToolType(0) == MotionEvent.TOOL_TYPE_STYLUS))
//        {
//            switch (event.getActionMasked()) {
//                case MotionEvent.ACTION_DOWN:
//                case MotionEvent.ACTION_HOVER_ENTER:
//                case MotionEvent.ACTION_HOVER_EXIT:
//                case MotionEvent.ACTION_HOVER_MOVE:
//                    if (event.getEventTime() - lastAbsTouchUpTime <= STYLUS_UP_DEAD_ZONE_DELAY &&
//                            Math.sqrt(Math.pow(eventX - lastAbsTouchUpX, 2) + Math.pow(eventY - lastAbsTouchUpY, 2)) <= STYLUS_UP_DEAD_ZONE_RADIUS) {
//                        // Enforce a small deadzone between touch up and hover or touch down to allow more precise double-clicking
//                        return;
//                    }
//                    break;
//
//                case MotionEvent.ACTION_MOVE:
//                case MotionEvent.ACTION_UP:
//                    if (event.getEventTime() - lastAbsTouchDownTime <= STYLUS_DOWN_DEAD_ZONE_DELAY &&
//                            Math.sqrt(Math.pow(eventX - lastAbsTouchDownX, 2) + Math.pow(eventY - lastAbsTouchDownY, 2)) <= STYLUS_DOWN_DEAD_ZONE_RADIUS) {
//                        // Enforce a small deadzone between touch down and move or touch up to allow more precise double-clicking
//                        return;
//                    }
//                    break;
//            }
//        }
//
//        // We may get values slightly outside our view region on ACTION_HOVER_ENTER and ACTION_HOVER_EXIT.
//        // Normalize these to the view size. We can't just drop them because we won't always get an event
//        // right at the boundary of the view, so dropping them would result in our cursor never really
//        // reaching the sides of the screen.
//        eventX = Math.min(Math.max(eventX, 0), streamView.getWidth());
//        eventY = Math.min(Math.max(eventY, 0), streamView.getHeight());
//
//        conn.sendMousePosition((short)eventX, (short)eventY, (short)streamView.getWidth(), (short)streamView.getHeight());
//    }
//
//    @Override
//    public boolean onGenericMotion(View view, MotionEvent event) {
//        return handleMotionEvent(view, event);
//    }
//
//    @SuppressLint("ClickableViewAccessibility")
//    @Override
//    public boolean onTouch(View view, MotionEvent event) {
//        if (event.getAction() == MotionEvent.ACTION_DOWN) {
//            // Tell the OS not to buffer input events for us
//            //
//            // NB: This is still needed even when we call the newer requestUnbufferedDispatch()!
//            view.requestUnbufferedDispatch(event);
//        }
//
//        return handleMotionEvent(view, event);
//    }
//
//    @Override
//    public void stageStarting(final String stage) {
//    }
//
//    @Override
//    public void stageComplete(String stage) {
//    }
//
//    private void stopConnection() {
//        if (connecting || connected) {
//            connecting = connected = false;
//            updatePipAutoEnter();
//
//            controllerHandler.stop();
//
//            // Update GameManager state to indicate we're no longer in game
//            UiHelper.notifyStreamEnded(this);
//
//            // Stop may take a few hundred ms to do some network I/O to tell
//            // the server we're going away and clean up. Let it run in a separate
//            // thread to keep things smooth for the UI. Inside moonlight-common,
//            // we prevent another thread from starting a connection before and
//            // during the process of stopping this one.
//            new Thread() {
//                public void run() {
//                    conn.stop(() -> {
//                        if (isNeedRefresh) {
//                            isNeedRefresh = false;
//                            restartActivity();
//                        } else {
//                            quitApp();
//                        }
//
//                        UserSession session = getSession();
//
//
//                        // Log.d("stop connection" , launchEventParam.toString());
//
//                        //         Countly.sharedInstance().events().endEvent(Event.GAME_LAUNCH_EVENT_NAME, launchEventParam, 1, 0);
//                    });
//                }
//            }.start();
//        }
//    }
//
//    @Override
//    public void stageFailed(final String stage, final int portFlags, final int errorCode) {
//        // Perform a connection test if the failure could be due to a blocked port
//        // This does network I/O, so don't do it on the main thread.
//        final int portTestResult = MoonBridge.testClientConnectivity("clientconnectivity.ping.oneplay.in", 443, portFlags);
//        SentryEvent portFlagsEvent = new SentryEvent();
//        portFlagsEvent.setTransaction("portFlags: "+portFlags);
//        portFlagsEvent.setTransaction("portTestResult: "+portTestResult);
//        Sentry.captureEvent(portFlagsEvent);
//        runOnUiThread(new Runnable() {
//            @Override
//            public void run() {
//               /* if (spinner != null) {
//                    spinner.dismiss();
//                    spinner = null;
//                }*/
//
//                if (!displayedFailureDialog) {
//                    displayedFailureDialog = true;
//                    LimeLog.severe(new Exception(stage + " failed: " + errorCode));
//
//                    // If video initialization failed and the surface is still valid, display extra information for the user
//                    if (stage.contains("video") && streamView.getHolder().getSurface().isValid()) {
//                        Toast.makeText(GameCus.this, getResources().getText(in.oneplay.R.string.video_decoder_init_failed), Toast.LENGTH_LONG).show();
//                    }
//
//                    String dialogText = getResources().getString(in.oneplay.R.string.conn_error_msg) + " " + stage +" (error "+errorCode+")";
//
//                    if (portFlags != 0) {
//                        dialogText += "\n\n" + getResources().getString(in.oneplay.R.string.check_ports_msg) + "\n" +
//                                MoonBridge.stringifyPortFlags(portFlags, "\n");
//                    }
//
//                    if (portTestResult != MoonBridge.ML_TEST_RESULT_INCONCLUSIVE && portTestResult != 0)  {
//                        dialogText += "\n\n" + getResources().getString(in.oneplay.R.string.nettest_text_blocked);
//                    }
//
//
//                    //showErrorDialog(getString(in.oneplay.R.string.conn_error_title), dialogText);
//                    //notificationService.showIdealTenMinTimeLeftDynamicDialog(dialogText, getString(in.oneplay.R.string.conn_error_title), true, "Exit");
//
//
//                }
//            }
//        });
//    }
//
//    boolean show_prompt = false;
//    boolean isSessionActive_promt = false;
//    String error_prompt = "";
//    String error_title_prompt = "";
//    List<String> options_ExitCtaType;
//    public int countRetry = 0;
//
//    @Override
//    public void connectionTerminated(final int errorCode) {
//        SentryEvent event = new SentryEvent();
//        event.setTransaction("connectionTerminated "+errorCode);
//        Sentry.captureEvent(event);
//        //retry terminate
//
//        quitReason = Event.QuitReason.error;
//
//        // Perform a connection test if the failure could be due to a blocked port
//        // This does network I/O, so don't do it on the main thread.
//        final int portFlags = MoonBridge.getPortFlagsFromTerminationErrorCode(errorCode);
//        final int portTestResult = MoonBridge.testClientConnectivity("clientconnectivity.ping.oneplay.in", 443, portFlags);
//        SentryEvent portFlagsEvent = new SentryEvent();
//        portFlagsEvent.setTransaction("portFlags: "+portFlags);
//        portFlagsEvent.setTransaction("portTestResult: "+portTestResult);
//        Sentry.captureEvent(portFlagsEvent);
//
//        UserSession session = AuthService.getInstance().getCurrentSession();
//
//
//
//        try {
//            ExitMessageResponse exitResponse = ExitMessageService.getInstance().getResponse();
//
//            if (exitResponse.isTransferUseCase()) {
//                quitReason = Event.QuitReason.transfer;
//            }
//
//            show_prompt = exitResponse.isStatusPrompt();
//
//            //check session available or not
//            isSessionActive_promt = exitResponse.isSessionActive();
//
//            error_prompt = exitResponse.getTerminationMessage();
//            options_ExitCtaType = parseStringToList(exitResponse.getCta());
//            error_title_prompt = exitResponse.getTitleExit();
//            Log.d("Exit...terminate msg", exitResponse.getTerminationMessage());
//            Log.d("Exit..getCTA", exitResponse.getCta());
//            Log.d("Exit...getTitleExit", exitResponse.getTitleExit());
//            Log.d("Exit...isSessionActive", String.valueOf(exitResponse.isSessionActive()));
//
//        } catch (IOException | JSONException e) {
//            LimeLog.severe("Unable to get the exit message API response.", e);
//        }
//
//        if (countRetry <= 2 && isSessionActive_promt) {
//            Log.d("Exit restart", "restart" + String.valueOf(countRetry));
//
//            countRetry = countRetry + 1;
//        } else {
//            //Log.d("stop terminate", terminateEventParams.toString());
//            // Countly.sharedInstance().events().recordEvent(Event.GAME_TERMINATE_EVENT_NAME, terminateEventParams);
//
//            runOnUiThread(new Runnable() {
//                @Override
//                public void run() {
//                    // Let the display go to sleep now
//                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
//
//                    // Ungrab input
//                    setInputGrabState(false);
//
//                    if (!displayedFailureDialog) {
//                        displayedFailureDialog = true;
//                        stopConnection();
//
//                        // Display the error dialog if it was an unexpected termination.
//                        // Otherwise, just finish the activity immediately.
//                        if (errorCode != MoonBridge.ML_ERROR_GRACEFUL_TERMINATION) {
//                            String message;
//
//                            if (portTestResult != MoonBridge.ML_TEST_RESULT_INCONCLUSIVE && portTestResult != 0) {
//                                // If we got a blocked result, that supersedes any other error message
//                                message = getResources().getString(in.oneplay.R.string.nettest_text_blocked);
//                            }
//                            else {
//                                switch (errorCode) {
//                                    case MoonBridge.ML_ERROR_NO_VIDEO_TRAFFIC:
//                                        message = getResources().getString(in.oneplay.R.string.no_video_received_error);
//                                        break;
//
//                                    case MoonBridge.ML_ERROR_NO_VIDEO_FRAME:
//                                        message = getResources().getString(in.oneplay.R.string.no_frame_received_error);
//                                        break;
//
//                                    case MoonBridge.ML_ERROR_UNEXPECTED_EARLY_TERMINATION:
//                                    case MoonBridge.ML_ERROR_PROTECTED_CONTENT:
//                                        message = getResources().getString(in.oneplay.R.string.early_termination_error);
//                                        break;
//
//                                    case MoonBridge.ML_ERROR_FRAME_CONVERSION:
//                                        message = getResources().getString(in.oneplay.R.string.frame_conversion_error);
//                                        break;
//
//                                    default:
//                                        message = getResources().getString(in.oneplay.R.string.conn_terminated_msg);
//                                        break;
//                                }
//                            }
//
//                            SentryEvent event = new SentryEvent();
//                            event.setTransaction("ErrorCode: "+errorCode);
//                            Sentry.captureEvent(event);
//
//                            if (portFlags != 0) {
//                                message += "\n\n" + getResources().getString(in.oneplay.R.string.check_ports_msg) + "\n" +
//                                        MoonBridge.stringifyPortFlags(portFlags, "\n");
//                            }
//
//                            if (NetworkUtils.isOnline(GameCus.this)) {
//                                if (show_prompt) {
//                                    //notificationService.showLittleTimeLeftDynamicDialog(0, options_ExitCtaType, error_prompt, error_title_prompt, true,false);
//                                } else {
//                                    //Log.d("test=====", "finish....");
//                                    //Toast.makeText(GameCus.this, "test===", Toast.LENGTH_SHORT).show();
//                                    //GameCus.this.finish();
//                                    //notificationService.showIdealTenMinTimeLeftDynamicDialog("Unable to connect to server","Connection Error",true,"Ok");
//                                    //notificationService.showLittleTimeLeftDynamicDialog(0,options_ExitCtaType,error_prompt,error_title_prompt,true);
//                                }
//
//                            } else {
//                                if (show_prompt) {
//                                    //notificationService.showLittleTimeLeftDynamicDialog(0, options_ExitCtaType, error_prompt, error_title_prompt, true,false);
//                                } else {
//                                    //Log.d("test=====", "network");
//                                    //Toast.makeText(GameCus.this, "test=== network", Toast.LENGTH_SHORT).show();
//
//                                    //finish();
//                                    //notificationService.showIdealTenMinTimeLeftDynamicDialog("You are not connected to internet. Please connect to the internet and try again.","Connection Error",true,"Ok");
//                                    //notificationService.showIdealTenMinTimeLeftDynamicDialog(getString(in.oneplay.R.string.notification_dialog_no_internet_text), getString(in.oneplay.R.string.notification_dialog_no_internet_error), true, getString(in.oneplay.R.string.notification_dialog_button_successfully_logged_out_text));
//                                    //notificationService.showLittleTimeLeftDynamicDialog(0,options_ExitCtaType,error_prompt,error_title_prompt,true);
//                                }
//
//                            }
//
//                            //LimeLog.getLibLog(30,message, log -> LimeLog.severe(log, new Exception("Connection terminated: " + errorCode + ".")));
//
//                        }
//                    }
//
//                }
//            });
//        }
//
//    }
//
//    @Override
//    public void connectionStatusUpdate(final int connectionStatus) {
//        SentryEvent event = new SentryEvent();
//        event.setTransaction("connectionStatusUpdate "+connectionStatus);
//        Sentry.captureEvent(event);
//        runOnUiThread(new Runnable() {
//            @Override
//            public void run() {
//                if (connectionStatus == MoonBridge.CONN_STATUS_POOR) {
//                    Toast.makeText(GameCus.this, in.oneplay.R.string.poor_connection_msg, Toast.LENGTH_LONG).show();
//                }
//            }
//        });
//    }
//
//
//    @Override
//    public void connectionStarted() {
//        runOnUiThread(new Runnable() {
//            @Override
//            public void run() {
////                runOnUiThread(() -> {
////                    new Handler().postDelayed(() -> progressBar.setVisibility(View.GONE),3000);
////                });
//
//                SentryEvent event = new SentryEvent();
//                event.setTransaction("VM Response received");
//                Sentry.captureEvent(event);
//                connected = true;
//                connecting = false;
////                updatePipAutoEnter();
//
//                // Hide the mouse cursor now after a short delay.
//                // Doing it before dismissing the spinner seems to be undone
//                // when the spinner gets displayed. On Android Q, even now
//                // is too early to capture. We will delay a second to allow
//                // the spinner to dismiss before capturing.
//                Handler h = new Handler();
//                h.postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        setInputGrabState(true);
//                    }
//                }, 500);
//
//                // Keep the display on
//                getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
//
//                // Update GameManager state to indicate we're in game
//                UiHelper.notifyStreamConnected(GameCus.this);
//
//                hideSystemUi(1000);
//            }
//        });
//
//        //Countly.sharedInstance().events().startEvent(Event.GAME_LAUNCH_EVENT_NAME);
//    }
//
//    @Override
//    public void displayMessage(final String message) {
//        runOnUiThread(new Runnable() {
//            @Override
//            public void run() {
//                Toast.makeText(GameCus.this, message, Toast.LENGTH_LONG).show();
//            }
//        });
//    }
//
//    @Override
//    public void displayTransientMessage(final String message) {
//        if (!prefConfig.disableWarnings) {
//            runOnUiThread(new Runnable() {
//                @Override
//                public void run() {
//                    Toast.makeText(GameCus.this, message, Toast.LENGTH_LONG).show();
//                }
//            });
//        }
//    }
//
//    @Override
//    public void rumble(short controllerNumber, short lowFreqMotor, short highFreqMotor) {
//        LimeLog.info(String.format((Locale)null, "Rumble on gamepad %d: %04x %04x", controllerNumber, lowFreqMotor, highFreqMotor));
//
//        controllerHandler.handleRumble(controllerNumber, lowFreqMotor, highFreqMotor);
//    }
//
//    @Override
//    public void rumbleTriggers(short controllerNumber, short leftTrigger, short rightTrigger) {
//        LimeLog.info(String.format((Locale)null, "Rumble on gamepad triggers %d: %04x %04x", controllerNumber, leftTrigger, rightTrigger));
//
//        controllerHandler.handleRumbleTriggers(controllerNumber, leftTrigger, rightTrigger);
//    }
//
//    @Override
//    public void setHdrMode(boolean enabled, byte[] hdrMetadata) {
//        LimeLog.info("Display HDR mode: " + (enabled ? "enabled" : "disabled"));
//        decoderRenderer.setHdrMode(enabled, hdrMetadata);
//    }
//
//    @Override
//    public void setMotionEventState(short controllerNumber, byte motionType, short reportRateHz) {
//        controllerHandler.handleSetMotionEventState(controllerNumber, motionType, reportRateHz);
//    }
//
//    @Override
//    public void setControllerLED(short controllerNumber, byte r, byte g, byte b) {
//        controllerHandler.handleSetControllerLED(controllerNumber, r, g, b);
//    }
//
//    @Override
//    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
//        if (!surfaceCreated) {
//            throw new IllegalStateException("Surface changed before creation!");
//        }
//
//        if (!attemptedConnection) {
//            attemptedConnection = true;
//
//            // Update GameManager state to indicate we're "loading" while connecting
//            UiHelper.notifyStreamConnecting(GameCus.this);
//
//            decoderRenderer.setRenderTarget(holder);
//            conn.start(new AndroidAudioRenderer(GameCus.this, prefConfig.enableAudioFx),
//                    decoderRenderer, GameCus.this);
//        }
//    }
//
//    @Override
//    public void surfaceCreated(SurfaceHolder holder) {
//        float desiredFrameRate  = prefConfig.fps;
//
//        surfaceCreated = true;
//
//        // Android will pick the lowest matching refresh rate for a given frame rate value, so we want
//        // to report the true FPS value if refresh rate reduction is enabled. We also report the true
//        // FPS value if there's no suitable matching refresh rate. In that case, Android could try to
//        // select a lower refresh rate that avoids uneven pull-down (ex: 30 Hz for a 60 FPS stream on
//        // a display that maxes out at 50 Hz).
//       /* if (mayReduceRefreshRate() || desiredRefreshRate < prefConfig.fps) {
//            desiredFrameRate = prefConfig.fps;
//        }
//        else {
//            // Otherwise, we will pretend that our frame rate matches the refresh rate we picked in
//            // prepareDisplayForRendering(). This will usually be the highest refresh rate that our
//            // frame rate evenly divides into, which ensures the lowest possible display latency.
//            desiredFrameRate = desiredRefreshRate;
//        }*/
//
//        // Tell the OS about our frame rate to allow it to adapt the display refresh rate appropriately
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//            // We want to change frame rate even if it's not seamless, since prepareDisplayForRendering()
//            // will not set the display mode on S+ if it only differs by the refresh rate. It depends
//            // on us to trigger the frame rate switch here.
//            holder.getSurface().setFrameRate(desiredFrameRate,
//                    Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE,
//                    Surface.CHANGE_FRAME_RATE_ALWAYS);
//        }
//        else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            holder.getSurface().setFrameRate(desiredFrameRate,
//                    Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE);
//        }
//    }
//
//    @Override
//    public void surfaceDestroyed(SurfaceHolder holder) {
//        if (!surfaceCreated) {
//            throw new IllegalStateException("Surface destroyed before creation!");
//        }
//
//        if (attemptedConnection) {
//            // Let the decoder know immediately that the surface is gone
//            decoderRenderer.prepareForStop();
//
//            if (connected) {
//                stopConnection();
//            }
//        }
//    }
//
//    @Override
//    public void mouseMove(int deltaX, int deltaY) {
//        LimeLog.warning("Mouse button: ");
//        conn.sendMouseMove((short) deltaX, (short) deltaY);
//    }
//
//    @Override
//    public void mouseButtonEvent(int buttonId, boolean down) {
//        byte buttonIndex;
//        LimeLog.warning("Mouse button: ");
//        switch (buttonId)
//        {
//            case EvdevListener.BUTTON_LEFT:
//                buttonIndex = MouseButtonPacket.BUTTON_LEFT;
//                break;
//            case EvdevListener.BUTTON_MIDDLE:
//                buttonIndex = MouseButtonPacket.BUTTON_MIDDLE;
//                break;
//            case EvdevListener.BUTTON_RIGHT:
//                buttonIndex = MouseButtonPacket.BUTTON_RIGHT;
//                break;
//            case EvdevListener.BUTTON_X1:
//                buttonIndex = MouseButtonPacket.BUTTON_X1;
//                break;
//            case EvdevListener.BUTTON_X2:
//                buttonIndex = MouseButtonPacket.BUTTON_X2;
//                break;
//            default:
//                LimeLog.warning("Unhandled button: "+buttonId);
//                return;
//        }
//
//        if (down) {
//            conn.sendMouseButtonDown(buttonIndex);
//        }
//        else {
//            conn.sendMouseButtonUp(buttonIndex);
//        }
//    }
//
//    @Override
//    public void mouseVScroll(byte amount) {
//        conn.sendMouseScroll(amount);
//    }
//
//    @Override
//    public void mouseHScroll(byte amount) {
//        conn.sendMouseHScroll(amount);
//    }
//
//    @Override
//    public void keyboardEvent(boolean buttonDown, short keyCode) {
//        Log.d("Check keyboard ", keyCode+"");
//        short keyMap = keyboardTranslator.translate(keyCode, -1);
//
//        if (keyMap != 0) {
//            // handleSpecialKeys() takes the Android keycode
//            if (handleSpecialKeys(keyCode, buttonDown)) {
//                return;
//            }
//
//            if (buttonDown) {
//                conn.sendKeyboardInput(keyMap, KeyboardPacket.KEY_DOWN, getModifierState(), (byte)0);
//            }
//            else {
//                conn.sendKeyboardInput(keyMap, KeyboardPacket.KEY_UP, getModifierState(), (byte)0);
//            }
//        }
//    }
//
//    @Override
//    public void onSystemUiVisibilityChange(int visibility) {
//        // Don't do anything if we're not connected
//        if (!connected) {
//            return;
//        }
//
//        // This flag is set for all devices
//        if ((visibility & View.SYSTEM_UI_FLAG_FULLSCREEN) == 0) {
//            hideSystemUi(2000);
//        }
//        // This flag is only set on 4.4+
//        else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT &&
//                (visibility & View.SYSTEM_UI_FLAG_HIDE_NAVIGATION) == 0) {
//            hideSystemUi(2000);
//        }
//        // This flag is only set before 4.4+
//        else if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.KITKAT &&
//                (visibility & View.SYSTEM_UI_FLAG_LOW_PROFILE) == 0) {
//            hideSystemUi(2000);
//        }
//    }
//
//    @Override
//    public void onPerfUpdate(final String text) {
//        runOnUiThread(new Runnable() {
//            @Override
//            public void run() {
//                performanceOverlayView.setText(text);
//            }
//        });
//    }
//
//    @Override
//    public void onUsbPermissionPromptStarting() {
//        // Disable PiP auto-enter while the USB permission prompt is on-screen. This prevents
//        // us from entering PiP while the user is interacting with the OS permission dialog.
//        suppressPipRefCount++;
//        updatePipAutoEnter();
//    }
//
//    @Override
//    public void onUsbPermissionPromptCompleted() {
//        suppressPipRefCount--;
//        updatePipAutoEnter();
//    }
//
//    @Override
//    public boolean onKey(View view, int keyCode, KeyEvent keyEvent) {
//        LimeLog.info("EventSourceKey" + keyEvent.getAction());
//        switch (keyEvent.getAction()) {
//            case KeyEvent.ACTION_DOWN:
//                return handleKeyDown(keyEvent);
//            case KeyEvent.ACTION_UP:
//                return handleKeyUp(keyEvent);
//            case KeyEvent.ACTION_MULTIPLE:
//                return handleKeyMultiple(keyEvent);
//            default:
//                return false;
//        }
//    }
//
//    private void refreshActivity() {
//        isNeedRefresh = true;
//        stopConnection();
//    }
//
//    private void restartActivity() {
//        runOnUiThread(() -> {
//
//            //Toast.makeText(GameCus.this, "test=== restart", Toast.LENGTH_SHORT).show();
//
//            this.finish();
//            //ServerHelper.doStart(GameCus.this, currentIntent);
//            startActivity(getIntent());
//
//        });
//    }
//
//    private void forceShowIcons(@NonNull Menu menu) {
//        try {
//            Method method = MenuBuilder.class.getDeclaredMethod("setOptionalIconsVisible", boolean.class);
//            method.setAccessible(true);
//            method.invoke(menu, true);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    private void initCheckboxBehavior(MenuItem item, BiConsumer<Context, Boolean> setter, boolean isNeedRestart) {
//        item.setChecked(!item.isChecked());
//        setter.accept(this, item.isChecked());
//
//
//        if (isNeedRestart) {
//            refreshActivity();
//        }
//    }
//
//
//    private void initCheckboxBehaviorTemp(MenuItem item, boolean isNeedRestart) {
//        item.setChecked(!item.isChecked());
//        // setter.accept(this, item.isChecked());
//
//
//        if (!DeviceUtils.isTv(getApplicationContext())) {
//            DisplayMetrics displayMetrics = new DisplayMetrics();
//            getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
//
//
//            ViewGroup.LayoutParams videoLayoutParams = streamView.getLayoutParams();
//            videoLayoutParams.width = displayMetrics.widthPixels;
//            videoLayoutParams.height = displayMetrics.heightPixels;
//
//            // We cover the entire display's width
//
//            //streamView.setDesiredAspectRatio((double)prefConfig.width / (double)prefConfig.height);
//            //streamView.setLayoutParams(videoLayoutParams);
//
//            Log.d("setDesiredAspectRatio i", String.valueOf(prefConfig.width));
//
//            if (isNeedRestart) {
//                streamView.setDesiredAspectRatio((double) (displayMetrics.widthPixels) / (double) displayMetrics.heightPixels);
//                streamView.requestLayout();
//
//            } else {
//                streamView.setDesiredAspectRatio((double) prefConfig.width / (double) prefConfig.height);
//                streamView.requestLayout();
//
//            }
//            Log.d("setDesiredAspectRatio i", "========================");
//        }
//
//
//
//        /*if (isNeedRestart) {
//            refreshActivity();
//        }*/
//    }
//
//    private AlertDialog createSimpleDialog(int resTitle, int message, Runnable setMethod) {
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        builder.setTitle(resTitle).setMessage(message)
//                .setPositiveButton(in.oneplay.R.string.yes, (dialog, id) -> setMethod.run())
//                .setNegativeButton(in.oneplay.R.string.no, (dialog, id) -> dialog.dismiss());
//        return builder.create();
//    }
//
//    private AlertDialog createListDialog(int currentValue, int resTitle, int resValuesArray,
//                                         int resNamesArray, BiConsumer<Context, String> setMethod) {
//        List<String> valuesList = Arrays.asList(getResources().getStringArray(resValuesArray));
//        //int currentIndex = valuesList.indexOf(String.valueOf(currentValue));
//        AtomicInteger selectedIndex = new AtomicInteger(currentValue);
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        builder.setTitle(resTitle)
//                .setSingleChoiceItems(resNamesArray, currentValue, (dialog, which) -> selectedIndex.set(which))
//                .setPositiveButton(in.oneplay.R.string.ok, (dialog, id) -> {
//                    if (currentValue != selectedIndex.get()) {
//                        SharedPreferences sp = getSharedPreferences("your_prefs", Activity.MODE_PRIVATE);
//                        SharedPreferences.Editor editor = sp.edit();
//                        editor.putInt("your_int_key", selectedIndex.get());
//                        editor.commit();
//                        setMethod.accept(this, valuesList.get(selectedIndex.get()));
//                        refreshActivity();
//                    }
//                })
//                .setNegativeButton(in.oneplay.R.string.cancel, (dialog, id) -> dialog.dismiss());
//        return builder.create();
//    }
//
//    @Override
//    public void onConnected(ControllerHandler.GenericControllerContext context) {
//        runOnUiThread(() -> {
//
//        });
//    }
//
//    @Override
//    public void onDisconnected(ControllerHandler.GenericControllerContext context) {
//
//    }
//
//    boolean flagMaintainance = false;
//    boolean flagStreamStrted = true;
//    int flagMaintainanceTimer = 0;
//    String flagMaintainanceText = "";
//    public String flagMaintainanceBannerChanged = "";
//
//    @Override
//    public void handleHeartbeat(HeartbeatResponse response) {
//        if (response.isDoTerminate()) {
//            // stopConnection();
//        }
//
//        Log.d("responseOnespace ", response.toString());
//        Log.d("response ", "getMsg" + response.getMsg());
//        Log.d("response ", "getAlertMessage" + response.getAlertMessage());
//        Log.d("response ", "getCtaType" + response.getCtaType());
//        Log.d("response ", "pop up title" + response.getPopupTitle());
//        Log.d("response ", "pop up image" + response.getAlertImage());
//        Log.d("response ", "daily" + response.getDailyTimeRemaining());
//        Log.d("response ", "daily" + response.getDailyLimit());
//        Log.d("response ", "status" + response.getStatus());
//
//        Log.d("response ", "time " + response.getTimeRemaining());
//        //Log.d("response ", "maintenance text " + response.getMaintainanceBannerText());
//        //Log.d("response ", "maintenance time " + response.getMaintainance_timer());
//        //Log.d("response ", "maintenance flag" + response.isMaintainance_flag());
//        //Log.d("response ", "latancy text" + response.getLatency_alert());
//        Log.d("response ", "live Stream Status" + response.isDefaultLiveStreamCurrentStatus());
//        Log.d("response ", "HAPPY hOURS" + response.isDefaultHappyHoursTextStatus());
//        Log.d("response ", "5 Min Button CTA" + response.getPlanTypeButtonCta());
//
//
//        if(response.isDefaultLiveStreamCurrentStatus()){
//            runOnUiThread(() ->{
//                // start stream status
//                if(flagStreamStrted){
//                    flagStreamStrted = false;
//                    stream_status = STREAM_RUNNING;
//                }
//            });
//        }
//
////        if (notificationService != null && notificationService.isFirstTimePlayTimeRemainingShowed()) {
////
////            // Log.d("response ","time in sec"+response.getTimeRemaining() );
////            if (notificationService.isCheckTimer(response.getTimeRemaining())) {
////                //runOnUiThread(() -> notificationService.showPlayTimeRemainingNotification(response.getTimeRemaining()));
////
////                String subscriptionMessage = "Your subscription pack will exhaust in " + String.valueOf((int) response.getTimeRemaining() / 60) + " min";
////
////               /* runOnUiThread(() -> notificationService.showVariousIntervalNotification(
////                        subscriptionMessage, (int) response.getTimeRemaining() / 60,response.isDefaultHappyHoursTextStatus(),response.getPlanTypeButtonCta()));
////          */  }
////
////        }
//
//        // dyanamic pop up
//        String variousIntervalNotificationText = response.getAlertMessage();
//        String popupTitle = response.getPopupTitle();
//        flagMaintainance = response.isMaintainance_flag();
//        flagMaintainanceTimer = response.getMaintainance_timer();
//        flagMaintainanceText = response.getMaintainanceBannerText();
//
//
//        /*long timerMaitainance =0;*/
//
//        if (!variousIntervalNotificationText.isEmpty() || !popupTitle.isEmpty()) {
//
//            List<String> optionsCtaType = parseStringToList(response.getCtaType());
//            // check-in for do_terminate
//
//            Log.d("response ", "immediate open the alert" );
//
//            runOnUiThread(() -> notificationService.showLittleTimeLeftDynamicDialog((int) response.getTimeRemaining() / 60, optionsCtaType, variousIntervalNotificationText, popupTitle, response.isDoTerminate(),response.isDefaultHappyHoursTextStatus()));
//        }
//
//        if (response.getTimeRemaining() < HEARTBEAT_LTL_NOTIFICATION_POLICY + 30) { // Plus 1 minute for start showing dialog
////            if (notificationService != null && !notificationService.isFirstTimeLittleTimeLeftDialogShowed()) {
////                // runOnUiThread(() -> notificationService.showLittleTimeLeftDialog((int) response.getTimeRemaining() / 60)); // we believe we will never use too many seconds
////            } else if (response.getTimeRemaining() <= HEARTBEAT_LTL_NOTIFICATION_POLICY && notificationService != null && !notificationService.isLittleTimeLeftNotificationWasShown()) {
////
////               // runOnUiThread(() -> notificationService.showLittleTimeLeftNotification(response.getTimeRemaining(),response.isDefaultHappyHoursTextStatus(),response.getPlanTypeButtonCta()));
////            }
//            return;
//        }
//
//
////        if (notificationService != null &&  notificationService.isLittleTimeLeftNotificationWasShown()) {
////            //runOnUiThread(() -> notificationService.resetState());
////        }
//
//        if (!response.getLatency_alert().equals("")) {
//
//            //runOnUiThread(() -> notificationService.showLatancyRemainingNotification(response.getLatency_alert(), response.getTimeRemaining(), response.getDailyTimeRemaining(),response.isDefaultHappyHoursTextStatus(), response.getPlanTypeButtonCta(), response.getDailyLimit()));
//
//        } else {
//            if (notificationService != null &&  !notificationService.isFirstTimePlayTimeRemainingShowed()) {
//               /* flagMaintainance = true;
//                timerMaitainance = 7000;*/
//                //  runOnUiThread(() -> notificationService.showPlayTimeRemainingNotification(response.getTimeRemaining(), response.getDailyTimeRemaining(),response.isDefaultHappyHoursTextStatus(), response.getPlanTypeButtonCta(), response.getDailyLimit()));
//            }
//        }
//
//
//        if (flagMaintainanceBannerChanged.equals("") || !flagMaintainanceBannerChanged.equals(response.getMaintainanceBannerChanged())){
//            if (notificationService != null) {
//                notificationService.isFirstTimeMaintainanceShowed = false;
//                flagMaintainanceBannerChanged = response.getMaintainanceBannerChanged();
//            }
//        }
//
//        if (flagMaintainance && notificationService != null &&  !notificationService.isFirstTimeMaintainanceShowed() ) {
//
//            notificationService.isFirstTimeMaintainanceShowed = true;
//        }
//
//    }
//
//    public static List<String> parseStringToList(String input) {
//        // Remove brackets and quotation marks, then split by ","
//        String[] elements = input.replace("[", "")
//                .replace("]", "")
//                .replace("\"", "")
//                .split(",");
//
//        // Convert the array to a list
//        return new ArrayList<>(Arrays.asList(elements));
//    }
//
//    //retry call back
///*
//    private void reStartGame(final String token) {
//        if (!token.isEmpty()) {
//            //Log.d("start game..","uri build..");
//
//            Uri uri = new Uri.Builder()
//                    .scheme(BuildConfig.CONNECTION_SCHEME)
//                    .authority(BuildConfig.API_DOMAIN)
//                    .path(BuildConfig.API_GET_SESSION_ENDPOINT)
//                    .encodedQuery("payload=" + token)
//                    .build();
//            Log.d("start game..","uri data"+uri.toString());
//
//            getServerInfo(uri);
//        }
//    }
//*/
//
///*
//    private void getServerInfo(Uri uri) {
//        if (BuildConfig.DEBUG) {
//            LimeLog.info(getResources().getString(in.oneplay.R.string.getting_server_info));
//        }
//        //Log.d("start game..","get server info..");
//        new Thread(() -> {
//            try {
//                Log.d("User session", uri.toString());
//
//                UserSession session = AuthService.getInstance().connectTo(uri);
//                if (session != null) {
//                    Log.d("User session", session.getUserId());
//                    Log.d("User session", session.getGameId());
//                    runOnUiThread(() -> {
//                        connectionRestarted(session);
//                    });
//                }
//            } catch (IOException | JSONException e) {
//                LimeLog.severe(e);
//                displayedFailureDialog = true;
//            }
//        }).start();
//    }
//*/
//
//    public void connectionRestarted(UserSession currentSession) {
//
//        // Warn the user if they're on a metered connection
//        ConnectivityManager connMgr = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
//        if (connMgr.isActiveNetworkMetered()) {
//            displayTransientMessage(getResources().getString(in.oneplay.R.string.conn_metered));
//        }
//
//        // Make sure Wi-Fi is fully powered up
//        WifiManager wifiMgr = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
//        try {
//            highPerfWifiLock = wifiMgr.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Moonlight High Perf Lock");
//            highPerfWifiLock.setReferenceCounted(false);
//            highPerfWifiLock.acquire();
//
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                lowLatencyWifiLock = wifiMgr.createWifiLock(WifiManager.WIFI_MODE_FULL_LOW_LATENCY, "Moonlight Low Latency Lock");
//                lowLatencyWifiLock.setReferenceCounted(false);
//                lowLatencyWifiLock.acquire();
//            }
//        } catch (SecurityException e) {
//            // Some Samsung Galaxy S10+/S10e devices throw a SecurityException from
//            // WifiLock.acquire() even though we have android.permission.WAKE_LOCK in our manifest.
//            LimeLog.warning(e);
//        }
//
//        appName = currentIntent.getStringExtra(EXTRA_APP_NAME);
//        pcName = currentIntent.getStringExtra(EXTRA_PC_NAME);
//
//        String host = GameCus.this.getIntent().getStringExtra(EXTRA_HOST);
//        int port = GameCus.this.getIntent().getIntExtra(EXTRA_PORT, DEFAULT_HTTP_PORT);
//        int httpsPort = GameCus.this.getIntent().getIntExtra(EXTRA_HTTPS_PORT, 0); // 0 is treated as unknown
//        int appId = GameCus.this.getIntent().getIntExtra(EXTRA_APP_ID, StreamConfiguration.INVALID_APP_ID);
//        String uniqueId = GameCus.this.getIntent().getStringExtra(EXTRA_UNIQUE_ID);
//        boolean appSupportsHdr = GameCus.this.getIntent().getBooleanExtra(EXTRA_APP_HDR, false);
//        byte[] derCertData = GameCus.this.getIntent().getByteArrayExtra(EXTRA_SERVER_CERT);
//        X509Certificate derCert = (X509Certificate) currentIntent.getSerializableExtra(EXTRA_SERVER_CERT);
//
//        X509Certificate serverCert = null;
//        try {
//            if (derCert != null) {
//                serverCert = (X509Certificate) CertificateFactory.getInstance("X.509")
//                        .generateCertificate(new ByteArrayInputStream(derCert.getEncoded()));
//            }
//        } catch (CertificateException e) {
//            LimeLog.warning(e);
//        }
//
//        // Update the stream preferences
//        prefConfig = PreferenceConfiguration.readPreferences(this);
//
//        // Initialize the MediaCodec helper before creating the decoder
//        GlPreferences glPrefs = GlPreferences.readPreferences(this);
//        MediaCodecHelper.initialize(this, glPrefs.glRenderer);
//
//        // Check if the user has enabled HDR
//        boolean willStreamHdr = false;
//        if (prefConfig.enableHdr) {
//            // Start our HDR checklist
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                Display display = getWindowManager().getDefaultDisplay();
//                Display.HdrCapabilities hdrCaps = display.getHdrCapabilities();
//
//                // We must now ensure our display is compatible with HDR10
//                if (hdrCaps != null) {
//                    // getHdrCapabilities() returns null on Lenovo Lenovo Mirage Solo (vega), Android 8.0
//                    for (int hdrType : hdrCaps.getSupportedHdrTypes()) {
//                        if (hdrType == Display.HdrCapabilities.HDR_TYPE_HDR10) {
//                            willStreamHdr = true;
//                            break;
//                        }
//                    }
//                }
//
//                if (!willStreamHdr) {
//                    // Nope, no HDR for us :(
//                    Toast.makeText(this, in.oneplay.R.string.display_does_not_support, Toast.LENGTH_LONG).show();
//                }
//            } else {
//                Toast.makeText(this, in.oneplay.R.string.hrd_requires, Toast.LENGTH_LONG).show();
//            }
//        }
//
//        decoderRenderer = new MediaCodecDecoderRenderer(
//                this,
//                prefConfig,
//                new CrashListener() {
//                    @Override
//                    public void notifyCrash(Exception e) {
//                        // The MediaCodec instance is going down due to a crash
//                        // let's tell the user something when they open the app again
//
//                        // We must use commit because the app will crash when we return from this function
//                        tombstonePrefs.edit().putInt("CrashCount", tombstonePrefs.getInt("CrashCount", 0) + 1).commit();
//                        reportedCrash = true;
//                    }
//                },
//                tombstonePrefs.getInt("CrashCount", 0),
//                connMgr.isActiveNetworkMetered(),
//                willStreamHdr,
//                glPrefs.glRenderer,
//                this);
//
//        // Don't stream HDR if the decoder can't support it
//        if (willStreamHdr && !decoderRenderer.isHevcMain10Hdr10Supported() && !decoderRenderer.isAv1Main10Supported()) {
//            willStreamHdr = false;
//            Toast.makeText(this, in.oneplay.R.string.decoder_not_support, Toast.LENGTH_LONG).show();
//        }
//
//        // Display a message to the user if HEVC was forced on but we still didn't find a decoder
//        if (prefConfig.videoFormat == PreferenceConfiguration.FormatOption.FORCE_HEVC && !decoderRenderer.isHevcSupported()) {
//            Toast.makeText(this,  in.oneplay.R.string.no_hevc, Toast.LENGTH_LONG).show();
//        }
//
//        // Display a message to the user if AV1 was forced on but we still didn't find a decoder
//        if (prefConfig.videoFormat == PreferenceConfiguration.FormatOption.FORCE_AV1 && !decoderRenderer.isAv1Supported()) {
//            Toast.makeText(this, in.oneplay.R.string.no_av1, Toast.LENGTH_LONG).show();
//        }
//
//        // H.264 is always supported
//        int supportedVideoFormats = MoonBridge.VIDEO_FORMAT_H264;
//        if (decoderRenderer.isHevcSupported()) {
//            supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_H265;
//            if (willStreamHdr && decoderRenderer.isHevcMain10Hdr10Supported()) {
//                supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_H265_MAIN10;
//            }
//        }
//        if (decoderRenderer.isAv1Supported()) {
//            supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_AV1_MAIN8;
//            if (willStreamHdr && decoderRenderer.isAv1Main10Supported()) {
//                supportedVideoFormats |= MoonBridge.VIDEO_FORMAT_AV1_MAIN10;
//            }
//        }
//
//        int gamepadMask = ControllerHandler.getAttachedControllerMask(this);
//        if (!prefConfig.multiController) {
//            // Always set gamepad 1 present for when multi-controller is
//            // disabled for games that don't properly support detection
//            // of gamepads removed and replugged at runtime.
//            gamepadMask = 1;
//        }
//        if (prefConfig.onscreenController) {
//            // If we're using OSC, always set at least gamepad 1.
//            gamepadMask |= 1;
//        }
//
//        // Set to the optimal mode for streaming
//        float displayRefreshRate = prepareDisplayForRendering();
//        LimeLog.info("Display refresh rate: "+displayRefreshRate);
//
//        // If the user requested frame pacing using a capped FPS, we will need to change our
//        // desired FPS setting here in accordance with the active display refresh rate.
//        int roundedRefreshRate = Math.round(displayRefreshRate);
//        int chosenFrameRate = prefConfig.fps;
///*
//        if (prefConfig.framePacing == PreferenceConfiguration.FRAME_PACING_CAP_FPS) {
//            if (prefConfig.fps >= roundedRefreshRate) {
//                if (prefConfig.fps > roundedRefreshRate + 3) {
//                    // Use frame drops when rendering above the screen frame rate
//                    prefConfig.framePacing = PreferenceConfiguration.FRAME_PACING_BALANCED;
//                    LimeLog.info("Using drop mode for FPS > Hz");
//                } else if (roundedRefreshRate <= 49) {
//                    // Let's avoid clearly bogus refresh rates and fall back to legacy rendering
//                    prefConfig.framePacing = PreferenceConfiguration.FRAME_PACING_BALANCED;
//                    LimeLog.info("Bogus refresh rate: " + roundedRefreshRate);
//                }
//                else {
//                    chosenFrameRate = roundedRefreshRate - 1;
//                    LimeLog.info("Adjusting FPS target for screen to " + chosenFrameRate);
//                }
//            }
//        }
//*/
//
//
//        int maxPacketSize = 1024; // Moonlight default for remote (see NvConnection startApp())
//
//        if (currentSession != null) {
//            int serverMaxPacketSize = currentSession.getConfig().getAdvanceDetails().getPacketSize();
//            if (serverMaxPacketSize > 0) {
//                maxPacketSize = serverMaxPacketSize;
//            }
//        }
//
//        /*StreamConfiguration config = new StreamConfiguration.Builder()
//                .setResolution(prefConfig.width, prefConfig.height)
//                .setLaunchRefreshRate(prefConfig.fps)
//                .setRefreshRate(chosenFrameRate)
//                .setApp(new NvApp(appName != null ? appName : "app", appId, appSupportsHdr))
//                .setBitrate(prefConfig.bitrate)
//                .setEnableSops(prefConfig.enableSops)
//                .enableLocalAudioPlayback(prefConfig.playHostAudio)
//                .setMaxPacketSize(maxPacketSize) // Get packet size from API
//                .setRemoteConfiguration(StreamConfiguration.STREAM_CFG_REMOTE) // Always use remote connection
//                .setHevcBitratePercentageMultiplier(75)
//                .setHevcSupported(decoderRenderer.isHevcSupported())
//                .setEnableHdr(willStreamHdr)
//                .setAttachedGamepadMask(gamepadMask)
//                .setClientRefreshRateX100((int)(displayRefreshRate * 100))
//                .setAudioConfiguration(prefConfig.audioConfiguration)
//                .setAudioEncryption(true)
//                .setColorSpace(decoderRenderer.getPreferredColorSpace())
//                .setColorRange(decoderRenderer.getPreferredColorRange())
//                .setPersistGamepadsAfterDisconnect(!prefConfig.multiController)
//                .setHttpPort(prefConfig.httpPort)
//                .setHttpsPort(prefConfig.httpsPort)
//                .setAudioPort(prefConfig.audioPort)
//                .setVideoPort(prefConfig.videoPort)
//                .setControlPort(prefConfig.controlPort)
//                .setRtspPort(prefConfig.rtspPort)
//                .build();
//
//        // Initialize the connection
//        conn = new NvConnection(getApplicationContext(),
//                new ComputerDetails.AddressTuple(host, prefConfig.httpPort),
//                prefConfig.httpsPort, uniqueId, config,
//                PlatformBinding.getCryptoProvider(this), serverCert);*/
//
//        StreamConfiguration config = new StreamConfiguration.Builder()
//                .setResolution(prefConfig.width, prefConfig.height)
//                .setLaunchRefreshRate(prefConfig.fps)
//                .setRefreshRate(chosenFrameRate)
//                .setApp(new NvApp(appName != null ? appName : "app", appId, appSupportsHdr))                .setBitrate(prefConfig.bitrate)
//                .setEnableSops(prefConfig.enableSops)
//                .enableLocalAudioPlayback(prefConfig.playHostAudio)
//                .setMaxPacketSize(maxPacketSize)
//                .setRemoteConfiguration(StreamConfiguration.STREAM_CFG_AUTO) // NvConnection will perform LAN and VPN detection
//                .setSupportedVideoFormats(MoonBridge.VIDEO_FORMAT_H264)
//                .setAttachedGamepadMask(gamepadMask)
//                .setClientRefreshRateX100((int)(displayRefreshRate * 100))
//                .setAudioConfiguration(prefConfig.audioConfiguration)
//                .setColorSpace(decoderRenderer.getPreferredColorSpace())
//                .setColorRange(decoderRenderer.getPreferredColorRange())
//                .setPersistGamepadsAfterDisconnect(!prefConfig.multiController)
//                .build();
//
//        // Initialize the connection
//        conn = new NvConnection(getApplicationContext(),
//                new ComputerDetails.AddressTuple(host, port),
//                httpsPort, uniqueId, config,
//                PlatformBinding.getCryptoProvider(this), serverCert);
//        controllerHandler = new ControllerHandler(this, conn, this, prefConfig, this);
//        keyboardTranslator = new KeyboardTranslator();
//
//        try {
//            InputManager inputManager = (InputManager) getSystemService(Context.INPUT_SERVICE);
//            inputManager.registerInputDeviceListener(controllerHandler, null);
//            inputManager.registerInputDeviceListener(keyboardTranslator, null);
//        } catch (Exception e) {
//            Log.d("Input managr",e.getMessage());
//        }
//
//        // Initialize touch contexts
//        for (int i = 0; i < touchContextMap.length; i++) {
//            if (!prefConfig.touchscreenTrackpad) {
//                touchContextMap[i] = new AbsoluteTouchContext(conn, i, streamView);
//            } else {
//                touchContextMap[i] = new RelativeTouchContext(conn, i,
//                        REFERENCE_HORIZ_RES, REFERENCE_VERT_RES,
//                        streamView, prefConfig);
//            }
//        }
//
//        // Use sustained performance mode on N+ to ensure consistent
//        // CPU availability
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//            getWindow().setSustainedPerformanceMode(true);
//        }
//
//
//        if (prefConfig.usbDriver) {
//            // Start the USB driver
//            bindService(new Intent(this, UsbDriverService.class),
//                    usbDriverServiceConnection, Service.BIND_AUTO_CREATE);
//        }
//
//        if (!decoderRenderer.isAvcSupported()) {
//            /*if (spinner != null) {
//                spinner.dismiss();
//                spinner = null;
//            }
//*/
//            // If we can't find an AVC decoder, we can't proceed
//           /* Dialog.displayDialog(this, getResources().getString(in.oneplay.R.string.conn_error_title),
//                    "This device or ROM doesn't support hardware accelerated H.264 playback.", true);*/
//            Toast.makeText(this, "This device or ROM doesn't support hardware accelerated H.264 playback.", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        // Update GameManager state to indicate we're "loading" while connecting
//        UiHelper.notifyStreamConnecting(GameCus.this);
//
//        decoderRenderer.setRenderTarget(streamView.getHolder());
//        conn.start(new AndroidAudioRenderer(GameCus.this, prefConfig.enableAudioFx),
//                decoderRenderer, GameCus.this);
//    }
//
//    @Override
//    public void onClick(View v) {
//        if (v.getId() == R.id.logout) {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                streamView.releasePointerCapture();
//            }
//            notificationService.showQuitDynamicDialog(getString(in.oneplay.R.string.quit_message), getString(in.oneplay.R.string.quit_title_message), true, getString(in.oneplay.R.string.yes), getString(in.oneplay.R.string.cancel));
//        }
//    }
//
//
//    @Override
//    public void radioItemSelected(int position) {
//        streamSelectedbyRadioButton = position;
//        //Toast.makeText(this, "position "+position, Toast.LENGTH_SHORT).show();
//    }
//
//    @Override
//    public void onExpiry() {
//        setResult(RESULT_OK);
//        finish();
//    }
//
//    @Override
//    public void onLogout() {
//        apiTerminateStream();
//    }
//
//    public void apiTerminateStream() {
//
//        //Gson gson = new Gson();
//
//        streamAPIServices = StreamRetrofitClient.getRetrofitForStartStreamInstance().create(StreamAPIServices.class);
//
//        byte[] data = Base64.decode(DeepLinkingActivity.session_token, Base64.DEFAULT);
//        String text = "";
//        try {
//            text = new String(data, "UTF-8");
//        } catch (UnsupportedEncodingException e) {
//            throw new RuntimeException(e);
//        }
//        String[] stringArray = text.split(":");
//
//
//        Log.d("user id...", stringArray[0]);
//        Log.d("session Key...", stringArray[1]);
//        Log.d("MainActivity.tocken_userID_sesiontoken...", DeepLinkingActivity.session_token);
//        Log.d("text...", text);
//
//        /*MultipartBody.Part.createFormData("stream_url", "rtmp://a.rtmp.youtube.com/live2"),
//                MultipartBody.Part.createFormData("stream_key", "88ca-4w8d-xdtd-ett0-49mx"),*/
//
//        Call<ResponseModel> call = streamAPIServices.postTerminateStreamConfig(
//                DeepLinkingActivity.partner_id,
//                MultipartBody.Part.createFormData("user_id", stringArray[0]),
//                MultipartBody.Part.createFormData("session_token", stringArray[1]),
//                MultipartBody.Part.createFormData("session_id", DeepLinkingActivity.session_id)
//                //MultipartBody.Part.createFormData("service_name", streamDataResponce.getService_name())
//        );
//        call.enqueue(new Callback<ResponseModel>() {
//            @Override
//            public void onResponse(Call<ResponseModel> call, Response<ResponseModel> response) {
//
//                //Log.d("api stream","===="+response.body().toString());
//
//                try {
//                    if (response.body().toString() != null) {
//                        try {
//                            // Do something with the responseModel
//                            listener.sendEvent(new OnePlayResponseData(1002,"quit game", false, 0));
//                            finish();
//                            Log.d("api code message","===="+response.body().getCode());
//
//
//
//                            //Log.d("api code message","===="+response.body().getData().getOutputTimecode());
//                            // JSONObject jsonObject1 = new JSONObject(response.body().getData());
//
//                            //Log.d("api code","===="+jsonObject.toString());
//
//                            //{"code":200,"data":{"success":true},"msg":"","status":"success"}
//                            /*if(response.body().getData().isOutputActive()){
//                                go_live_img.setBackground(getDrawable(R.drawable.live_streame_live));
//                                stream_status = STREAM_RUNNING;
//                                go_live_Overlay.setClickable(true);
//                                //Toast.makeText(GameCus.this,getString(in.oneplay.R.string.live_stream_started_popup),Toast.LENGTH_SHORT);
//                                iv_live_strea_started.setVisibility(View.VISIBLE);
//                                startStreamSingleClickTimer();
//
//                                if (streamDataResponce.getService_name().contains("custom")) {
//                                    img_regular_stp_stream.setBackground(getDrawable(R.drawable.live_stream_custom_img));
//                                } else if (streamDataResponce.getService_name().contains("Twitch")) {
//                                    img_regular_stp_stream.setBackground(getDrawable(R.drawable.live_streame_twitch));
//                                } else if (streamDataResponce.getService_name().contains("Youtube")) {
//                                    img_regular_stp_stream.setBackground(getDrawable(R.drawable.live_streame_you_tube));
//                                } else {
//                                    img_regular_stp_stream.setBackground(getDrawable(R.drawable.live_stream_custom_img));
//                                }
//                            }else {
//
//                                Toast.makeText(GameCus.this, "Failed to start broadcast. Please try again!!", Toast.LENGTH_SHORT).show();
//                                findViewById(R.id.rl_stream_live).setVisibility(View.VISIBLE);
//                                go_live_img.setBackground(getDrawable(R.drawable.live_streame));
//                                stream_status = STREAM_START;
//                                go_live_Overlay.setClickable(true);
//                            }*/
//
//                            /*go_live_img.setBackground(getDrawable(R.drawable.live_streame_live));
//                            stream_status = STREAM_RUNNING;
//                            go_live_Overlay.setClickable(true);
//                            //Toast.makeText(GameCus.this,getString(in.oneplay.R.string.live_stream_started_popup),Toast.LENGTH_SHORT);
//                            iv_live_strea_started.setVisibility(View.VISIBLE);
//                            startStreamSingleClickTimer();*/
//
//
//
//
//                        } catch (Exception e) {
//                            e.getMessage();
//                            Log.d("api stream", "==" + e.getMessage());
//
//
//                        }
//
//                    } else {
//                        Log.d("api stream", "==  else");
//                        listener.sendEvent(new OnePlayResponseData(1002,"quit game", false, 0));
//                        finish();
//
//                    }
//                } catch (Exception e) {
//                    listener.sendEvent(new OnePlayResponseData(1002,"quit game", false, 0));
//                    finish();
//                }
//            }
//
//            @Override
//            public void onFailure(Call<ResponseModel> call, Throwable t) {
//                // Handle failure
//                listener.sendEvent(new OnePlayResponseData(1002,"quit game", false, 0));
//                finish();
//                Log.d("Result error.......", t.toString());
//                Log.d("Result .......", call.toString());
//            }
//        });
//    }
//
//    @Override
//    public void onTry() {
//
//    }
//}

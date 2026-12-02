@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.example.oneplay

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BgDark = Color(0xFF0C0D14)
private val SurfaceCard = Color(0xFF161824)
private val SurfaceFocused = Color(0xFF22263C)
private val BorderDefault = Color(0xFF26293D)
private val PrimaryAccent = Color(0xFF6E59FE)
private val PrimaryFocused = Color(0xFF8B78FF)
private val TextWhite = Color(0xFFFFFFFF)
private val TextMuted = Color(0xFFA1A4B8)

@Composable
fun OneplayScreen(
    onMockChanged: ((MockDeviceType) -> Unit)? = null,
    onStartGameClick: (
        gameId: String,
        userId: String,
        token: String,
        partnerId: String,
        oplayId: String,
        selectedStore: String,
        listener: (Boolean, String) -> Unit
    ) -> Unit,
    onTerminateGameClick: () -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val scrollState = rememberScrollState()

    var userId by remember { mutableStateOf(TextFieldValue(SessionPreferences.getUserId(context))) }
    var token by remember { mutableStateOf(TextFieldValue(SessionPreferences.getToken(context))) }
    var partnerId by remember { mutableStateOf(TextFieldValue(SessionPreferences.getPartnerId(context))) }
    var gameId by remember { mutableStateOf(TextFieldValue(SessionPreferences.getGameId(context))) }
    var oplayId by remember { mutableStateOf(TextFieldValue(SessionPreferences.getOPlayId(context))) }

    var gamingSdk by remember { mutableStateOf(SessionPreferences.isGamingSdk(context)) }
    var vdiSdk by remember { mutableStateOf(SessionPreferences.isVdiSdk(context)) }
    var isGameList by remember { mutableStateOf(vdiSdk) }

    var oneplayAuth by remember { mutableStateOf(SessionPreferences.isOneplayAuth(context)) }
    var ownAuth by remember { mutableStateOf(SessionPreferences.isOwnAuth(context)) }

    val storeOptions = listOf("Epic", "Steam")
    var selectedStore by remember { mutableStateOf(SessionPreferences.getStore(context)) }

    var selectedMock by remember { mutableStateOf(SessionPreferences.getMockDevice(context)) }
    var statusText by remember { mutableStateOf(DeviceMockManager.getStatus(context)) }

    val isTvLayout = DeviceMockManager.isTvMode(context) ||
            configuration.orientation == Configuration.ORIENTATION_LANDSCAPE ||
            configuration.screenWidthDp >= 600

    val handleUserIdChange: (TextFieldValue) -> Unit = {
        userId = it
        SessionPreferences.setUserId(context, it.text)
    }
    val handleTokenChange: (TextFieldValue) -> Unit = {
        token = it
        SessionPreferences.setToken(context, it.text)
    }
    val handlePartnerIdChange: (TextFieldValue) -> Unit = {
        partnerId = it
        SessionPreferences.setPartnerId(context, it.text)
    }
    val handleGameIdChange: (TextFieldValue) -> Unit = {
        gameId = it
        SessionPreferences.setGameId(context, it.text)
    }
    val handleOplayIdChange: (TextFieldValue) -> Unit = {
        oplayId = it
        SessionPreferences.setOPlayId(context, it.text)
    }
    val handleMockSelect: (MockDeviceType) -> Unit = { type ->
        selectedMock = type
        DeviceMockManager.setMock(context, type)
        statusText = DeviceMockManager.getStatus(context)
        onMockChanged?.invoke(type)
    }
    val handleGamingSdkChange: (Boolean) -> Unit = {
        gamingSdk = it
        SessionPreferences.setGamingSdk(context, it)
        if (it) {
            vdiSdk = false
            SessionPreferences.setVdiSdk(context, false)
            isGameList = false
        }
    }
    val handleVdiSdkChange: (Boolean) -> Unit = {
        vdiSdk = it
        SessionPreferences.setVdiSdk(context, it)
        if (it) {
            gamingSdk = false
            SessionPreferences.setGamingSdk(context, false)
            isGameList = true
        }
    }
    val handleOneplayAuthChange: (Boolean) -> Unit = {
        oneplayAuth = it
        SessionPreferences.setOneplayAuth(context, it)
        if (it) {
            ownAuth = false
            SessionPreferences.setOwnAuth(context, false)
        }
    }
    val handleOwnAuthChange: (Boolean) -> Unit = {
        ownAuth = it
        SessionPreferences.setOwnAuth(context, it)
        if (it) {
            oneplayAuth = false
            SessionPreferences.setOneplayAuth(context, false)
        }
    }
    val handleStoreSelect: (String) -> Unit = {
        selectedStore = it
        SessionPreferences.setStore(context, it)
    }
    val handleResetDefaults: () -> Unit = {
        SessionPreferences.resetToDefaults(context)
        userId = TextFieldValue(SessionPreferences.DEFAULT_USER_ID)
        token = TextFieldValue(SessionPreferences.DEFAULT_TOKEN)
        partnerId = TextFieldValue(SessionPreferences.DEFAULT_PARTNER_ID)
        gameId = TextFieldValue(SessionPreferences.DEFAULT_GAME_ID)
        oplayId = TextFieldValue(SessionPreferences.DEFAULT_OPLAY_ID)
        gamingSdk = true
        vdiSdk = false
        isGameList = false
        oneplayAuth = true
        ownAuth = false
        selectedStore = SessionPreferences.DEFAULT_STORE
        selectedMock = SessionPreferences.DEFAULT_MOCK_DEVICE
        DeviceMockManager.setMock(context, SessionPreferences.DEFAULT_MOCK_DEVICE)
        statusText = DeviceMockManager.getStatus(context)
        onMockChanged?.invoke(SessionPreferences.DEFAULT_MOCK_DEVICE)
        Toast.makeText(context, "Preferences reset to defaults", Toast.LENGTH_SHORT).show()
    }
    val handleStartClick: () -> Unit = {
        SessionPreferences.saveAll(
            context = context,
            userId = userId.text,
            token = token.text,
            partnerId = partnerId.text,
            gameId = gameId.text,
            oplayId = oplayId.text,
            store = selectedStore,
            mockDevice = selectedMock,
            gamingSdk = gamingSdk,
            vdiSdk = vdiSdk,
            oneplayAuth = oneplayAuth,
            ownAuth = ownAuth
        )
        if (!oneplayAuth && !ownAuth) {
            Toast.makeText(context, "Please select an authentication type.", Toast.LENGTH_SHORT).show()
        } else {
            val selectedGame = if (isGameList) "list" else gameId.text
            if (token.text.isNotEmpty() && partnerId.text.isNotEmpty()) {
                onStartGameClick(selectedGame, userId.text, token.text, partnerId.text, oplayId.text, selectedStore) { _, _ -> }
            }
            Toast.makeText(context, "Starting game (${selectedMock.label})...", Toast.LENGTH_SHORT).show()
        }
    }
    val handleTerminateClick: () -> Unit = {
        onTerminateGameClick()
        Toast.makeText(context, "Terminating game session...", Toast.LENGTH_SHORT).show()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = if (isTvLayout) 28.dp else 16.dp, vertical = 20.dp)
        ) {
            // Header with TV Banner and Status Pill
            TvHeaderSection(
                isTvMode = isTvLayout,
                statusText = statusText
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isTvLayout) {
                // TV Widescreen 2-Column Responsive Layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Left Column: Device Modes & Options
                    Column(modifier = Modifier.weight(1f)) {
                        MockDeviceSection(
                            selectedMock = selectedMock,
                            onSelect = handleMockSelect
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        SdkAndAuthSection(
                            gamingSdk = gamingSdk,
                            onGamingSdkChange = handleGamingSdkChange,
                            vdiSdk = vdiSdk,
                            onVdiSdkChange = handleVdiSdkChange,
                            oneplayAuth = oneplayAuth,
                            onOneplayAuthChange = handleOneplayAuthChange,
                            ownAuth = ownAuth,
                            onOwnAuthChange = handleOwnAuthChange,
                            storeOptions = storeOptions,
                            selectedStore = selectedStore,
                            onStoreSelect = handleStoreSelect
                        )
                    }

                    // Right Column: Target Inputs & Launch Actions
                    Column(modifier = Modifier.weight(1.15f)) {
                        CredentialsSection(
                            userId = userId,
                            onUserIdChange = handleUserIdChange,
                            oneplayAuth = oneplayAuth,
                            token = token,
                            onTokenChange = handleTokenChange,
                            partnerId = partnerId,
                            onPartnerIdChange = handlePartnerIdChange,
                            gameId = gameId,
                            onGameIdChange = handleGameIdChange,
                            gamingSdk = gamingSdk,
                            oplayId = oplayId,
                            onOplayIdChange = handleOplayIdChange,
                            ownAuth = ownAuth
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        ActionButtonsSection(
                            onStartClick = handleStartClick,
                            onTerminateClick = handleTerminateClick,
                            onResetClick = handleResetDefaults
                        )
                    }
                }
            } else {
                // Mobile Portrait Single-Column Layout
                MockDeviceSection(
                    selectedMock = selectedMock,
                    onSelect = handleMockSelect
                )

                Spacer(modifier = Modifier.height(16.dp))

                SdkAndAuthSection(
                    gamingSdk = gamingSdk,
                    onGamingSdkChange = handleGamingSdkChange,
                    vdiSdk = vdiSdk,
                    onVdiSdkChange = handleVdiSdkChange,
                    oneplayAuth = oneplayAuth,
                    onOneplayAuthChange = handleOneplayAuthChange,
                    ownAuth = ownAuth,
                    onOwnAuthChange = handleOwnAuthChange,
                    storeOptions = storeOptions,
                    selectedStore = selectedStore,
                    onStoreSelect = handleStoreSelect
                )

                Spacer(modifier = Modifier.height(16.dp))

                CredentialsSection(
                    userId = userId,
                    onUserIdChange = handleUserIdChange,
                    oneplayAuth = oneplayAuth,
                    token = token,
                    onTokenChange = handleTokenChange,
                    partnerId = partnerId,
                    onPartnerIdChange = handlePartnerIdChange,
                    gameId = gameId,
                    onGameIdChange = handleGameIdChange,
                    gamingSdk = gamingSdk,
                    oplayId = oplayId,
                    onOplayIdChange = handleOplayIdChange,
                    ownAuth = ownAuth
                )

                Spacer(modifier = Modifier.height(18.dp))

                ActionButtonsSection(
                    onStartClick = handleStartClick,
                    onTerminateClick = handleTerminateClick,
                    onResetClick = handleResetDefaults
                )
            }
        }
    }
}

@Composable
private fun TvHeaderSection(
    isTvMode: Boolean,
    statusText: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceCard, RoundedCornerShape(14.dp))
            .border(1.dp, BorderDefault, RoundedCornerShape(14.dp))
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_banner),
                contentDescription = "Oneplay TV Banner",
                modifier = Modifier
                    .height(42.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "ONEPLAY",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite,
                    letterSpacing = 1.sp
                )
                Text(
                    text = if (isTvMode) "Android TV & Leanback Edition" else "Cloud Gaming Station",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Row(
                modifier = Modifier
                    .background(
                        if (isTvMode) Color(0x2238EF7D) else Color(0x226E59FE),
                        RoundedCornerShape(20.dp)
                    )
                    .border(
                        1.dp,
                        if (isTvMode) Color(0xFF38EF7D) else PrimaryAccent,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(
                            if (isTvMode) Color(0xFF38EF7D) else PrimaryAccent,
                            CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isTvMode) "TV / LEANBACK MODE" else "MOBILE MODE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isTvMode) Color(0xFF38EF7D) else PrimaryFocused
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = statusText,
                fontSize = 10.sp,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun MockDeviceSection(
    selectedMock: MockDeviceType,
    onSelect: (MockDeviceType) -> Unit
) {
    SectionCard(title = "DEVICE MODE (MOCK)") {
        val options = MockDeviceType.values()
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                options.take(2).forEach { type ->
                    TvSelectableCard(
                        selected = (selectedMock == type),
                        onClick = { onSelect(type) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = (selectedMock == type),
                                onClick = null,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = PrimaryAccent,
                                    unselectedColor = TextMuted
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = type.label,
                                fontSize = 13.sp,
                                fontWeight = if (selectedMock == type) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedMock == type) TextWhite else TextMuted
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                options.drop(2).forEach { type ->
                    TvSelectableCard(
                        selected = (selectedMock == type),
                        onClick = { onSelect(type) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = (selectedMock == type),
                                onClick = null,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = PrimaryAccent,
                                    unselectedColor = TextMuted
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = type.label,
                                fontSize = 13.sp,
                                fontWeight = if (selectedMock == type) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedMock == type) TextWhite else TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SdkAndAuthSection(
    gamingSdk: Boolean,
    onGamingSdkChange: (Boolean) -> Unit,
    vdiSdk: Boolean,
    onVdiSdkChange: (Boolean) -> Unit,
    oneplayAuth: Boolean,
    onOneplayAuthChange: (Boolean) -> Unit,
    ownAuth: Boolean,
    onOwnAuthChange: (Boolean) -> Unit,
    storeOptions: List<String>,
    selectedStore: String,
    onStoreSelect: (String) -> Unit
) {
    SectionCard(title = "SDK & AUTHENTICATION") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // SDK Type
            Text("SDK Target", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TvSelectableCard(
                    selected = gamingSdk,
                    onClick = { onGamingSdkChange(!gamingSdk) },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = gamingSdk,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(
                                checkedColor = PrimaryAccent,
                                uncheckedColor = TextMuted
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gaming", fontSize = 13.sp, color = TextWhite)
                    }
                }

                TvSelectableCard(
                    selected = vdiSdk,
                    onClick = { onVdiSdkChange(!vdiSdk) },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = vdiSdk,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(
                                checkedColor = PrimaryAccent,
                                uncheckedColor = TextMuted
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Game List", fontSize = 13.sp, color = TextWhite)
                    }
                }
            }

            // Auth Type
            Text("Auth Provider", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TvSelectableCard(
                    selected = oneplayAuth,
                    onClick = { onOneplayAuthChange(!oneplayAuth) },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = oneplayAuth,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(
                                checkedColor = PrimaryAccent,
                                uncheckedColor = TextMuted
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Oneplay Auth", fontSize = 13.sp, color = TextWhite)
                    }
                }

                TvSelectableCard(
                    selected = ownAuth,
                    onClick = { onOwnAuthChange(!ownAuth) },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = ownAuth,
                            onCheckedChange = null,
                            colors = CheckboxDefaults.colors(
                                checkedColor = PrimaryAccent,
                                uncheckedColor = TextMuted
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Partner Auth", fontSize = 13.sp, color = TextWhite)
                    }
                }
            }

            // Store Select
            Text("Game Store", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                storeOptions.forEach { store ->
                    val isSelected = (selectedStore == store)
                    TvSelectableCard(
                        selected = isSelected,
                        onClick = { onStoreSelect(store) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = store,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) TextWhite else TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CredentialsSection(
    userId: TextFieldValue,
    onUserIdChange: (TextFieldValue) -> Unit,
    oneplayAuth: Boolean,
    token: TextFieldValue,
    onTokenChange: (TextFieldValue) -> Unit,
    partnerId: TextFieldValue,
    onPartnerIdChange: (TextFieldValue) -> Unit,
    gameId: TextFieldValue,
    onGameIdChange: (TextFieldValue) -> Unit,
    gamingSdk: Boolean,
    oplayId: TextFieldValue,
    onOplayIdChange: (TextFieldValue) -> Unit,
    ownAuth: Boolean
) {
    SectionCard(title = "SESSION CREDENTIALS") {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            CustomTextField(
                value = userId,
                onValueChange = onUserIdChange,
                hint = "Enter Oneplay User ID",
                label = "User ID",
                enabled = oneplayAuth
            )
            CustomTextField(
                value = token,
                onValueChange = onTokenChange,
                hint = "Enter Partner / Session Token",
                label = "Partner Token"
            )
            CustomTextField(
                value = partnerId,
                onValueChange = onPartnerIdChange,
                hint = "Enter Partner UUID",
                label = "Partner ID"
            )
            CustomTextField(
                value = gameId,
                onValueChange = onGameIdChange,
                hint = "Enter Target Game Hash",
                label = "Game ID",
                enabled = gamingSdk
            )
            CustomTextField(
                value = oplayId,
                onValueChange = onOplayIdChange,
                hint = "Enter Partner OPlay ID",
                label = "OPlay ID",
                enabled = ownAuth
            )
        }
    }
}

@Composable
private fun ActionButtonsSection(
    onStartClick: () -> Unit,
    onTerminateClick: () -> Unit,
    onResetClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TvButton(
            text = "START GAME",
            onClick = onStartClick,
            modifier = Modifier.weight(1.3f),
            isPrimary = true
        )

        TvButton(
            text = "TERMINATE",
            onClick = onTerminateClick,
            modifier = Modifier.weight(1f),
            isDestructive = true
        )

        TvButton(
            text = "RESET",
            onClick = onResetClick,
            modifier = Modifier.weight(0.7f)
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceCard, RoundedCornerShape(14.dp))
            .border(1.dp, BorderDefault, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryFocused,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        content()
    }
}

@Composable
fun TvSelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .scale(if (isFocused) 1.03f else 1.0f)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .background(
                color = when {
                    isFocused -> SurfaceFocused
                    selected -> Color(0xFF1E2136)
                    else -> Color(0xFF13141F)
                },
                shape = RoundedCornerShape(10.dp)
            )
            .border(
                width = if (isFocused) 2.5.dp else if (selected) 1.2.dp else 1.dp,
                color = when {
                    isFocused -> PrimaryAccent
                    selected -> PrimaryFocused
                    else -> BorderDefault
                },
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        content()
    }
}

@Composable
fun CustomTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    hint: String,
    label: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(modifier = modifier.padding(vertical = 4.dp)) {
        if (!label.isNullOrEmpty()) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isFocused) PrimaryFocused else TextMuted,
                modifier = Modifier.padding(bottom = 2.dp, start = 2.dp)
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .scale(if (isFocused) 1.01f else 1.0f)
                .onFocusChanged { isFocused = it.isFocused }
                .focusable()
                .background(
                    color = if (isFocused) SurfaceFocused else if (enabled) Color(0xFF11121C) else Color(0xFF0E0E17),
                    shape = RoundedCornerShape(8.dp)
                )
                .border(
                    width = if (isFocused) 2.5.dp else 1.dp,
                    color = if (isFocused) PrimaryAccent else BorderDefault,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .alpha(if (enabled) 1f else 0.45f),
            enabled = enabled,
            textStyle = TextStyle(
                color = TextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            ),
            singleLine = true,
            cursorBrush = SolidColor(PrimaryAccent),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { keyboardController?.hide() }
            ),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.text.isEmpty()) {
                        Text(hint, color = Color(0xFF5A5E78), fontSize = 13.sp)
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Composable
fun TvButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
    isDestructive: Boolean = false
) {
    var isFocused by remember { mutableStateOf(false) }

    val baseBg = when {
        isDestructive -> Color(0xFFB71C1C)
        isPrimary -> PrimaryAccent
        else -> Color(0xFF26293D)
    }

    val focusedBg = when {
        isDestructive -> Color(0xFFE53935)
        isPrimary -> PrimaryFocused
        else -> Color(0xFF383C56)
    }

    Box(
        modifier = modifier
            .scale(if (isFocused) 1.04f else 1.0f)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .background(
                color = if (isFocused) focusedBg else baseBg,
                shape = RoundedCornerShape(10.dp)
            )
            .border(
                width = if (isFocused) 3.dp else 0.dp,
                color = TextWhite,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextWhite,
            letterSpacing = 0.5.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewOneplayScreen() {
    OneplayScreen(
        onMockChanged = {},
        onStartGameClick = { _, _, _, _, _, _, _ -> },
        onTerminateGameClick = {}
    )
}

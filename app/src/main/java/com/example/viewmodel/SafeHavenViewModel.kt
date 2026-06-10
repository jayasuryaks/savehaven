package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SafeHavenViewModel(application: Application) : AndroidViewModel(application) {
    private val database = SafeHavenDatabase.getDatabase(application)
    private val repository = SafeHavenRepository(database)

    // Reactive StateFlows from DB
    val devices: StateFlow<List<Device>> = repository.allDevices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val alerts: StateFlow<List<SecurityAlert>> = repository.allAlerts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // User Profile state
    private val _userName = MutableStateFlow("Emma Johnson")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userEmail = MutableStateFlow("emma.j@safehaven.tech")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _userAddress = MutableStateFlow("1248 Sentinel Heights\nAustin, TX 78701")
    val userAddress: StateFlow<String> = _userAddress.asStateFlow()

    private val _userRole = MutableStateFlow("Home Owner")
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _userPhone = MutableStateFlow("+1 (555) 123-4567")
    val userPhone: StateFlow<String> = _userPhone.asStateFlow()

    // Notification Toggles
    private val _biometricsEnabled = MutableStateFlow(true)
    val biometricsEnabled: StateFlow<Boolean> = _biometricsEnabled.asStateFlow()

    private val _pushNotifications = MutableStateFlow(true)
    val pushNotifications: StateFlow<Boolean> = _pushNotifications.asStateFlow()

    private val _criticalAlerts = MutableStateFlow(true)
    val criticalAlerts: StateFlow<Boolean> = _criticalAlerts.asStateFlow()

    private val _motionDetection = MutableStateFlow(true)
    val motionDetection: StateFlow<Boolean> = _motionDetection.asStateFlow()

    private val _motionPushNotifications = MutableStateFlow(true)
    val motionPushNotifications: StateFlow<Boolean> = _motionPushNotifications.asStateFlow()

    private val _systemArmed = MutableStateFlow(true)
    val systemArmed: StateFlow<Boolean> = _systemArmed.asStateFlow()

    private val _armedMode = MutableStateFlow("Away") // "Home", "Away", "Night"
    val armedMode: StateFlow<String> = _armedMode.asStateFlow()

    // Temporary login state & authentication
    private val _isUserLoggedIn = MutableStateFlow(false)
    val isUserLoggedIn: StateFlow<Boolean> = _isUserLoggedIn.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // Temporary active camera selection
    private val _activeCameraIndex = MutableStateFlow(0)
    val activeCameraIndex: StateFlow<Int> = _activeCameraIndex.asStateFlow()

    private val _talkActive = MutableStateFlow(false)
    val talkActive: StateFlow<Boolean> = _talkActive.asStateFlow()

    private val _listenActive = MutableStateFlow(false)
    val listenActive: StateFlow<Boolean> = _listenActive.asStateFlow()

    fun selectCamera(index: Int) {
        _activeCameraIndex.value = index
        _talkActive.value = false
        _listenActive.value = false
    }

    fun toggleTalk() {
        _talkActive.value = !_talkActive.value
    }

    fun toggleListen() {
        _listenActive.value = !_listenActive.value
    }

    fun login(emailOrUsername: String, pass: String): Boolean {
        if (emailOrUsername.isNotEmpty() && pass.length >= 6) {
            _isUserLoggedIn.value = true
            _loginError.value = null
            // Set dynamic user details if needed based on customized login
            if (emailOrUsername.contains("@")) {
                _userEmail.value = emailOrUsername
                val cleanName = emailOrUsername.substringBefore("@")
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
                _userName.value = cleanName
            } else {
                _userName.value = emailOrUsername
            }
            return true
        } else {
            _loginError.value = "Invalid username or password (minimum 6 characters required)"
            return false
        }
    }

    fun register(name: String, email: String, phone: String, pass: String): Boolean {
        if (name.isNotEmpty() && email.isNotEmpty() && pass.length >= 6) {
            _userName.value = name
            _userEmail.value = email
            _userPhone.value = phone
            _isUserLoggedIn.value = true
            return true
        }
        return false
    }

    fun signOut() {
        _isUserLoggedIn.value = false
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    // Setters
    fun setBiometrics(enabled: Boolean) {
        _biometricsEnabled.value = enabled
    }

    fun setPushNotifications(enabled: Boolean) {
        _pushNotifications.value = enabled
    }

    fun setCriticalAlerts(enabled: Boolean) {
        _criticalAlerts.value = enabled
    }

    fun setMotionDetection(enabled: Boolean) {
        _motionDetection.value = enabled
    }

    fun setMotionPushNotifications(enabled: Boolean) {
        _motionPushNotifications.value = enabled
    }

    fun setSystemArmed(armed: Boolean) {
        _systemArmed.value = armed
        if (armed && _armedMode.value == "Disarmed") {
            _armedMode.value = "Away"
        } else if (!armed) {
            _armedMode.value = "Disarmed"
        }
    }

    fun setArmedMode(mode: String) {
        _armedMode.value = mode
        if (mode == "Disarmed") {
            _systemArmed.value = false
        } else {
            _systemArmed.value = true
        }
    }

    fun updateUserProfile(name: String, email: String, address: String, phone: String) {
        _userName.value = name
        _userEmail.value = email
        _userAddress.value = address
        _userPhone.value = phone
    }

    // Database updates for Devices
    fun toggleDevicePower(id: Int, currentIsOn: Boolean, currentName: String) {
        viewModelScope.launch {
            val targetIsOn = !currentIsOn
            val newText = if (targetIsOn) "On • 80% Brightness" else "Off"
            repository.togglePower(id, targetIsOn, newText)
        }
    }

    fun toggleLock(id: Int, name: String, currentIsLocked: Boolean) {
        viewModelScope.launch {
            val targetIsLocked = !currentIsLocked
            val newText = if (targetIsLocked) "Locked" else "Unlocked"
            // For deadbolts, we store locked/unlocked as stateText and represent with a boolean (isOn = locked)
            repository.togglePower(id, targetIsLocked, newText)

            // Dynamic Alert notification on lock state change
            val simpleTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            repository.insertAlert(SecurityAlert(
                title = if (targetIsLocked) "Home Secured" else "Lock Released",
                message = "$name was ${if (targetIsLocked) "manually locked" else "unlocked"} via command console.",
                timestamp = simpleTime,
                dateGroup = "Today",
                level = if (targetIsLocked) "Info" else "Warning",
                tag = "Security"
            ))
        }
    }

    fun updateThermostatTemp(id: Int, targetTemp: Float) {
        viewModelScope.launch {
            val formatted = "Cooling to ${targetTemp.toInt()}°F"
            repository.updateValue(id, targetTemp, formatted)
        }
    }

    // Save a custom scanned or category-manually-submitted device
    fun saveDevice(name: String, category: String) {
        viewModelScope.launch {
            val icon = when (category.lowercase()) {
                "cameras" -> "videocam"
                "sensors" -> "sensors"
                "smart locks", "locks" -> "lock"
                "lighting", "lights" -> "lightbulb"
                else -> "router"
            }
            val status = when (category.lowercase()) {
                "cameras" -> "Live • HD"
                "sensors" -> "Monitoring"
                "smart locks", "locks" -> "Locked"
                "lighting", "lights" -> "Off"
                else -> "Connected"
            }
            val device = Device(
                name = name,
                category = when (category.lowercase()) {
                    "cameras" -> "Security"
                    "sensors" -> "Security"
                    "smart locks", "locks" -> "Security"
                    "hubs & bridges" -> "Security"
                    "lighting", "lights" -> "Lighting"
                    else -> "Climate"
                },
                statusText = status,
                iconName = icon,
                isOn = category.lowercase().contains("cam") || category.lowercase().contains("lock")
            )
            repository.insertDevice(device)

            // Dynamic Alert notification
            val simpleTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            repository.insertAlert(SecurityAlert(
                title = "New Device Registered",
                message = "The $name $category has been fully authorized and joined to your SafeHaven network.",
                timestamp = simpleTime,
                dateGroup = "Today",
                level = "Info",
                tag = "System"
            ))
        }
    }

    fun deleteDevice(device: Device) {
        viewModelScope.launch {
            repository.deleteDevice(device)
            val simpleTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            repository.insertAlert(SecurityAlert(
                title = "Device Removed",
                message = "${device.name} has been successfully removed from your SafeHaven network.",
                timestamp = simpleTime,
                dateGroup = "Today",
                level = "Warning",
                tag = "System"
            ))
        }
    }

    fun renameDevice(device: Device, newName: String) {
        viewModelScope.launch {
            val updated = device.copy(name = newName)
            repository.updateDevice(updated)
            val simpleTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            repository.insertAlert(SecurityAlert(
                title = "Device Renamed",
                message = "The ${device.category} device was renamed from '${device.name}' to '$newName'.",
                timestamp = simpleTime,
                dateGroup = "Today",
                level = "Info",
                tag = "System"
            ))
        }
    }

    fun markAlertRead(id: Int) {
        viewModelScope.launch {
            repository.markAlertRead(id)
        }
    }

    fun triggerPanicAlert() {
        viewModelScope.launch {
            val simpleTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            repository.insertAlert(SecurityAlert(
                title = "Emergency Panic Tripped",
                message = "Manual panic signal dispatched to Austin Private Security from Emma's console.",
                timestamp = simpleTime,
                dateGroup = "Today",
                level = "Critical",
                tag = "Console"
            ))
        }
    }

    fun addSecurityAlert(title: String, message: String, level: String, tag: String) {
        viewModelScope.launch {
            val simpleTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            repository.insertAlert(SecurityAlert(
                title = title,
                message = message,
                timestamp = simpleTime,
                dateGroup = "Today",
                level = level,
                tag = tag
            ))
        }
    }
}

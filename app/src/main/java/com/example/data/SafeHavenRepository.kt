package com.example.data

import kotlinx.coroutines.flow.Flow

class SafeHavenRepository(private val db: SafeHavenDatabase) {
    val allDevices: Flow<List<Device>> = db.deviceDao.getAllDevices()
    val allAlerts: Flow<List<SecurityAlert>> = db.alertDao.getAllAlerts()

    suspend fun insertDevice(device: Device) {
        db.deviceDao.insertDevice(device)
    }

    suspend fun deleteDevice(device: Device) {
        db.deviceDao.deleteDevice(device)
    }

    suspend fun updateDevice(device: Device) {
        db.deviceDao.updateDevice(device)
    }

    suspend fun togglePower(id: Int, isOn: Boolean, statusText: String) {
        db.deviceDao.togglePower(id, isOn, statusText)
    }

    suspend fun updateValue(id: Int, value: Float, statusText: String) {
        db.deviceDao.updateValue(id, value, statusText)
    }

    suspend fun insertAlert(alert: SecurityAlert) {
        db.alertDao.insertAlert(alert)
    }

    suspend fun markAlertRead(id: Int) {
        db.alertDao.markAsRead(id)
    }
}

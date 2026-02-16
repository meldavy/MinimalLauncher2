package com.mel.android.minimallauncher2.data.service

import android.annotation.SuppressLint
import android.content.Context
import com.mel.android.minimallauncher2.domain.service.NotificationService

class NotificationServiceImpl(private val context: Context) : NotificationService {

    @SuppressLint("WrongConstant")
    override fun expandNotifications() {
        try {
            val statusBarService = context.getSystemService("statusbar")
            val statusBarManager = Class.forName("android.app.StatusBarManager")
            val expandMethod = statusBarManager.getMethod("expandNotificationsPanel")
            expandMethod.invoke(statusBarService)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

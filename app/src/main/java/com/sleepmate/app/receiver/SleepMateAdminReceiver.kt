package com.sleepmate.app.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * Device Administrator receiver required for [DevicePolicyManager.lockNow].
 * The user must grant Device Admin permission through a system dialog
 * before screen locking can work.
 */
class SleepMateAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        Toast.makeText(context, "SleepMate: Screen lock enabled ✓", Toast.LENGTH_SHORT).show()
    }

    override fun onDisabled(context: Context, intent: Intent) {
        Toast.makeText(context, "SleepMate: Screen lock disabled", Toast.LENGTH_SHORT).show()
    }
}

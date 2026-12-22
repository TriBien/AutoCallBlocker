package com.example.autocallblocker.platform

import android.app.role.RoleManager
import android.content.Context
import android.os.Build
import android.util.Log

class CallScreeningRoleManager(private val context: Context) {

    private val roleManager: RoleManager? =
        context.getSystemService(RoleManager::class.java)

    fun isRoleAvailable(): Boolean {
        return try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
            roleManager?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) == true
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to check role availability", t)
            false
        }
    }

    fun isRoleHeld(): Boolean {
        return try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
            roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to check role held", t)
            false
        }
    }

    fun createRequestIntent(): android.content.Intent? {
        return try {
            if (!isRoleAvailable()) return null
            roleManager?.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to create role request intent", t)
            null
        }
    }

    companion object {
        private const val TAG = "CallScreeningRoleMgr"
    }
}

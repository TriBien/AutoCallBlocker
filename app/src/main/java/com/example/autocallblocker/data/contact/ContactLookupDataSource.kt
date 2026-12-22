package com.example.autocallblocker.data.contact

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import androidx.core.content.ContextCompat

class ContactLookupDataSource(private val context: Context) {

    /**
     * Returns true when the phone number belongs to a saved contact.
     * Caller must handle permission/failure separately.
     */
    private fun isNumberInContacts(phoneNumber: String): Boolean {
        val uri: Uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(phoneNumber)
        )
        val projection = arrayOf(ContactsContract.PhoneLookup._ID)
        context.contentResolver.query(uri, projection, null, null, null).use { cursor ->
            return cursor != null && cursor.moveToFirst()
        }
    }

    fun isNumberInContactsSafe(phoneNumber: String): ContactLookupResult {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_CONTACTS
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            // Cannot verify contacts. Fail open to avoid blocking a saved contact.
            return ContactLookupResult.PermissionMissing
        }

        return try {
            val found = isNumberInContacts(phoneNumber)
            if (found) ContactLookupResult.Found else ContactLookupResult.NotFound
        } catch (t: Throwable) {
            Log.w(TAG, "Contact lookup failed; failing open", t)
            ContactLookupResult.LookupFailed
        }
    }

    companion object {
        private const val TAG = "ContactLookup"
    }
}

sealed class ContactLookupResult {
    data object Found : ContactLookupResult()
    data object NotFound : ContactLookupResult()
    data object PermissionMissing : ContactLookupResult()
    data object LookupFailed : ContactLookupResult()

    val isSavedContact: Boolean get() = this is Found
    val shouldFailOpen: Boolean get() = this is LookupFailed || this is PermissionMissing
}

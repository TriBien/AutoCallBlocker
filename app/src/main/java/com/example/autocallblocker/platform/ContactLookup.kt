package com.example.autocallblocker.platform

import android.content.Context
import com.example.autocallblocker.data.contact.ContactLookupDataSource
import com.example.autocallblocker.data.contact.ContactLookupResult

/**
 * Platform-facing wrapper used by the screening service.
 */
class ContactLookup(context: Context) {
    private val dataSource = ContactLookupDataSource(context.applicationContext)

    fun lookup(phoneNumber: String): ContactLookupResult = dataSource.isNumberInContactsSafe(phoneNumber)
}

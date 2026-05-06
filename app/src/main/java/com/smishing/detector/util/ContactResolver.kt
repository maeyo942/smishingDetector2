package com.smishing.detector.util

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log

/**
 * Resolves sender phone numbers to saved contact display names.
 * Gracefully returns null if the contact is not found or permission is denied.
 */
object ContactResolver {

    private const val TAG = "ContactResolver"

    /**
     * Look up a phone number in the device's contacts database.
     * @return the contact display name, or null if not found / permission denied
     */
    fun resolveName(context: Context, phoneNumber: String): String? {
        if (phoneNumber.isBlank()) return null

        return try {
            val uri = Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                Uri.encode(phoneNumber.trim())
            )
            val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)
            var cursor: Cursor? = null
            try {
                cursor = context.contentResolver.query(uri, projection, null, null, null)
                if (cursor != null && cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(ContactsContract.PhoneLookup.DISPLAY_NAME)
                    if (nameIndex >= 0) {
                        cursor.getString(nameIndex)
                    } else null
                } else null
            } finally {
                cursor?.close()
            }
        } catch (e: SecurityException) {
            // READ_CONTACTS permission not granted — degrade gracefully
            Log.w(TAG, "Contacts permission not granted, falling back to raw number")
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error resolving contact name: ${e.message}")
            null
        }
    }
}

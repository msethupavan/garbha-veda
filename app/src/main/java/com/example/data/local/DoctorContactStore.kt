package com.example.data.local

import android.content.Context

data class DoctorContact(val name: String = "", val phone: String = "") {
    /** The number as the phone app needs it: digits, with a leading + if there was one. */
    val dialable: String
        get() {
            val digits = phone.filter { it.isDigit() }
            return if (phone.trim().startsWith("+")) "+$digits" else digits
        }

    val canCall: Boolean get() = dialable.count { it.isDigit() } >= 3
}

/** The doctor's number stays on this phone. It is not sent to the partner or the cloud. */
class DoctorContactStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(userId: String): DoctorContact = DoctorContact(
        name = prefs.getString("${userId}_name", null).orEmpty(),
        phone = prefs.getString("${userId}_phone", null).orEmpty()
    )

    fun save(userId: String, contact: DoctorContact) {
        prefs.edit()
            .putString("${userId}_name", contact.name)
            .putString("${userId}_phone", contact.phone)
            .apply()
    }

    fun clear(userId: String) {
        prefs.edit().remove("${userId}_name").remove("${userId}_phone").apply()
    }

    private companion object {
        const val PREFS_NAME = "garbha_veda_doctor_contact"
    }
}

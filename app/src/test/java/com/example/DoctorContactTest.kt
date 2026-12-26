package com.example

import com.example.data.local.DoctorContact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DoctorContactTest {
    @Test
    fun numberIsCleanedForThePhoneApp() {
        assertEquals("+919800000000", DoctorContact(phone = " +91 98000-00000 ").dialable)
        assertEquals("04000000000", DoctorContact(phone = "(040) 0000 0000").dialable)
    }

    @Test
    fun callIsOfferedOnlyWithARealNumber() {
        assertFalse(DoctorContact().canCall)
        assertFalse(DoctorContact(name = "Clinic", phone = "abc").canCall)
        assertTrue(DoctorContact(phone = "108").canCall)
    }
}

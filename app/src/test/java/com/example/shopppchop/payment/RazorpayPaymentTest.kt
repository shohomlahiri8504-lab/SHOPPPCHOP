package com.example.shopppchop.payment

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class RazorpayPaymentTest {
    @Test
    fun verifyKeyId() {
        assertEquals("rzp_test_U5zFftcq8FaWKX", RazorpayPaymentHandler.KEY_ID)
    }
}
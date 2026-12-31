package com.example

import com.example.ui.lobby.buildUpiPayUri
import com.example.ui.lobby.encodeUpiParam
import com.example.ui.lobby.parseUpiResponse
import com.example.ui.lobby.sanitizeUpiPayeeName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PaymentQrUriTest {

    @Test
    fun `encodeUpiParam uses percent-20 instead of plus`() {
        assertEquals("Pay%20TXN123", encodeUpiParam("Pay TXN123"))
        assertEquals("Fresh%20Mart", encodeUpiParam("  Fresh Mart  "))
    }

    @Test
    fun `sanitizeUpiPayeeName omits default and gaming keywords`() {
        assertEquals("", sanitizeUpiPayeeName("Spin 567"))
        assertEquals("", sanitizeUpiPayeeName("Spin567 Deposit"))
        assertEquals("", sanitizeUpiPayeeName("Lucky Lottery Game"))
        assertEquals("Rahim Store", sanitizeUpiPayeeName("Rahim Store!"))
    }

    @Test
    fun `buildUpiPayUri keeps literal at symbol adds tr and omits risky words`() {
        val uri = buildUpiPayUri(
            upiId = "BHARATPE2W0T0V6U4C24587@unitype",
            payeeName = "Spin 567",
            amount = 20L,
            txnRef = "TXN998877",
        )
        val raw = uri.toString()
        assertTrue(raw.startsWith("upi://pay?"))
        assertTrue(raw.contains("pa=BHARATPE2W0T0V6U4C24587@unitype"))
        assertFalse(raw.contains("%40"))
        assertFalse(raw.contains("+"))
        assertFalse(raw.contains("pn="))
        assertFalse(raw.lowercase().contains("spin"))
        assertFalse(raw.lowercase().contains("deposit"))
        assertTrue(raw.contains("tr=TXN998877"))
        assertTrue(raw.contains("tn=Pay%20TXN998877"))
        assertTrue(raw.contains("am=20.00"))
        assertTrue(raw.contains("cu=INR"))
    }

    @Test
    fun `buildUpiPayUri preserves clean merchant payee name`() {
        val uri = buildUpiPayUri(
            upiId = "merchant@ybl",
            payeeName = "Bharat Store",
            amount = 150L,
            txnRef = "ORD12345",
        )
        val raw = uri.toString()
        assertTrue(raw.contains("pn=Bharat%20Store"))
        assertTrue(raw.contains("am=150.00"))
        assertTrue(raw.contains("tr=ORD12345"))
    }

    @Test
    fun `parseUpiResponse parses success failure pending and blank`() {
        val success = parseUpiResponse("txnId=UPI123&responseCode=00&Status=SUCCESS&txnRef=TXN1&ApprovalRefNo=412345678901")
        assertEquals("SUCCESS", success.status)
        assertEquals("412345678901", success.reference)
        assertEquals("00", success.responseCode)

        val fail = parseUpiResponse("Status=FAILURE&responseCode=U30&txnRef=TXN2")
        assertEquals("FAILURE", fail.status)
        assertEquals("TXN2", fail.reference)
        assertEquals("U30", fail.responseCode)

        val empty = parseUpiResponse(null)
        assertEquals("CANCELLED", empty.status)
    }
}

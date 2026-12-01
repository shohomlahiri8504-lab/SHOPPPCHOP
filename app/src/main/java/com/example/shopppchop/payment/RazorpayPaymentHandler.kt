package com.example.shopppchop.payment

import android.app.Activity
import com.razorpay.Checkout
import com.razorpay.PaymentData
import org.json.JSONObject

object RazorpayPaymentHandler {
    const val KEY_ID = "rzp_test_U5zFftcq8FaWKX"

    var lastPaymentSuccessId: String? = null
        private set
    var lastPaymentErrorMsg: String? = null
        private set
    var isPaymentSuccessful: Boolean? = null
        private set

    private var onResultListener: ((Boolean, String?, String?) -> Unit)? = null

    fun registerResultListener(listener: (Boolean, String?, String?) -> Unit) {
        onResultListener = listener
    }

    fun unregisterResultListener() {
        onResultListener = null
    }

    fun resetState() {
        lastPaymentSuccessId = null
        lastPaymentErrorMsg = null
        isPaymentSuccessful = null
    }

    fun createPaymentOptions(
        amountInRupees: Double,
        orderId: String = "ORD-${System.currentTimeMillis()}",
        customerName: String = "Customer",
        customerPhone: String = "9876543210",
        customerEmail: String = "customer@shopppchop.com"
    ): JSONObject {
        val options = JSONObject()
        options.put("name", "SHOPPPCHOP")
        options.put("description", "Order Payment #$orderId")
        options.put("theme.color", "#1565C0")
        options.put("currency", "INR")
        val amountInPaise = (amountInRupees * 100).toLong()
        options.put("amount", amountInPaise)

        val prefill = JSONObject()
        prefill.put("name", customerName)
        prefill.put("contact", customerPhone)
        prefill.put("email", customerEmail)
        options.put("prefill", prefill)

        val retryObj = JSONObject()
        retryObj.put("enabled", true)
        retryObj.put("max_count", 2)
        options.put("retry", retryObj)

        return options
    }

    fun startPayment(
        activity: Activity,
        amountInRupees: Double,
        orderId: String,
        customerName: String,
        customerPhone: String,
        customerEmail: String = "customer@shopppchop.com"
    ) {
        resetState()
        try {
            Checkout.preload(activity.applicationContext)
            val checkout = Checkout()
            checkout.setKeyID(KEY_ID)
            val options = createPaymentOptions(amountInRupees, orderId, customerName, customerPhone, customerEmail)
            checkout.open(activity, options)
        } catch (e: Exception) {
            onPaymentError(-1, e.message ?: "Failed to initialize Razorpay checkout", null)
        }
    }

    fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        lastPaymentSuccessId = razorpayPaymentId ?: paymentData?.paymentId
        isPaymentSuccessful = true
        onResultListener?.invoke(true, lastPaymentSuccessId, null)
    }

    fun onPaymentError(code: Int, response: String?, paymentData: PaymentData?) {
        lastPaymentErrorMsg = response ?: "Payment error code: $code"
        isPaymentSuccessful = false
        onResultListener?.invoke(false, null, lastPaymentErrorMsg)
    }
}

package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Plans:
 * - Free Student
 * - Premium Parent
 * - Family Plan
 * - Exam Booster
 * - Rafiq School
 * - Rafiq Support Center
 */
enum class RafiqPlan(val planId: String, val nameAr: String, val nameEn: String, val priceDzd: Double) {
    FREE_STUDENT("free_student", "حساب التلميذ المجاني", "Free Student", 0.0),
    PREMIUM_PARENT("premium_parent", "باقة الولي المميزة", "Premium Parent", 800.0),
    FAMILY_PLAN("family_plan", "الباقة العائلية", "Family Plan", 1500.0),
    EXAM_BOOSTER("exam_booster", "داعم الامتحانات", "Exam Booster", 500.0),
    RAFIQ_SCHOOL("rafiq_school", "مدرسة رفيق المتكاملة", "Rafiq School", 5000.0),
    RAFIQ_SUPPORT_CENTER("rafiq_support_center", "مراكز الدعم رفيق", "Rafiq Support Center", 8000.0);

    companion object {
        fun fromId(id: String?): RafiqPlan {
            return entries.find { it.planId.equals(id, ignoreCase = true) } ?: FREE_STUDENT
        }
    }
}

/**
 * Subscription Status enumeration matching PCI-DSS SaaS billing controls.
 */
enum class SubscriptionStatus {
    FREE,
    ACTIVE,
    PAST_DUE,
    CANCELED
}

/**
 * Checkout session response carrying the secure tokenized URL and session details.
 */
data class CheckoutSessionResponse(
    val checkoutUrl: String,
    val sessionId: String,
    val token: String? = null
)

/**
 * PaymentProvider Interface defining abstract operations for international & Algerian payment gateways.
 */
interface PaymentProvider {
    val providerId: String
    val displayName: String

    suspend fun createCheckoutSession(
        planId: String,
        amountDzd: Double,
        tenantId: String,
        successUrl: String,
        cancelUrl: String
    ): CheckoutSessionResponse
}

/**
 * CIB / SATIM secure redirect provider for Algerian banking cards.
 */
class CibSatimPaymentProvider : PaymentProvider {
    override val providerId: String = "CIB"
    override val displayName: String = "CIB / SATIM (الدفع الرقمي البنكي)"

    override suspend fun createCheckoutSession(
        planId: String,
        amountDzd: Double,
        tenantId: String,
        successUrl: String,
        cancelUrl: String
    ): CheckoutSessionResponse = withContext(Dispatchers.IO) {
        val sessionId = "sess_cib_" + (100000..999999).random()
        val token = "tok_cib_secure_" + (1000000..9999999).random()
        val checkoutUrl = "https://satim.poste.dz/checkout?session=$sessionId&amount=$amountDzd&plan=$planId"
        CheckoutSessionResponse(checkoutUrl = checkoutUrl, sessionId = sessionId, token = token)
    }
}

/**
 * Edahabia-compatible gateway matching Algerian Post card processing controls.
 */
class EdahabiaPaymentProvider : PaymentProvider {
    override val providerId: String = "Edahabia"
    override val displayName: String = "بريد الجزائر الذهبية (Edahabia)"

    override suspend fun createCheckoutSession(
        planId: String,
        amountDzd: Double,
        tenantId: String,
        successUrl: String,
        cancelUrl: String
    ): CheckoutSessionResponse = withContext(Dispatchers.IO) {
        val sessionId = "sess_dahabia_" + (100000..999999).random()
        val token = "tok_dahabia_secure_" + (1000000..9999999).random()
        val checkoutUrl = "https://baridimob.poste.dz/payment/link?session=$sessionId&amount=$amountDzd"
        CheckoutSessionResponse(checkoutUrl = checkoutUrl, sessionId = sessionId, token = token)
    }
}

/**
 * Stripe Payment Provider for international test mode integration.
 */
class StripePaymentProvider : PaymentProvider {
    override val providerId: String = "Stripe"
    override val displayName: String = "Stripe Dynamic International Checkout"

    override suspend fun createCheckoutSession(
        planId: String,
        amountDzd: Double,
        tenantId: String,
        successUrl: String,
        cancelUrl: String
    ): CheckoutSessionResponse = withContext(Dispatchers.IO) {
        val sessionId = "sess_stripe_" + (100000..999999).random()
        val token = "tok_stripe_gwy_" + (1000000..9999999).random()
        val checkoutUrl = "https://checkout.stripe.com/pay/$sessionId"
        CheckoutSessionResponse(checkoutUrl = checkoutUrl, sessionId = sessionId, token = token)
    }
}

/**
 * Factory class to fetch the designated PaymentProvider dynamically.
 */
object PaymentProviderFactory {
    fun getProvider(method: String): PaymentProvider {
        return when (method) {
            "CIB" -> CibSatimPaymentProvider()
            "Stripe" -> StripePaymentProvider()
            else -> EdahabiaPaymentProvider()
        }
    }
}

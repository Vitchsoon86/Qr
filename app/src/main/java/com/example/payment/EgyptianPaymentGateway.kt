package com.example.payment

import java.util.Locale
import java.util.UUID

enum class EgyptianPaymentProvider(
    val id: String,
    val labelAr: String,
    val subtitleAr: String,
    val integrationHintAr: String,
) {
    PAYMOB(
        id = "paymob",
        labelAr = "Paymob • بطاقة بنكية / ميزة",
        subtitleAr = "جاهز للربط مع Visa / Mastercard / Meeza",
        integrationHintAr = "يتطلب مفاتيح API وحساب تاجر Paymob وWebhook آمن لتأكيد الدفع تلقائيًا.",
    ),
    FAWRY(
        id = "fawry",
        labelAr = "Fawry • كود دفع فوري",
        subtitleAr = "جاهز لتوليد كود سداد عبر منافذ فوري",
        integrationHintAr = "يتطلب تفعيل حساب تاجر FawryPay وتكامل خادم آمن لاستلام إشعارات السداد.",
    ),
    INSTAPAY(
        id = "instapay",
        labelAr = "InstaPay • تحويل إنستاباي",
        subtitleAr = "طلب يدوي يُراجع من لوحة الإدارة",
        integrationHintAr = "يُحفظ الطلب بحالة (بانتظار مراجعة التحويل) ولا يتم التفعيل إلا بعد تأكيد الإدارة الفعلي.",
    ),
    VODAFONE_CASH(
        id = "vodafone_cash",
        labelAr = "Vodafone Cash • محفظة إلكترونية",
        subtitleAr = "طلب يدوي أو ربط مستقبلي عبر Paymob Wallet",
        integrationHintAr = "يُحفظ الطلب بحالة معلّقة دون محاكاة دفع ناجح لحين تأكيد الاستلام أو ربط البوابة.",
    ),
}

data class PaymentPrepRequest(
    val itemTitle: String,
    val finalPriceEgp: Double,
    val provider: EgyptianPaymentProvider,
    val customerEmail: String,
)

data class PaymentPrepResult(
    val orderReference: String,
    val initialStatus: String,
    val statusMessageAr: String,
    val requiresMerchantActivation: Boolean,
)

/**
 * Clean abstraction prepared for future Egyptian payment gateways.
 * Strictly NEVER simulates successful payments or charges cards.
 */
interface EgyptianPaymentGateway {
    fun prepareOrder(request: PaymentPrepRequest): PaymentPrepResult
}

class PendingEgyptianPaymentGateway : EgyptianPaymentGateway {
    override fun prepareOrder(request: PaymentPrepRequest): PaymentPrepResult {
        val codeSuffix = UUID.randomUUID().toString().replace("-", "").take(6).uppercase(Locale.US)
        val prefix = when (request.provider) {
            EgyptianPaymentProvider.PAYMOB -> "PMB"
            EgyptianPaymentProvider.FAWRY -> "FWR"
            EgyptianPaymentProvider.INSTAPAY -> "INP"
            EgyptianPaymentProvider.VODAFONE_CASH -> "VFC"
        }
        val orderRef = "QRA-$prefix-$codeSuffix"
        val isManual = request.provider == EgyptianPaymentProvider.INSTAPAY ||
            request.provider == EgyptianPaymentProvider.VODAFONE_CASH
        val status = if (isManual) "awaiting_transfer" else "pending_gateway"
        val message = if (isManual) {
            "تم تسجيل طلبك المعلّق برقم ($orderRef) عبر ${request.provider.labelAr}. لم يُحاكَ أي دفع ناجح — يتم تفعيل التصميم بعد تأكيد التحويل فعليًا من الإدارة."
        } else {
            "تم تجهيز الطلب المعلّق برقم ($orderRef) لبوابة ${request.provider.labelAr}. بوابة الدفع غير مفعّلة بعد ولم يتم خصم أي مبلغ."
        }
        return PaymentPrepResult(
            orderReference = orderRef,
            initialStatus = status,
            statusMessageAr = message,
            requiresMerchantActivation = !isManual,
        )
    }
}

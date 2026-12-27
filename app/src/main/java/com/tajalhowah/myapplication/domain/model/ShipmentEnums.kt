package com.tajalhowah.myapplication.domain.model

enum class ShipmentStatus(val labelAr: String, val labelEn: String) {
    DRAFT("مسودة", "Draft"),
    PENDING_BIDS("بانتظار العروض", "Pending bids"),
    BIDS_CLOSED("انتهت المزايدة", "Bids closed"),
    ACCEPTED("تم قبول عرض", "Bid accepted"),
    ASSIGNED("تم التعيين", "Assigned"),
    PICKUP_SCHEDULED("استلام مجدول", "Pickup scheduled"),
    EN_ROUTE_TO_PICKUP("في الطريق للاستلام", "On the way to pickup"),
    ARRIVED_AT_PICKUP("وصل لموقع الاستلام", "Arrived at pickup"),
    LOADING("جارٍ التحميل", "Loading"),
    IN_TRANSIT("في الطريق", "In transit"),
    OUT_FOR_DELIVERY("في طريقه للتسليم", "Out for delivery"),
    DELIVERED("تم التسليم", "Delivered"),
    COMPLETED("مكتملة", "Completed"),
    CANCELLED("ملغاة", "Cancelled"),
    FAILED("فشلت", "Failed"),
    DISPUTED("يوجد نزاع", "Disputed");

    val isTerminal: Boolean
        get() = this in setOf(COMPLETED, CANCELLED, FAILED)

    val isActive: Boolean
        get() = this in setOf(
            ACCEPTED, ASSIGNED, PICKUP_SCHEDULED, EN_ROUTE_TO_PICKUP,
            ARRIVED_AT_PICKUP, LOADING,
            IN_TRANSIT, OUT_FOR_DELIVERY,
        )

    /** حالات المزايدة المفتوحة التي يقبل فيها النظام عروضًا جديدة. */
    val acceptsBids: Boolean
        get() = this in setOf(DRAFT, PENDING_BIDS)

    companion object {
        fun fromWire(value: String?): ShipmentStatus? =
            entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) }
    }
}

fun ShipmentStatus.asCurrentTripStatus(): ShipmentStatus = when (this) {
    ShipmentStatus.ASSIGNED -> ShipmentStatus.ACCEPTED
    ShipmentStatus.PICKUP_SCHEDULED -> ShipmentStatus.EN_ROUTE_TO_PICKUP
    else -> this
}

val ShipmentStatus.label: String
    get() = if (com.tajalhowah.myapplication.ui.components.LocaleHelper.isArabicLocale()) labelAr else labelEn

enum class CargoType(val labelAr: String, val labelEn: String) {
    GENERAL("بضائع عامة", "General cargo"),
    HEAVY_MACHINERY("معدات ثقيلة", "Heavy machinery"),
    CONSTRUCTION_MATERIALS("مواد بناء", "Construction materials"),
    FURNITURE("أثاث", "Furniture"),
    VEHICLE("مركبة", "Vehicle"),
    FRAGILE("قابلة للكسر", "Fragile"),
    PERISHABLE("مواد سريعة التلف", "Perishable"),
    HAZARDOUS("مواد خطرة", "Hazardous"),
    LIQUID_BULK("سوائل سائبة", "Liquid bulk"),
    CONTAINER("حاوية", "Container"),
    OTHER("أخرى", "Other"),
}

val CargoType.label: String
    get() = if (com.tajalhowah.myapplication.ui.components.LocaleHelper.isArabicLocale()) labelAr else labelEn

enum class VehicleType(val labelAr: String, val labelEn: String) {
    WINCH("ونش", "Winch"),
    PICKUP("بيك أب", "Pickup"),
    VAN("فان", "Van"),
    BOX_TRUCK("شاحنة صندوق", "Box truck"),
    FLATBED("سطح مفتوح", "Flatbed"),
    HEAVY_TRUCK("شاحنة ثقيلة", "Heavy truck"),
    TRAILER("مقطورة", "Trailer"),
    LOWBED("لو بيد", "Lowbed"),
    TANKER("صهريج", "Tanker"),
    CONTAINER_TRUCK("شاحنة حاويات", "Container truck"),
    CRANE_TRUCK("شاحنة رافعة", "Crane truck"),
    OTHER("أخرى", "Other"),
}

val VehicleType.label: String
    get() = if (com.tajalhowah.myapplication.ui.components.LocaleHelper.isArabicLocale()) labelAr else labelEn

enum class PaymentMethod(val labelAr: String, val labelEn: String) {
    CASH_ON_DELIVERY("دفع عند الاستلام", "Cash on delivery"),
    CARD("بطاقة", "Card"),
    BANK_TRANSFER("تحويل بنكي", "Bank transfer"),
    WALLET("محفظة إلكترونية", "Wallet"),
    PLATFORM_ESCROW("ضمان المنصة", "Platform escrow"),
}

val PaymentMethod.label: String
    get() = if (com.tajalhowah.myapplication.ui.components.LocaleHelper.isArabicLocale()) labelAr else labelEn

enum class PaymentStatus(val labelAr: String, val labelEn: String) {
    UNPAID("غير مدفوعة", "Unpaid"),
    PENDING("قيد المعالجة", "Pending"),
    PAID("مدفوعة", "Paid"),
    REFUNDED("مستردة", "Refunded"),
    FAILED("فشلت", "Failed"),
    HELD_IN_ESCROW("محتجزة بالضمان", "Held in escrow"),
    RELEASED("تم تحريرها", "Released"),
}

val PaymentStatus.label: String
    get() = if (com.tajalhowah.myapplication.ui.components.LocaleHelper.isArabicLocale()) labelAr else labelEn

enum class Urgency(val labelAr: String, val labelEn: String) {
    FLEXIBLE("مرنة", "Flexible"),
    NORMAL("عادية", "Normal"),
    URGENT("عاجلة", "Urgent"),
    SAME_DAY("نفس اليوم", "Same day"),
}

val Urgency.label: String
    get() = if (com.tajalhowah.myapplication.ui.components.LocaleHelper.isArabicLocale()) labelAr else labelEn

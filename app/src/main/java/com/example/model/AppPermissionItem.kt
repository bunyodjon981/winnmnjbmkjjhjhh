package com.example.model

enum class PermissionCategory(val titleUz: String) {
    MEDIA("Kamera va Media"),
    LOCATION("Joylashuv (GPS)"),
    NETWORK("Tarmoq va Ulanish"),
    SYSTEM("Bildirishnoma va Tizim"),
    PERSONAL("Aloqa va Taqvim"),
    SENSORS("Sensorlar va Biometrika")
}

data class AppPermissionItem(
    val id: String,
    val androidManifestName: String,
    val iosPlistKey: String,
    val windowsCapability: String,
    val titleUz: String,
    val descriptionUz: String,
    val category: PermissionCategory,
    val isDangerous: Boolean
)

object AppPermissionsCatalog {
    val all: List<AppPermissionItem> = listOf(
        // Media & Camera
        AppPermissionItem(
            id = "CAMERA",
            androidManifestName = "android.permission.CAMERA",
            iosPlistKey = "NSCameraUsageDescription",
            windowsCapability = "webcam",
            titleUz = "Kamera",
            descriptionUz = "Rasm va video olish, QR kodlarni skanerlash uchun",
            category = PermissionCategory.MEDIA,
            isDangerous = true
        ),
        AppPermissionItem(
            id = "RECORD_AUDIO",
            androidManifestName = "android.permission.RECORD_AUDIO",
            iosPlistKey = "NSMicrophoneUsageDescription",
            windowsCapability = "microphone",
            titleUz = "Mikrofon (Ovoz yozish)",
            descriptionUz = "Ovozli xabarlar, qo'ng'iroq va audio yozish uchun",
            category = PermissionCategory.MEDIA,
            isDangerous = true
        ),
        AppPermissionItem(
            id = "MODIFY_AUDIO_SETTINGS",
            androidManifestName = "android.permission.MODIFY_AUDIO_SETTINGS",
            iosPlistKey = "NSMicrophoneUsageDescription",
            windowsCapability = "microphone",
            titleUz = "Audio sozlamalari",
            descriptionUz = "Dinamik, naushnik va ovoz balandligini boshqarish",
            category = PermissionCategory.MEDIA,
            isDangerous = false
        ),
        AppPermissionItem(
            id = "PHOTO_PICKER",
            androidManifestName = "android.permission.READ_MEDIA_VISUAL_USER_SELECTED",
            iosPlistKey = "NSPhotoLibraryUsageDescription",
            windowsCapability = "picturesLibrary",
            titleUz = "Galereya va Rasmlar",
            descriptionUz = "Foydalanuvchi tanlagan rasm va videolarni yuklash",
            category = PermissionCategory.MEDIA,
            isDangerous = true
        ),

        // Location
        AppPermissionItem(
            id = "ACCESS_FINE_LOCATION",
            androidManifestName = "android.permission.ACCESS_FINE_LOCATION",
            iosPlistKey = "NSLocationWhenInUseUsageDescription",
            windowsCapability = "location",
            titleUz = "Aniq joylashuv (GPS)",
            descriptionUz = "Xarita, navigatsiya va aniq manzilni aniqlash",
            category = PermissionCategory.LOCATION,
            isDangerous = true
        ),
        AppPermissionItem(
            id = "ACCESS_COARSE_LOCATION",
            androidManifestName = "android.permission.ACCESS_COARSE_LOCATION",
            iosPlistKey = "NSLocationWhenInUseUsageDescription",
            windowsCapability = "location",
            titleUz = "Taxminiy joylashuv",
            descriptionUz = "Shahar, ob-havo va hududni aniqlash (Wi-Fi/Uyali)",
            category = PermissionCategory.LOCATION,
            isDangerous = true
        ),

        // Network & Connectivity
        AppPermissionItem(
            id = "INTERNET",
            androidManifestName = "android.permission.INTERNET",
            iosPlistKey = "NSAppTransportSecurity",
            windowsCapability = "internetClient",
            titleUz = "Internetga ulanish",
            descriptionUz = "API so'rovlar, veb-sahifalar va ma'lumot almashish",
            category = PermissionCategory.NETWORK,
            isDangerous = false
        ),
        AppPermissionItem(
            id = "ACCESS_NETWORK_STATE",
            androidManifestName = "android.permission.ACCESS_NETWORK_STATE",
            iosPlistKey = "NSLocalNetworkUsageDescription",
            windowsCapability = "privateNetworkClientServer",
            titleUz = "Tarmoq holatini tekshirish",
            descriptionUz = "Internet bor-yo'qligini va ulanish turini aniqlash",
            category = PermissionCategory.NETWORK,
            isDangerous = false
        ),
        AppPermissionItem(
            id = "ACCESS_WIFI_STATE",
            androidManifestName = "android.permission.ACCESS_WIFI_STATE",
            iosPlistKey = "NSLocalNetworkUsageDescription",
            windowsCapability = "wiFiControl",
            titleUz = "Wi-Fi ma'lumotlari",
            descriptionUz = "Wi-Fi ulanish holati va signal darajasini o'qish",
            category = PermissionCategory.NETWORK,
            isDangerous = false
        ),
        AppPermissionItem(
            id = "BLUETOOTH_CONNECT",
            androidManifestName = "android.permission.BLUETOOTH_CONNECT",
            iosPlistKey = "NSBluetoothAlwaysUsageDescription",
            windowsCapability = "bluetooth",
            titleUz = "Bluetooth ulanish",
            descriptionUz = "Bluetooth qurilmalar bilan bog'lanish",
            category = PermissionCategory.NETWORK,
            isDangerous = true
        ),
        AppPermissionItem(
            id = "BLUETOOTH_SCAN",
            androidManifestName = "android.permission.BLUETOOTH_SCAN",
            iosPlistKey = "NSBluetoothPeripheralUsageDescription",
            windowsCapability = "bluetooth",
            titleUz = "Bluetooth qidirish",
            descriptionUz = "Atrofdagi BLE va Bluetooth qurilmalarni topish",
            category = PermissionCategory.NETWORK,
            isDangerous = true
        ),
        AppPermissionItem(
            id = "NFC",
            androidManifestName = "android.permission.NFC",
            iosPlistKey = "NFCReaderUsageDescription",
            windowsCapability = "proximity",
            titleUz = "NFC aloqa",
            descriptionUz = "Kontaktsiz kartalar va NFC teglarni o'qish",
            category = PermissionCategory.NETWORK,
            isDangerous = false
        ),

        // System & Notifications
        AppPermissionItem(
            id = "POST_NOTIFICATIONS",
            androidManifestName = "android.permission.POST_NOTIFICATIONS",
            iosPlistKey = "UNUserNotificationCenter",
            windowsCapability = "toastNotification",
            titleUz = "Bildirishnomalar (Push)",
            descriptionUz = "Foydalanuvchiga xabar va eslatmalar yuborish",
            category = PermissionCategory.SYSTEM,
            isDangerous = true
        ),
        AppPermissionItem(
            id = "VIBRATE",
            androidManifestName = "android.permission.VIBRATE",
            iosPlistKey = "UIRequiredDeviceCapabilities",
            windowsCapability = "haptics",
            titleUz = "Vibratsiya",
            descriptionUz = "Tugma bosilganda yoki xabar kelganda tebranish",
            category = PermissionCategory.SYSTEM,
            isDangerous = false
        ),
        AppPermissionItem(
            id = "WAKE_LOCK",
            androidManifestName = "android.permission.WAKE_LOCK",
            iosPlistKey = "UIApplicationExitsOnSuspend",
            windowsCapability = "backgroundMediaPlayback",
            titleUz = "Ekranni uyg'oq saqlash",
            descriptionUz = "Video yoki yuklanish vaqtida ekran o'chmasligi",
            category = PermissionCategory.SYSTEM,
            isDangerous = false
        ),
        AppPermissionItem(
            id = "FOREGROUND_SERVICE",
            androidManifestName = "android.permission.FOREGROUND_SERVICE",
            iosPlistKey = "UIBackgroundModes",
            windowsCapability = "extendedExecutionUnconstrained",
            titleUz = "Fon xizmati (Background)",
            descriptionUz = "Ilova yopilganda ham foydali jarayonni davom ettirish",
            category = PermissionCategory.SYSTEM,
            isDangerous = false
        ),

        // Personal & Contacts
        AppPermissionItem(
            id = "READ_CONTACTS",
            androidManifestName = "android.permission.READ_CONTACTS",
            iosPlistKey = "NSContactsUsageDescription",
            windowsCapability = "contacts",
            titleUz = "Kontaktlarni o'qish",
            descriptionUz = "Telefon raqamlar va do'stlar ro'yxatini ko'rish",
            category = PermissionCategory.PERSONAL,
            isDangerous = true
        ),
        AppPermissionItem(
            id = "READ_CALENDAR",
            androidManifestName = "android.permission.READ_CALENDAR",
            iosPlistKey = "NSCalendarsUsageDescription",
            windowsCapability = "appointments",
            titleUz = "Taqvimni o'qish",
            descriptionUz = "Rejalashtirilgan tadbir va eslatmalarni ko'rish",
            category = PermissionCategory.PERSONAL,
            isDangerous = true
        ),
        AppPermissionItem(
            id = "WRITE_CALENDAR",
            androidManifestName = "android.permission.WRITE_CALENDAR",
            iosPlistKey = "NSCalendarsWriteOnlyAccessUsageDescription",
            windowsCapability = "appointments",
            titleUz = "Taqvimga yozish",
            descriptionUz = "Yangi uchrashuv va eslatmalar qo'shish",
            category = PermissionCategory.PERSONAL,
            isDangerous = true
        ),
        AppPermissionItem(
            id = "CALL_PHONE",
            androidManifestName = "android.permission.CALL_PHONE",
            iosPlistKey = "LSApplicationQueriesSchemes",
            windowsCapability = "phoneCall",
            titleUz = "Qo'ng'iroq qilish",
            descriptionUz = "Ilovadan to'g'ridan-to'g'ri telefon qo'ng'irog'i boshlash",
            category = PermissionCategory.PERSONAL,
            isDangerous = true
        ),

        // Sensors & Biometrics
        AppPermissionItem(
            id = "USE_BIOMETRIC",
            androidManifestName = "android.permission.USE_BIOMETRIC",
            iosPlistKey = "NSFaceIDUsageDescription",
            windowsCapability = "userAccountInformation",
            titleUz = "Biometrik himoya (FaceID / Barmoq izi)",
            descriptionUz = "Ilovaga barmoq izi yoki yuz orqali kirish",
            category = PermissionCategory.SENSORS,
            isDangerous = false
        ),
        AppPermissionItem(
            id = "ACTIVITY_RECOGNITION",
            androidManifestName = "android.permission.ACTIVITY_RECOGNITION",
            iosPlistKey = "NSMotionUsageDescription",
            windowsCapability = "activity",
            titleUz = "Harakat va qadam sensori",
            descriptionUz = "Yurish, yugurish va jismoniy faollikni kuzatish",
            category = PermissionCategory.SENSORS,
            isDangerous = true
        ),
        AppPermissionItem(
            id = "BODY_SENSORS",
            androidManifestName = "android.permission.BODY_SENSORS",
            iosPlistKey = "NSHealthShareUsageDescription",
            windowsCapability = "humanInterfaceDevice",
            titleUz = "Salomatlik sensorlari",
            descriptionUz = "Yurak urishi va biometrik datchiklarni o'qish",
            category = PermissionCategory.SENSORS,
            isDangerous = true
        )
    )

    val defaultEnabledIds: List<String> = listOf("INTERNET", "ACCESS_NETWORK_STATE")

    fun findById(id: String): AppPermissionItem? = all.firstOrNull { it.id == id }
}

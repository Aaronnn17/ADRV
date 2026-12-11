package com.example.adrv.model

import java.util.UUID

enum class CardSkin(
    val id: String,
    val title: String,
    val isPremium: Boolean
) {
    OFFICIAL("official", "Oficial", false),
    FRANJA_ROJA("franja_roja", "Franjirrojo (Blanco)", true),
    NEGRA_FRANJA("negra_franja", "Franjirrojo (Negro)", true),
    ESTRASBURGO_BUKANEROS("estrasburgo_bukaneros", "Estrasburgo Bukaneros", true),
    CENTENARIO("centenario", "Edición Centenario", true),
    GRADA("grada", "Edición Grada", true)
}

data class AbonoData(
    val id: String = UUID.randomUUID().toString(),
    val alias: String = "Mi Abono",
    val abonadoNo: String = "",
    val nombre: String = "",
    val apellidos: String = "",
    val puertas: String = "",
    val grada: String = "",
    val fila: String = "",
    val asiento: String = "",
    val categoria: String = "ADULTO",
    val codigoSocio: String = "",
    val temporada: String = "TEMPORADA 2026/2027",
    val barcodeNumber: String = "",
    val barcodeFormat: String = "CODE_128",
    val sponsorText: String = "DIGI",
    val skinId: String = CardSkin.OFFICIAL.id,
    val frontPhotoPath: String? = null,
    val backPhotoPath: String? = null
) {
    val isConfigured: Boolean
        get() = abonadoNo.isNotBlank() || nombre.isNotBlank() || frontPhotoPath != null || backPhotoPath != null
}
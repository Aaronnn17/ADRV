package com.example.adrv.data

import android.content.Context
import android.net.Uri
import com.example.adrv.model.AbonoData
import com.example.adrv.model.CardSkin
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

class AbonoStorage(private val context: Context) {

    private val prefs = context.getSharedPreferences("abono_prefs_v2", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadAllAbonos(): List<AbonoData> {
        val json = prefs.getString("all_abonos_json", null)
        if (!json.isNullOrBlank()) {
            try {
                val type = object : TypeToken<List<AbonoData>>() {}.type
                val list: List<AbonoData> = gson.fromJson(json, type) ?: emptyList()
                if (list.isNotEmpty()) return list
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Migration or fallback: Single Abono
        val single = loadSingleLegacyAbono()
        return listOf(single)
    }

    fun saveAllAbonos(list: List<AbonoData>) {
        val json = gson.toJson(list)
        prefs.edit().putString("all_abonos_json", json).apply()

        // Also save primary abono to legacy fields for backward compatibility
        list.firstOrNull()?.let { saveSingleLegacyAbono(it) }
    }

    fun loadAbonoData(): AbonoData {
        return loadAllAbonos().firstOrNull() ?: AbonoData()
    }

    fun saveAbonoData(data: AbonoData) {
        val all = loadAllAbonos().toMutableList()
        val index = all.indexOfFirst { it.id == data.id }
        if (index >= 0) {
            all[index] = data
        } else {
            all.add(data)
        }
        saveAllAbonos(all)
    }

    private fun loadSingleLegacyAbono(): AbonoData {
        return AbonoData(
            id = prefs.getString("abono_id", UUID.randomUUID().toString()) ?: UUID.randomUUID().toString(),
            alias = prefs.getString("alias", "Mi Abono") ?: "Mi Abono",
            abonadoNo = prefs.getString("abonadoNo", "") ?: "",
            nombre = prefs.getString("nombre", "") ?: "",
            apellidos = prefs.getString("apellidos", "") ?: "",
            puertas = prefs.getString("puertas", "") ?: "",
            grada = prefs.getString("grada", "") ?: "",
            fila = prefs.getString("fila", "") ?: "",
            asiento = prefs.getString("asiento", "") ?: "",
            categoria = prefs.getString("categoria", "") ?: "",
            codigoSocio = prefs.getString("codigoSocio", "") ?: "",
            temporada = prefs.getString("temporada", "") ?: "",
            barcodeNumber = prefs.getString("barcodeNumber", "") ?: "",
            barcodeFormat = prefs.getString("barcodeFormat", "CODE_128") ?: "CODE_128",
            sponsorText = prefs.getString("sponsorText", "") ?: "",
            skinId = prefs.getString("skinId", CardSkin.OFFICIAL.id) ?: CardSkin.OFFICIAL.id,
            frontPhotoPath = prefs.getString("frontPhotoPath", null),
            backPhotoPath = prefs.getString("backPhotoPath", null)
        )
    }

    private fun saveSingleLegacyAbono(data: AbonoData) {
        prefs.edit()
            .putString("abono_id", data.id)
            .putString("alias", data.alias)
            .putString("abonadoNo", data.abonadoNo)
            .putString("nombre", data.nombre)
            .putString("apellidos", data.apellidos)
            .putString("puertas", data.puertas)
            .putString("grada", data.grada)
            .putString("fila", data.fila)
            .putString("asiento", data.asiento)
            .putString("categoria", data.categoria)
            .putString("codigoSocio", data.codigoSocio)
            .putString("temporada", data.temporada)
            .putString("barcodeNumber", data.barcodeNumber)
            .putString("barcodeFormat", data.barcodeFormat)
            .putString("sponsorText", data.sponsorText)
            .putString("skinId", data.skinId)
            .putString("frontPhotoPath", data.frontPhotoPath)
            .putString("backPhotoPath", data.backPhotoPath)
            .apply()
    }

    fun savePhotoFromUri(uri: Uri, isFront: Boolean, abonoId: String = "primary"): String? {
        return try {
            val fileName = if (isFront) "abono_front_$abonoId.jpg" else "abono_back_$abonoId.jpg"
            val file = File(context.filesDir, fileName)
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val outputStream = FileOutputStream(file)
            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
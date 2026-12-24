package com.example.ourspace.data.repository

import android.util.Log
import com.example.ourspace.BuildConfig
import com.example.ourspace.data.model.AppVersionInfo
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UpdateRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun checkForUpdate(): Result<AppVersionInfo?> = runCatching {
        Log.d("OurSpaceUpdate", "Iniciando checkForUpdate. VERSION_CODE local = ${BuildConfig.VERSION_CODE}")

        val snapshot = firestore
            .collection("app_config")
            .document("version")
            .get()
            .await()

        Log.d("OurSpaceUpdate", "Documento existe = ${snapshot.exists()}, datos crudos = ${snapshot.data}")

        if (!snapshot.exists()) return@runCatching null

        val remoteInfo = snapshot.toObject(AppVersionInfo::class.java)
        Log.d("OurSpaceUpdate", "Mapeado a AppVersionInfo = $remoteInfo")

        if (remoteInfo != null &&
            remoteInfo.latestVersionCode > BuildConfig.VERSION_CODE &&
            remoteInfo.apkUrl.isNotBlank()
        ) {
            Log.d("OurSpaceUpdate", "¡Actualización detectada! Mostrando diálogo...")
            remoteInfo
        } else {
            Log.d("OurSpaceUpdate", "No cumple condición para actualizar.")
            null
        }
    }.onFailure { e ->
        Log.e("OurSpaceUpdate", "Error al consultar Firestore: ${e.message}", e)
    }
}


/*Archivo encargado de comparar entre la version en la nube y la instalada en el dispositivo*/
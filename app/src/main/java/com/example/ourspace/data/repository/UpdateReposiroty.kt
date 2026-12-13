package com.example.ourspace.data.repository

import com.example.ourspace.BuildConfig
import com.example.ourspace.data.model.AppVersionInfo
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UpdateRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun checkForUpdate(): Result<AppVersionInfo?> = runCatching {
        val snapshot = firestore
            .collection("app_config")
            .document("version")
            .get()
            .await()

        val remoteInfo = snapshot.toObject(AppVersionInfo::class.java) ?: return@runCatching null

        if (remoteInfo.latestVersionCode > BuildConfig.VERSION_CODE && remoteInfo.apkUrl.isNotBlank()) {
            remoteInfo
        } else {
            null
        }
    }
}

/*Archivo encargado de comparar entre la version en la nube y la instalada en el dispositivo*/
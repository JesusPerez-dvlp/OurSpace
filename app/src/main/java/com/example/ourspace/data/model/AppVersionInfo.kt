package com.example.ourspace.data.model

data class AppVersionInfo(
    val latestVersionCode: Int = 1,
    val latestVersionName: String = "1.0",
    val apkUrl: String = "",
    val releaseNotes: String = "",
    val forceUpdate: Boolean = false
)

/*Archivo necesario para saber que version de la app es
* Con el fin de poder actualizarla a futuro mediante
* drops en colaboracion con GitHub*/

package com.innofy.simcall

import java.io.File

actual fun ensureSimConnectConfig() {
    val configFile = File("SimConnect.cfg")

    if (!configFile.exists()) {
        try {
            // Varsayılan SimConnect.cfg içeriği
            val defaultConfig = """
                [SimConnect]
                Protocol=IPv4
                Address=127.0.0.1
                Port=500

                [SimConnect.1]
                Protocol=IPv6
                Address=127.0.0.1
                Port=501

                [SimConnect.2]
                Protocol=Pipe
                Address=127.0.0.1
                Port=Custom/SimConnect
            """.trimIndent()

            configFile.writeText(defaultConfig)
            println("SimConnect.cfg otomatik olarak çalışma dizinine oluşturuldu.")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
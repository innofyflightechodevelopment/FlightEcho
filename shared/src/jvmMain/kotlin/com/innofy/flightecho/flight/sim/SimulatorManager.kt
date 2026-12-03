package com.innofy.flightecho.flight.sim

import com.innofy.flightecho.flight.core.SimulatorVersion
import java.io.File

data class SimulatorInstallInfo(
    val version: SimulatorVersion,
    val installType: SimInstallType,
    val userCfgPath: File?,
    val packagesPath: File?,
    val communityPath: File?,
    val officialPath: File?
) {
    val officialContent: File?
        get() {
            val parent = officialPath ?: return null
            if (installType == SimInstallType.MICROSOFT_STORE)
                return File(parent, "OneStore")

            return File(parent, "Steam")
        }
}

enum class SimInstallType {
    MICROSOFT_STORE,
    STEAM
}

object SimulatorManager {
    fun first(): SimulatorInstallInfo {
        return detectInstalledSimulators().first()
    }

    /**
     * Sistemde kurulu olan MSFS 2020 veya MSFS 2024 simülatörlerini,
     * kurulum türünü (MS Store / Steam) ve paket klasörlerini (Community / Official) tespit eder.
     */
    fun detectInstalledSimulators(): List<SimulatorInstallInfo> {
        val results = mutableListOf<SimulatorInstallInfo>()

        val localAppData =
            System.getenv("LOCALAPPDATA") ?: "${System.getProperty("user.home")}/AppData/Local"
        val appData =
            System.getenv("APPDATA") ?: "${System.getProperty("user.home")}/AppData/Roaming"

        // 1. MSFS 2020 Tespiti
        // A) MS Store (Xbox / Microsoft Store)
        val ms2020StoreDir = File(localAppData, "Packages/Microsoft.FlightSimulator_8wekyb3d8bbwe")
        if (ms2020StoreDir.exists()) {
            val userCfg = File(ms2020StoreDir, "LocalCache/UserCfg.opt")
            val defaultPackages = File(ms2020StoreDir, "LocalCache/Packages")
            results.add(
                resolveSimInfo(
                    SimulatorVersion.MSFS_2020,
                    SimInstallType.MICROSOFT_STORE,
                    userCfg,
                    defaultPackages
                )
            )
        }

        // B) Steam
        val ms2020SteamDir = File(appData, "Microsoft Flight Simulator")
        if (ms2020SteamDir.exists()) {
            val userCfg = File(ms2020SteamDir, "UserCfg.opt")
            val defaultPackages = File(ms2020SteamDir, "Packages")
            results.add(
                resolveSimInfo(
                    SimulatorVersion.MSFS_2020,
                    SimInstallType.STEAM,
                    userCfg,
                    defaultPackages
                )
            )
        }

        // 2. MSFS 2024 Tespiti
        // A) MS Store (Paket adı: Microsoft.Limitless_8wekyb3d8bbwe veya benzeri)
        val packagesRoot = File(localAppData, "Packages")
        val limitLessDir = packagesRoot.listFiles { file ->
            file.isDirectory && (
                    file.name.equals("Microsoft.Limitless_8wekyb3d8bbwe", ignoreCase = true) ||
                            file.name.startsWith("Microsoft.Limitless", ignoreCase = true) ||
                            file.name.contains("FlightSimulator2024", ignoreCase = true)
                    )
        }?.firstOrNull()

        if (limitLessDir != null) {
            val userCfg = File(limitLessDir, "LocalCache/UserCfg.opt")
            val defaultPackages = File(limitLessDir, "LocalCache/Packages")
            results.add(
                resolveSimInfo(
                    SimulatorVersion.MSFS_2024,
                    SimInstallType.MICROSOFT_STORE,
                    userCfg,
                    defaultPackages
                )
            )
        } else {
            // Alternatif direkt yol kontrolü
            val direct2024Store = File(localAppData, "Packages/Microsoft.Limitless_8wekyb3d8bbwe")
            if (direct2024Store.exists()) {
                val userCfg = File(direct2024Store, "LocalCache/UserCfg.opt")
                val defaultPackages = File(direct2024Store, "LocalCache/Packages")
                results.add(
                    resolveSimInfo(
                        SimulatorVersion.MSFS_2024,
                        SimInstallType.MICROSOFT_STORE,
                        userCfg,
                        defaultPackages
                    )
                )
            }
        }

        // B) Steam (MSFS 2024)
        val ms2024SteamDir = File(appData, "Microsoft Flight Simulator 2024")
        if (ms2024SteamDir.exists()) {
            val userCfg = File(ms2024SteamDir, "UserCfg.opt")
            val defaultPackages = File(ms2024SteamDir, "Packages")
            results.add(
                resolveSimInfo(
                    SimulatorVersion.MSFS_2024,
                    SimInstallType.STEAM,
                    userCfg,
                    defaultPackages
                )
            )
        }

        return results
    }

    private fun resolveSimInfo(
        version: SimulatorVersion,
        installType: SimInstallType,
        userCfgFile: File,
        defaultPackagesDir: File
    ): SimulatorInstallInfo {
        var resolvedPackagesPath: File? = null

        // UserCfg.opt dosyasından InstalledPackagesPath ayarını okuma
        if (userCfgFile.exists()) {
            try {
                userCfgFile.forEachLine { line ->
                    val trimmed = line.trim()
                    if (trimmed.startsWith("InstalledPackagesPath", ignoreCase = true)) {
                        val startIndex = trimmed.indexOf('"')
                        val endIndex = trimmed.lastIndexOf('"')
                        if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                            val pathStr = trimmed.substring(startIndex + 1, endIndex)
                            val pathFile = File(pathStr)
                            if (pathFile.exists()) {
                                resolvedPackagesPath = pathFile
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Eğer UserCfg.opt içinde bulunamadıysa veya dosya yoksa varsayılan paket dizinini kontrol et
        val packagesPath =
            resolvedPackagesPath ?: if (defaultPackagesDir.exists()) defaultPackagesDir else null

        val communityPath = packagesPath?.let { File(it, "Community") }
        val officialPath = packagesPath?.let { File(it, "Official") }

        return SimulatorInstallInfo(
            version = version,
            installType = installType,
            userCfgPath = if (userCfgFile.exists()) userCfgFile else null,
            packagesPath = packagesPath,
            communityPath = communityPath,
            officialPath = officialPath
        )
    }
}

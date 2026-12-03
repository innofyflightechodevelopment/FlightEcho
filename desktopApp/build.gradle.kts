import dev.nucleusframework.desktop.application.dsl.PublishMode
import dev.nucleusframework.desktop.application.dsl.ReleaseChannel
import dev.nucleusframework.desktop.application.dsl.ReleaseType
import dev.nucleusframework.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.nucleus)
}

dependencies {
    implementation(project(":shared"))
    implementation(project(":simCall"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)
    implementation(libs.compose.components.resources)

    implementation(libs.compose.uiToolingPreview)

    implementation(libs.koin.core)
    implementation(libs.koin.compose)
    implementation(libs.koin.compose.viewmodel)
}

val buildNumberFile = rootProject.file("build-number.txt")

val buildNumber = if (buildNumberFile.exists()) {
    buildNumberFile.readText().trim().toInt() + 1
} else {
    1
}

val isDevelopment =
    project.hasProperty("dev") && (findProperty("dev")?.toString()?.lowercase() != "false")

// 1. -Ppublish Var mı? (Varsa Publish Yapar, Yoksa Yapmaz)
val shouldPublish =
    project.hasProperty("publish") && (findProperty("publish")?.toString()?.lowercase() != "false")

// 2. Base Versiyon Numaraları (Parametre verilmişse o değişir, verilmemişse 5.0.0 kullanılır)
val major = findProperty("major")?.toString() ?: "5"
val minor = findProperty("minor")?.toString() ?: "0"
val patch = findProperty("patch")?.toString() ?: "0"

val baseVersionStr = "$major.$minor.$patch"

val hasPrerelease = project.hasProperty("prerelease")
val prereleaseVal = findProperty("prerelease")?.toString()?.trim()

val prereleaseType = when {
    !prereleaseVal.isNullOrEmpty() && prereleaseVal != "true" -> prereleaseVal.lowercase()
    hasPrerelease -> "alpha"
    else -> null
}

val prePatchNum = findProperty("prePatch")?.toString()
    ?: findProperty("patch")?.toString()

/*val finalPackageVersion = if (prereleaseType != null) {
    val subSuffix = if (!prePatchNum.isNullOrEmpty()) ".$prePatchNum" else ""
    "$baseVersionStr-$prereleaseType$subSuffix+$buildNumber"
} else {
    "$baseVersionStr+$buildNumber"
}*/

val finalPackageVersion = if (prereleaseType != null) {
    val subSuffix = if (!prePatchNum.isNullOrEmpty()) ".$prePatchNum" else ""
    "$baseVersionStr-$prereleaseType$subSuffix+$buildNumber"
} else {
    baseVersionStr
}

val selectedReleaseType = if (prereleaseType != null) {
    ReleaseType.Prerelease
} else {
    ReleaseType.Release
}

nucleus.application {
    mainClass = "com.innofy.flightecho.MainKt"

    buildTypes {
        release {
            proguard {
                configurationFiles.from(file("proguard-rules.pro"))
            }
        }
    }

    nativeDistributions {
        targetFormats(TargetFormat.Dmg, TargetFormat.Nsis, TargetFormat.Deb)

        packageName = "FlightEcho V5"
        //packageVersion = "5.0.0-alpha.2+$buildNumber"
        packageVersion = finalPackageVersion
        // dev, alpha, beta, rc, stable

        description = "Realistic Flight Simulator Recording & Playback"
        vendor = "Innofy"
        copyright = "Copyright © 2025 Innofy"

        windows {
            iconFile.set(project.file("application.ico"))

            upgradeUuid = "bfef08a5-f27f-4c9f-9c84-f3d1c96be4c9"

            nsis {
                includeScript.set(project.file("installer.nsh"))

                installerLanguages = listOf("en_US")

                oneClick = false
                allowElevation = true
                perMachine = true
                allowToChangeInstallationDirectory = true

                createDesktopShortcut = true
                createStartMenuShortcut = true

                runAfterFinish = true

                menuCategory = "Innofy"
                shortcutName = "FlightEcho V5"

                deleteAppDataOnUninstall = true
            }
        }

        publish {
            publishMode = if (shouldPublish) PublishMode.Always else PublishMode.Never

            github {
                enabled = true
                owner = if (isDevelopment) "innofyflightechodevelopment" else "innofyflightecho"
                //owner = "innofyflightechodevelopment"
                repo = "FlightEcho"

                //token = System.getenv("GITHUB_TOKEN")

                channel = ReleaseChannel.Latest
                releaseType = selectedReleaseType
            }
        }
    }
}

val printPackageInfo = tasks.register("printPackageInfo") {
    group = "build"
    description = "Print build package info."

    outputs.upToDateWhen { false }

    doLast {
        logger.lifecycle(
            """
            =======================================================
            🚀 FLIGHTECHO V5 DERLEME BİLGİLERİ
            -------------------------------------------------------
            📦 Paket Versiyonu : $finalPackageVersion
            🛠️  Çalışma Ortamı  : ${if (isDevelopment) "DEVELOPMENT" else "PRODUCTION"}
            🏷️  Release Türü    : $selectedReleaseType
            🌐 Yayın Durumu    : ${if (shouldPublish) "PUBLISH" else "LOCAL"}
            =======================================================
            """.trimIndent()
        )
    }
}

val incrementBuildNumber = tasks.register("incrementBuildNumber") {
    group = "build"
    description = "Increments the application build number."

    val buildNumberFile = rootProject.file("build-number.txt")

    doLast {
        val number = if (buildNumberFile.exists()) {
            buildNumberFile.readText().trim().toInt() + 1
        } else {
            1
        }

        buildNumberFile.writeText(number.toString())

        logger.lifecycle("Build number: $number")
    }
}

tasks.matching { it.name.contains("createDistributable", ignoreCase = true) }.configureEach {
    dependsOn(printPackageInfo)
}

tasks.matching { it.name == "run" || it.name == "hotRun" }
    .configureEach { dependsOn(incrementBuildNumber) }

/*compose.desktop {
    application {
        mainClass = "com.innofy.flightecho.MainKt"

        buildTypes.release.proguard {
            configurationFiles.from(file("proguard-rules.pro"))
        }

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)

            modules(
                "jdk.unsupported"
            )

            /*jvmArgs += listOf(
                "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"
            )*/

            packageName = "com.innofy.flightecho"
            packageVersion = "1.0.0"
        }
    }
}*/
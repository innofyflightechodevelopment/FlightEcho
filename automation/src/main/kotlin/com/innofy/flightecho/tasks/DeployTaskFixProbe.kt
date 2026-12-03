package com.innofy.flightecho.tasks

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction

abstract class DeployTaskFixProbe : DefaultTask() {

    @get:Internal
    abstract val rootDirectory: DirectoryProperty

    init {
        group = "publishing"
        description = "Builds jar, packages with Nucleus, and uploads releases"

        // Nucleus paketleme öncesinde Uber JAR'ı otomatik derle
        dependsOn(":desktopApp:packageReleaseUberJarForCurrentOS")
    }

    @TaskAction
    fun run() {
        val rootDir = rootDirectory.get().asFile
        val isWindows = System.getProperty("os.name").lowercase().contains("win")

        println("==================================================")
        println("1. Masaüstü uygulaması (Uber JAR) başarıyla derlendi.")
        println("2. Nucleus ile kurulum ve güncelleme paketleri oluşturuluyor...")
        println("==================================================")

        val nucleusCommand = if (isWindows) listOf("cmd.exe", "/c", "nucleus", "build") else listOf("nucleus", "build")

        val nucleusProcess = ProcessBuilder(nucleusCommand)
            .directory(rootDir)
            .redirectErrorStream(true)
            .start()

        nucleusProcess.inputStream.bufferedReader().useLines { lines ->
            lines.forEach { println(it) }
        }

        if (nucleusProcess.waitFor() != 0) {
            throw GradleException("Nucleus paketleme hatası!")
        }

        println("==================================================")
        println("Nucleus paketleri başarıyla oluşturuldu!")
        println("==================================================")
    }
}

package com.innofy.flightecho.utils

import androidx.compose.material3.SnackbarResult
import dev.nucleusframework.updater.NucleusUpdater
import dev.nucleusframework.updater.UpdateInfo
import dev.nucleusframework.updater.UpdateResult
import dev.nucleusframework.updater.provider.PrivateGitHubProvider
import flightecho.shared.generated.resources.Res
import flightecho.shared.generated.resources.update_available
import flightecho.shared.generated.resources.update_download_button
import flightecho.shared.generated.resources.update_download_error
import flightecho.shared.generated.resources.update_error
import flightecho.shared.generated.resources.update_not_available
import org.jetbrains.compose.resources.getString
import java.io.File

object UpdaterManager {
    private val updater = NucleusUpdater {
        provider = PrivateGitHubProvider(
            owner = "innofyflightechodevelopment",
            repo = "FlightEcho",
            token = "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"
        )
        allowPrerelease = true
        //currentVersion = getPlatform().version
        //simulation = UpdateSimulation(UpdateSimulation.Scenario.UPDATE_AVAILABLE)
    }

    suspend fun checkForUpdates(autoCheck: Boolean = false) {
        when (val result = updater.checkForUpdates()) {
            is UpdateResult.Available -> {
                if (SnackbarManager.showSnackbarIndefinite(
                        message = getString(Res.string.update_available),
                        actionLabel = getString(Res.string.update_download_button),
                        withDismissAction = true
                    ) == SnackbarResult.ActionPerformed
                ) {
                    downloadAndInstall(result.info)
                }
            }

            is UpdateResult.NotAvailable -> {
                if (!autoCheck) {
                    SnackbarManager.showSnackbarIndefinite(
                        message = getString(Res.string.update_not_available),
                        withDismissAction = true
                    )
                }
            }

            is UpdateResult.Error -> {
                if (!autoCheck) {
                    SnackbarManager.showSnackbarIndefinite(
                        message = getString(Res.string.update_error) + " ${result.exception.cause}",
                        withDismissAction = true
                    )
                }
            }
        }
    }

    suspend fun downloadAndInstall(info: UpdateInfo) {
        try {
            var installer: File? = null
            updater.downloadUpdate(info).collect { progress ->
                println("Downloading... %${progress.percent.toInt()}")
                progress.file?.let { installer = it }
            }

            installer?.let(updater::installAndRestart)
        } catch (_: Exception) {
            SnackbarManager.showSnackbarIndefinite(
                message = getString(Res.string.update_download_error),
                withDismissAction = true
            )
        }
    }
}
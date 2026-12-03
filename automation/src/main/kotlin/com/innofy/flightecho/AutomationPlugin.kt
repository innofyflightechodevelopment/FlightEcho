package com.innofy.flightecho

import com.innofy.flightecho.tasks.DeployTask
import org.gradle.api.Action
import org.gradle.api.Plugin
import org.gradle.api.Project

class AutomationPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.tasks.register("deployApp", DeployTask::class.java, Action {
            rootDirectory.set(target.layout.projectDirectory)
        })
    }
}

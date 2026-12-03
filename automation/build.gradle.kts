plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
}

gradlePlugin {
    plugins {
        create("automation") {
            id = "com.innofy.flightecho.automation"
            implementationClass = "com.innofy.flightecho.AutomationPlugin"
        }
    }
}

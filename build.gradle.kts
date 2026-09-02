import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.intellij.platform")
    id("org.jetbrains.changelog")
}

dependencies {
    implementation("org.xerial:sqlite-jdbc:3.50.3.0")
    testImplementation("junit:junit:4.13.2")

    // IntelliJ Platform Gradle Plugin Dependencies Extension - read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin-dependencies-extension.html
    intellijPlatform {
        val localIdePath = providers.gradleProperty("localIdePath").orNull
            ?: error("Set localIdePath in your user Gradle properties to a local IntelliJ IDEA installation.")
        local(localIdePath)
        testFramework(TestFrameworkType.Platform)
    }
}

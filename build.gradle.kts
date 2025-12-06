plugins {
    application
    id("org.openjfx.javafxplugin") version "0.0.14"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.openjfx:javafx-controls:23")
    implementation("org.openjfx:javafx-fxml:23")
    runtimeOnly("org.openjfx:javafx-controls:23:win")
    runtimeOnly("org.openjfx:javafx-fxml:23:win")
    runtimeOnly("org.openjfx:javafx-controls:23:mac")
    runtimeOnly("org.openjfx:javafx-fxml:23:mac")
    runtimeOnly("org.openjfx:javafx-controls:23:linux")
    runtimeOnly("org.openjfx:javafx-fxml:23:linux")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

application {
    mainClass.set("App") 
}

javafx {
    version = "23"
    modules = listOf("javafx.controls", "javafx.fxml", "javafx.media")
}

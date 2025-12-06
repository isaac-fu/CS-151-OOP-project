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
    implementation("org.openjfx:javafx-media:23")
    runtimeOnly("org.openjfx:javafx-controls:23:win")
    runtimeOnly("org.openjfx:javafx-fxml:23:win")
    runtimeOnly("org.openjfx:javafx-media:23:win")
    runtimeOnly("org.openjfx:javafx-controls:23:mac")
    runtimeOnly("org.openjfx:javafx-fxml:23:mac")
    runtimeOnly("org.openjfx:javafx-media:23:mac")
    runtimeOnly("org.openjfx:javafx-controls:23:linux")
    runtimeOnly("org.openjfx:javafx-fxml:23:linux")
    runtimeOnly("org.openjfx:javafx-media:23:linux")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")

    testImplementation(platform("org.junit:junit-bom:5.10.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

application {
    mainClass.set("main.App") 
}

javafx {
    version = "23"
    modules = listOf("javafx.controls", "javafx.fxml", "javafx.media")
}

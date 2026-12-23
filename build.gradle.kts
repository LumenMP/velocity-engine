plugins {
    java
    id("com.gradleup.shadow") version "9.3.0"
}

repositories {
    mavenCentral()
    mavenLocal()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
}

dependencies {
    implementation("dev.lumenmp.java-client:java-client:0.0.1")

    implementation("dev.kurai.i18n4j:i18n4j:0.0.6")
    implementation("dev.kurai.i18n4j:extra-adventure:0.0.6")
    implementation("dev.kurai.i18n4j:extra-crowdin:0.0.6")

    implementation("com.github.crowdin:crowdin-api-client-java:1.36.0")

    compileOnly("com.velocitypowered:velocity-api:4.4.2-SNAPSHOT")
    annotationProcessor("com.velocitypowered:velocity-api:4.4.2-SNAPSHOT")
}

tasks {
    build {
        dependsOn(shadowJar)
    }

    shadowJar {
        archiveClassifier = ""
    }
}

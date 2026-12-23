plugins {
    java
    id("com.gradleup.shadow") version "9.3.0"
}

repositories {
    mavenCentral()
    mavenLocal()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    implementation("dev.lumenmp.java-client:java-client:0.0.1")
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

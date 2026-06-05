plugins {
    id("com.gradleup.shadow")
}

dependencies {
    implementation(project(":servermaintenance-common"))
    compileOnly("com.velocitypowered:velocity-api:3.4.0")
    annotationProcessor("com.velocitypowered:velocity-api:3.4.0")
}

tasks {
    shadowJar {
        archiveBaseName.set("ServerMaintenancePro-Velocity")
        archiveVersion.set("")
        archiveClassifier.set("")
        dependencies {
            exclude(dependency("net.kyori:.*:.*"))
        }
        relocate("com.google.gson", "com.imipscanning.servermaintenance.libs.gson")
        relocate("org.yaml.snakeyaml", "com.imipscanning.servermaintenance.libs.snakeyaml")
    }

    build {
        dependsOn(shadowJar)
    }
}

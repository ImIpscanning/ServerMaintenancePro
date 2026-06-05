plugins {
    id("com.gradleup.shadow")
}

dependencies {
    implementation(project(":servermaintenance-common"))
    compileOnly("io.papermc.paper:paper-api:1.20.6-R0.1-SNAPSHOT")
}

tasks {
    processResources {
        filesMatching("plugin.yml") {
            expand("version" to project.version)
        }
    }

    shadowJar {
        archiveBaseName.set("ServerMaintenancePro-Paper")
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

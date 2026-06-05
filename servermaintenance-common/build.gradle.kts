plugins {
    `java-library`
}

dependencies {
    api("net.kyori:adventure-api:4.24.0")
    api("net.kyori:adventure-text-minimessage:4.24.0")
    api("net.kyori:adventure-text-serializer-legacy:4.24.0")

    implementation("com.google.code.gson:gson:2.11.0")
    implementation("org.yaml:snakeyaml:2.2")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testImplementation("org.assertj:assertj-core:3.27.3")
}

plugins {
    `java-library`
}

dependencies {
    api(project(":sse-update-core"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

plugins {
    `java-library`
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    api(project(":sse-update-core"))
    api(project(":sse-update-transport-local"))
    api(project(":sse-update-spring-boot-autoconfigure"))
    api("org.springframework.boot:spring-boot-starter-webmvc")
}

plugins {
    java
    id("org.springframework.boot")
}

description = "Task application demonstrating the SSE Update starter"

dependencies {
    implementation(project(":sse-update-spring-boot-starter"))
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly(project(":sse-update-transport-jdbc"))
    runtimeOnly(project(":sse-update-transport-jms"))
    runtimeOnly("org.springframework.boot:spring-boot-starter-artemis")

    developmentOnly("org.springframework.boot:spring-boot-devtools")
    developmentOnly("org.springframework.boot:spring-boot-docker-compose")
    runtimeOnly("org.postgresql:postgresql")

    testRuntimeOnly("com.h2database:h2")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

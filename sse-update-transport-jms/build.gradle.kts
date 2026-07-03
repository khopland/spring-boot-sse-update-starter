plugins {
    `java-library`
}

dependencies {
    api(project(":sse-update-core"))
    implementation("org.springframework:spring-jms")
    implementation("org.springframework.boot:spring-boot-autoconfigure")
    implementation("tools.jackson.core:jackson-databind")

    compileOnly("jakarta.jms:jakarta.jms-api")

    annotationProcessor("org.springframework.boot:spring-boot-autoconfigure-processor")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-artemis")
    testImplementation("org.springframework.boot:spring-boot-starter-artemis-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation(project(":sse-update-spring-boot-autoconfigure"))
    testImplementation(project(":sse-update-transport-local"))
    testImplementation("org.apache.activemq:artemis-jakarta-server")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
rootProject.name = "sse-update"

include(
    "sse-update-core",
    "sse-update-transport-local",
    "sse-update-spring-boot-autoconfigure",
    "sse-update-spring-boot-starter",
    "sse-update-transport-jdbc",
    "sse-update-transport-jms",
    "sse-update-sample",
)

project(":sse-update-sample").projectDir = file("examples/sse-update-sample")

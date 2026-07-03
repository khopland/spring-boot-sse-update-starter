import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.external.javadoc.StandardJavadocDocletOptions

plugins {
    id("org.springframework.boot") version "4.1.0" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
}

group = "com.github.khopland"
version = "0.1.0-SNAPSHOT"

allprojects {
    repositories {
        mavenCentral()
    }
}

subprojects {
    group = rootProject.group
    version = rootProject.version

    apply(plugin = "io.spring.dependency-management")

    extensions.configure<DependencyManagementExtension> {
        imports {
            mavenBom("org.springframework.boot:spring-boot-dependencies:4.1.0")
        }
    }

    plugins.withId("java") {
        extensions.configure<JavaPluginExtension> {
            toolchain {
                languageVersion = JavaLanguageVersion.of(21)
            }
        }
    }

    plugins.withId("java-library") {
        extensions.configure<JavaPluginExtension> {
            withSourcesJar()
            withJavadocJar()
        }

        apply(plugin = "maven-publish")
        extensions.configure<PublishingExtension> {
            publications {
                create<MavenPublication>("mavenJava") {
                    from(components["java"])
                    pom {
                        name.set(project.name)
                        description.set(project.provider { project.description ?: project.name })
                        url.set("https://github.com/khopland/spring-boot-sse-update-starter")
                        licenses {
                            license {
                                name.set("The Apache License, Version 2.0")
                                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                                distribution.set("repo")
                            }
                        }
                        developers {
                            developer {
                                id.set("khopland")
                                name.set("Kristoffer Hopland")
                            }
                        }
                        scm {
                            connection.set("scm:git:https://github.com/khopland/spring-boot-sse-update-starter.git")
                            developerConnection.set("scm:git:ssh://git@github.com/khopland/spring-boot-sse-update-starter.git")
                            url.set("https://github.com/khopland/spring-boot-sse-update-starter")
                        }
                    }
                }
            }
        }
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    tasks.withType<Javadoc>().configureEach {
        (options as StandardJavadocDocletOptions).addBooleanOption("Xdoclint:all,-missing", true)
    }
}

project(":sse-update-core").description = "Transport-neutral SSE update API"
project(":sse-update-transport-local").description = "In-process transport for SSE updates"
project(":sse-update-spring-boot-autoconfigure").description = "Spring Boot auto-configuration for SSE updates"
project(":sse-update-spring-boot-starter").description = "Spring Boot starter for SSE updates"
project(":sse-update-transport-jdbc").description = "JDBC event-log transport for SSE updates"
project(":sse-update-transport-jms").description = "JMS topic transport for SSE updates"

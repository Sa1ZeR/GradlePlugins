plugins {
    `java-gradle-plugin`
    kotlin("jvm") version "2.2.21"
    id("maven-publish")
}

val jitpackVersion = providers.gradleProperty("jitpackVersion")
group = if (jitpackVersion.isPresent) "com.github.Sa1ZeR.GradlePlugins" else "com.sa1zer.gradleplugins"
version = jitpackVersion.getOrElse("1.1.0")

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.liquibase.core)
    implementation(libs.postgresql)
    implementation(libs.testcontainers)
    implementation(libs.testcontainers.postgresql)
    implementation(libs.jooq)
    implementation(libs.jooq.meta)
    implementation(libs.jooq.codegen)

    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(17)
}

gradlePlugin {
    plugins {
        create("jooqgenerator") {
            id = "com.sa1zer.gradleplugins.jooqgenerator"
            implementationClass = "com.sa1zer.gradleplugins.jooqgenerator.JooqGeneratorPlugin"
        }
    }
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        withType<MavenPublication>().configureEach {
            pom {
                name.set("GradlePlugins")
                description.set("Jooq models generator")
                url.set("https://github.com/Sa1ZeR/GradlePlugins")
                licenses {
                    license {
                        name.set("The Apache License, Version 2.0")
                        url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
                developers {
                    developer {
                        id.set("Sa1ZeR")
                        name.set("Sergey")
                    }
                }
            }
        }
    }
}

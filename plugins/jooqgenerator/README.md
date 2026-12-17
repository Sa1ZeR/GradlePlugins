# PostgreSQL jOOQ generator

The plugin applies Liquibase migrations to an isolated PostgreSQL container and generates Java sources with jOOQ.
Docker is required when the generation task runs. Resolving the plugin needs no database.

## Install from JitPack

In `settings.gradle.kts`, merge the following into the existing `pluginManagement` block.
The JitPack build publishes a single implementation JAR under the repository coordinates.
Use `useModule` so Gradle resolves the plugin ID directly to the implementation JAR.

```kotlin
pluginManagement {
    resolutionStrategy.eachPlugin {
        if (requested.id.id == "com.sa1zer.gradleplugins.jooqgenerator") {
            useModule("com.github.Sa1ZeR:GradlePlugins:${requested.version}")
        }
    }
    repositories {
        exclusiveContent {
            forRepository { maven("https://jitpack.io") }
            filter { includeModule("com.github.Sa1ZeR", "GradlePlugins") }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
```

In the consuming module's `build.gradle.kts`, apply the plugin and configure the changelog.
The application needs jOOQ on its own compile classpath, for example through Spring Boot's jOOQ starter.

```kotlin
plugins {
    java
    id("com.sa1zer.gradleplugins.jooqgenerator") version "1114fb8f94"
}

jooqGenerator {
    changeLogPath = "src/main/resources/db/changelog/db.changelog-master.xml"
    postgresImage = "postgres:18-alpine"
    inputSchema = "public"
    outputSchema = "public"
    modelsPackage = "com.example.jooq"
}
```

The example pins a published commit. You can also use a published Git tag.
The default image is `postgres:17-alpine`. Keep included changelogs below the master file's directory.
Gradle tracks that directory and the image name as inputs. Java, Kotlin and KAPT tasks depend on
`generateModels`. Run `./gradlew regenerateModels` for a clean regeneration.
The generated sources live in `build/generated-src/jooq/main`.

## Publishing

JitPack runs the installation command in the root `jitpack.yml` for a Git tag or commit.
The build publishes the implementation once, using the requested version including any leading `v`.
To test the same publication locally without modifying your usual Maven cache, run the following from the repository root.

```sh
./gradlew :plugins:jooqgenerator:publishPluginMavenPublicationToMavenLocal \
    -PjitpackVersion=1114fb8f94 -Dmaven.repo.local="$PWD/build/test-repository"
```

For standard Maven Local development, use `./gradlew :plugins:jooqgenerator:publishToMavenLocal`
without the JitPack property. This also installs the Gradle marker for local version `1.1.0`.

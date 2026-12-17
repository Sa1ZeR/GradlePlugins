package com.sa1zer.gradleplugins.jooqgenerator

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.*

abstract class GenerateModelsTask : DefaultTask() {
    @get:Input abstract val postgresImage: Property<String>
    @get:Input abstract val inputSchema: Property<String>
    @get:Input abstract val outputSchema: Property<String>
    @get:Input abstract val modelsPackage: Property<String>

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val changeLogPath: RegularFileProperty

    @get:OutputDirectory abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        logger.lifecycle("Generating jOOQ models with {}", postgresImage.get())
        JooqGenerator(
            postgresImage = postgresImage.get(),
            changeLogPath = changeLogPath.get().asFile.absolutePath,
            inputSchema = inputSchema.get(),
            outputSchema = outputSchema.get(),
            modelsPackage = modelsPackage.get(),
            outputDir = outputDir.get().asFile.toPath(),
        ).run()
    }
}

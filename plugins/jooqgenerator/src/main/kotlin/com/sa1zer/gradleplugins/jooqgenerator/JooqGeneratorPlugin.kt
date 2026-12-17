package com.sa1zer.gradleplugins.jooqgenerator

import com.sa1zer.gradleplugins.jooqgenerator.JooqConstant.JOOQ_GENERATE_TASK_NAME
import com.sa1zer.gradleplugins.jooqgenerator.JooqConstant.JOOQ_PLUGIN_NAME
import com.sa1zer.gradleplugins.jooqgenerator.JooqConstant.JOOQ_REGENERATE_TASK_NAME
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.Delete
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.SourceSetContainer

class JooqGeneratorPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.create(JOOQ_PLUGIN_NAME, JooqGeneratorExtension::class.java)
        val changelog = project.layout.projectDirectory.file(project.provider { extension.changeLogPath })
        val output = project.layout.buildDirectory.dir("generated-src/jooq/main")
        val generate = project.tasks.register(JOOQ_GENERATE_TASK_NAME, GenerateModelsTask::class.java) {
            it.group = JOOQ_PLUGIN_NAME
            it.postgresImage.set(project.provider { extension.postgresImage })
            it.changeLogPath.set(changelog)
            it.inputSchema.set(project.provider { extension.inputSchema })
            it.outputSchema.set(project.provider { extension.outputSchema })
            it.modelsPackage.set(project.provider { extension.modelsPackage })
            it.outputDir.set(output)
            // Include nested Liquibase migrations in the up-to-date check.
            it.inputs.dir(changelog.map { file -> file.asFile.parentFile })
                .withPathSensitivity(PathSensitivity.RELATIVE)
        }
        project.tasks.register(JOOQ_REGENERATE_TASK_NAME, Delete::class.java) {
            it.group = JOOQ_PLUGIN_NAME
            it.delete(output)
            it.finalizedBy(generate)
        }
        project.pluginManager.withPlugin("java") {
            project.extensions.getByType(SourceSetContainer::class.java).named("main") {
                it.java.srcDir(generate.flatMap { task -> task.outputDir })
            }
        }
        project.tasks.matching {
            it.name in setOf("compileKotlin", "compileJava") || it.name.startsWith("kapt")
        }.configureEach { it.dependsOn(generate) }
    }
}

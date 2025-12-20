import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.kotlinxSerialization)
}

kotlin {
    jvm()

    js {
        browser {
            commonWebpackConfig {
                outputFileName = "app.js"
            }
        }
        binaries.executable()
    }
    
    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
        }
        jsMain.dependencies {
            implementation(compose.html.core)
        }
    }
}


compose.desktop {
    application {
        mainClass = "com.example.demo.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.example.demo"
            packageVersion = "1.0.0"
        }
    }
}

abstract class BundleWebTask : DefaultTask() {
    @get:InputFile
    abstract val jsFile: RegularFileProperty

    @get:InputFile
    @get:Optional
    abstract val cssFile: RegularFileProperty

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @TaskAction
    fun bundle() {
        val js = jsFile.get().asFile
        if (!js.exists()) {
            throw GradleException("JavaScript file not found: ${js.absolutePath}")
        }

        val jsContent = js.readText()
        val cssContent = if (cssFile.isPresent && cssFile.get().asFile.exists()) {
            cssFile.get().asFile.readText()
        } else {
            ""
        }

        outputFile.get().asFile.writeText("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Vote Tabulator</title>
                <style>
                    $cssContent
                </style>
            </head>
            <body>
                <div id="root"></div>
                <script>
                    $jsContent
                </script>
            </body>
            </html>
        """.trimIndent())

        println("✓ Standalone HTML created at: ${outputFile.get().asFile.absolutePath}")
    }
}

tasks.register<BundleWebTask>("bundleWeb") {
    dependsOn("jsBrowserDistribution")
    jsFile.set(layout.buildDirectory.file("dist/js/productionExecutable/app.js"))
    cssFile.set(file("src/webMain/resources/styles.css"))
    outputFile.set(layout.buildDirectory.file("standalone.html"))
}

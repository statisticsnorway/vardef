plugins {
    alias(libs.plugins.jvm)
    alias(libs.plugins.allopen)
    alias(libs.plugins.ksp)
    alias(libs.plugins.micronaut.application)
    alias(libs.plugins.micronaut.test.resources)
    alias(libs.plugins.micronaut.aot)
    alias(libs.plugins.shadow)
    alias(libs.plugins.ktlint)
    id("jacoco")
}

version = "0.4.15"
group = "no.ssb.metadata.vardef"

val kotlinVersion: String = libs.versions.kotlin.toString()
repositories {
    mavenCentral()
}

dependencies {
    ksp(libs.micronaut.data.document.processor)
    ksp(libs.micronaut.http.validation)
    ksp(libs.micronaut.openapi)
    ksp(libs.micronaut.serde.processor)
    ksp(libs.micronaut.validation.processor)
    kspTest(libs.micronaut.validation.processor)
    implementation(libs.jackson.module.kotlin)
    implementation(libs.micronaut.mongo.reactive)
    implementation(libs.micronaut.cache.caffeine)
    implementation(libs.micronaut.data.mongodb)
    implementation(libs.micronaut.http.client)
    implementation(libs.micronaut.management)
    implementation(libs.micronaut.micrometer.registry.prometheus)
    implementation(libs.micronaut.problem.json)
    implementation(libs.micronaut.retry)
    implementation(libs.micronaut.serde.jackson)
    implementation(libs.micronaut.jackson.xml)
    implementation(libs.kotlin.reflect)
    implementation(libs.kotlin.stdlib.jdk8)
    implementation(libs.kotlinx.coroutines.reactor)
    implementation(libs.nanoid)
    implementation(libs.micronaut.security.jwt)
    implementation(libs.reactor)
    implementation(libs.logstash.logback.encoder)
    implementation(libs.logback.classic)
    implementation(libs.mongock.standalone)
    implementation(libs.mongock.mongodb.reactive.driver)
    compileOnly(libs.micronaut.openapi.annotations)
    runtimeOnly(libs.jackson.module.kotlin)
    runtimeOnly(libs.snakeyaml)
    testImplementation(libs.assertj.core)
    testImplementation(libs.micronaut.test.rest.assured)
    testImplementation(libs.mockk)
    testImplementation(libs.junit.jupiter.params)
    testImplementation(libs.json)
    testImplementation(libs.logback.classic)
    aotPlugins(platform(libs.micronaut.platform))

    constraints {
        implementation("io.netty:netty-bom:4.2.21.Final")
        implementation("org.codehaus.plexus:plexus-utils:4.2.0")
        implementation("org.apache.commons:commons-lang3:3.22.0")
        implementation("commons-codec:commons-codec:1.23.0")
        implementation("com.google.code.gson:gson:2.15.0")
        implementation("org.apache.maven:maven-artifact:3.10.2")
        // Fix CVE-2026-54512 and related CVEs (HIGH severity) in jackson-databind 3.x
        implementation("tools.jackson.core:jackson-databind:3.3.0")
    }
}

application {
    mainClass = "no.ssb.metadata.vardef.ApplicationKt"
}
kotlin {
    jvmToolchain(25)
    // See https://youtrack.jetbrains.com/issue/KT-73255
    compilerOptions.freeCompilerArgs.add("-Xannotation-default-target=param-property")
}

ksp {
    arg("micronaut.openapi.project.dir", projectDir.toString())
    arg("micronaut.openapi.property.naming.strategy", "SNAKE_CASE")
    arg("micronaut.openapi.groups.public.packages", "no.ssb.metadata.vardef.controllers.publicapi")
    arg("micronaut.openapi.groups.public.filename", "variable-definitions-public")
    arg("micronaut.openapi.groups.public.primary", "true")
    arg("micronaut.openapi.groups.internal.packages", "no.ssb.metadata.vardef.controllers.internalapi")
    arg("micronaut.openapi.groups.internal.filename", "variable-definitions-internal")
    arg(
        "micronaut.openapi.views.spec",
        """
        mapping.path=/docs/openapi/variable-definitions/,
        swagger-ui.enabled=true,
        swagger-ui.js.url=/docs/swagger/variable-definitions/res/,
        swagger-ui.tagsSorter=Function=(a => a),
""",
    )
}

graalvmNative.toolchainDetection = false
micronaut {
    runtime("netty")
    testRuntime("junit5")
    importMicronautPlatform.set(true)
    processing {
        incremental(true)
        annotations("no.ssb.metadata.vardef.*")
    }
    aot {
        // Please review carefully the optimizations enabled below
        // Check https://micronaut-projects.github.io/micronaut-aot/latest/guide/ for more details
        optimizeServiceLoading = false
        convertYamlToJava = false
        precomputeOperations = true
        cacheEnvironment = true
        optimizeClassLoading = true
        deduceEnvironment = true
        optimizeNetty = true
        replaceLogbackXml = true
    }
}

tasks.withType<Jar> {
    manifest {
        attributes["Main-Class"] = "no.ssb.metadata.vardef.ApplicationKt"
    }

    // To avoid the duplicate handling strategy error
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    // To add all the dependencies otherwise a "NoClassDefFoundError" error
    from(sourceSets.main.get().output)

    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath
            .get()
            .filter { it.name.endsWith("jar") }
            .map { zipTree(it) }
    })
}

tasks.withType<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar> {
    isZip64 = true
}

tasks.withType<Test> {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed", "standardOut", "standardError")
    }
    finalizedBy(tasks.jacocoTestReport) // report is always generated after tests run
}

tasks.withType<JacocoReport> {
    dependsOn(tasks.withType<Test>())
    reports {
        xml.required = true
    }
}

val versionFile = file("build.gradle.kts")

fun bumpVersion(type: String) {
    val versionRegex = """version\s*=\s*"(\d+)\.(\d+)\.(\d+)"""".toRegex()
    val content = versionFile.readText()

    val updatedContent =
        versionRegex.replace(content) { matchResult ->
            val (major, minor, patch) = matchResult.destructured
            val newVersion =
                when (type) {
                    "major" -> "${major.toInt() + 1}.0.0"
                    "minor" -> "$major.${minor.toInt() + 1}.0"
                    "patch" -> "$major.$minor.${patch.toInt() + 1}"
                    else -> throw IllegalArgumentException("Invalid version type: $type")
                }
            """version = "$newVersion""""
        }

    versionFile.writeText(updatedContent)
    println("Successfully updated version")
}

tasks.register("versionMajor") {
    group = "versioning"
    description = "Bump the major version"
    doLast {
        bumpVersion("major")
    }
}

tasks.register("versionMinor") {
    group = "versioning"
    description = "Bump the minor version"
    doLast {
        bumpVersion("minor")
    }
}

tasks.register("versionPatch") {
    group = "versioning"
    description = "Bump the patch version"
    doLast {
        bumpVersion("patch")
    }
}

tasks.register<Copy>("copyInternalOpenApiSpec") {
    from(layout.buildDirectory.file("generated/ksp/main/resources/META-INF/swagger/variable-definitions-internal.yml"))
    into(layout.projectDirectory.dir("openapi"))
}

tasks.register<Copy>("copyPublicOpenApiSpec") {
    from(layout.buildDirectory.file("generated/ksp/main/resources/META-INF/swagger/variable-definitions-public.yml"))
    into(layout.projectDirectory.dir("openapi"))
}

val setVersionProperty by tasks.register<ProcessResources>("setVersionProperty") {
    from(layout.projectDirectory.dir("src/main/resources")) {
        include("**/application.yml")
        filter {
            it.replace("{{APP_VERSION}}", version.toString())
        }
    }
    into(layout.buildDirectory.dir("resources/main"))
}

tasks.processResources { finalizedBy(setVersionProperty) }
tasks.classes { mustRunAfter(setVersionProperty) }

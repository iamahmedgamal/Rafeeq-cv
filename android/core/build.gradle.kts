plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
}
dependencies {
    api("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.2")
    implementation("net.sf.kxml:kxml2:2.3.0")
    testImplementation(kotlin("test"))
}
kotlin { jvmToolchain(11) }
tasks.test {
    useJUnitPlatform()
    // Frozen contracts folder (read only). Override with -PcontractsDir=/path
    val dir = (project.findProperty("contractsDir") as String?) ?: file("../../contracts").absolutePath
    systemProperty("contractsDir", dir)
    (project.findProperty("importerDir") as String?)?.let { systemProperty("importerDir", it) }
    (project.findProperty("labDir") as String?)?.let { systemProperty("labDir", it) }
    (project.findProperty("cvrenderBin") as String?)?.let { systemProperty("cvrenderBin", it) }
    testLogging { events("passed", "failed", "skipped"); showStandardStreams = false }
}

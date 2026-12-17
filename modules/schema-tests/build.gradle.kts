plugins {
    id("sollecitom.kotlin-test-support-conventions")
}

dependencies {
    testImplementation(libs.avro)
    testImplementation(libs.json.skema)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

val modules = rootProject.layout.projectDirectory.dir("modules")
tasks.test {
    inputs.files(modules.asFileTree.matching { include("*/*/src/main/resources/**/*.avsc", "*/*/src/main/resources/**/*.json") })
    systemProperty("catalogue.modules", modules.asFile.absolutePath)
}

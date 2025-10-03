plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

tasks.register("cleanAndBuild") {
    group = "build"
    description = "Limpia y reconstruye el proyecto"
    dependsOn("clean", "build")
}

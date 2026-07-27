
plugins {
    alias(libs.plugins.image.toolbox.library)
    alias(libs.plugins.image.toolbox.hilt)
    alias(libs.plugins.image.toolbox.compose)
}

android.namespace = "com.musabadru.hijeans.core.crash"

dependencies {
    implementation(projects.core.ui)
    implementation(projects.core.settings)
}
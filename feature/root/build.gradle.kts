
plugins {
    alias(libs.plugins.image.toolbox.library)
    alias(libs.plugins.image.toolbox.feature)
    alias(libs.plugins.image.toolbox.hilt)
    alias(libs.plugins.image.toolbox.compose)
}

android.namespace = "com.musabadru.hijeans.feature.root"

dependencies {
    implementation(projects.feature.today)
    implementation(projects.feature.chores)
    implementation(projects.feature.progress)
    implementation(projects.feature.settings)
    implementation(projects.core.data)
}

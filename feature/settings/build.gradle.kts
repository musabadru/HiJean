
plugins {
    alias(libs.plugins.image.toolbox.library)
    alias(libs.plugins.image.toolbox.feature)
    alias(libs.plugins.image.toolbox.hilt)
    alias(libs.plugins.image.toolbox.compose)
}

android.namespace = "com.musabadru.hijeans.feature.settings"

dependencies {
    implementation(libs.datastore.preferences.android)
    implementation(libs.datastore.core.android)
    implementation(libs.androidx.compose.ui.graphics)
}


plugins {
    alias(libs.plugins.image.toolbox.library)
    alias(libs.plugins.image.toolbox.hilt)
}

android.namespace = "com.musabadru.hijeans.core.data"

dependencies {
    implementation(libs.androidx.compose.ui.graphics)

    api(libs.datastore.preferences.android)
    api(libs.datastore.core.android)

    implementation(libs.moshi)
    implementation(libs.moshi.adapters)

    api(libs.androidx.documentfile)

    api(libs.room.runtime)
    api(libs.room.ktx)
    ksp(libs.room.compiler)

    api(libs.work.runtime)
    implementation(libs.hilt.work)
    ksp(libs.hilt.work.compiler)

    implementation(projects.core.domain)
    implementation(projects.core.resources)

    implementation(projects.core.settings)
    implementation(projects.core.di)
    api(projects.core.utils)
}

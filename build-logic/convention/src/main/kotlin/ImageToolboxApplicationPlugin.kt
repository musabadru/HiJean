
import com.android.build.api.dsl.ApplicationExtension
import com.musabadru.hijeans.configureCompose
import com.musabadru.hijeans.configureDetekt
import com.musabadru.hijeans.configureKotlinAndroid
import com.musabadru.hijeans.core
import com.musabadru.hijeans.crash
import com.musabadru.hijeans.data
import com.musabadru.hijeans.di
import com.musabadru.hijeans.domain
import com.musabadru.hijeans.implementation
import com.musabadru.hijeans.libs
import com.musabadru.hijeans.projects
import com.musabadru.hijeans.resources
import com.musabadru.hijeans.settings
import com.musabadru.hijeans.ui
import com.musabadru.hijeans.utils
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

@Suppress("UNUSED")
class ImageToolboxApplicationPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.android.application")
            apply(plugin = "kotlin-parcelize")
            apply(plugin = "org.jetbrains.kotlin.plugin.compose")
            apply(plugin = "io.gitlab.arturbosch.detekt")

            configureDetekt(extensions.getByType<DetektExtension>())

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(commonExtension = this)
                defaultConfig.targetSdk = libs.versions.androidTargetSdk.get().toIntOrNull()
            }

            dependencies {
                implementation(libs.androidxCore)
                implementation(projects.core.data)
                implementation(projects.core.ui)
                implementation(projects.core.domain)
                implementation(projects.core.resources)
                implementation(projects.core.settings)
                implementation(projects.core.di)
                implementation(projects.core.crash)
                implementation(projects.core.utils)
            }

            configureCompose(extensions.getByType<ApplicationExtension>())
        }
    }
}
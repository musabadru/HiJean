
import com.musabadru.hijeans.configureDetekt
import com.musabadru.hijeans.core
import com.musabadru.hijeans.crash
import com.musabadru.hijeans.data
import com.musabadru.hijeans.di
import com.musabadru.hijeans.domain
import com.musabadru.hijeans.implementation
import com.musabadru.hijeans.projects
import com.musabadru.hijeans.resources
import com.musabadru.hijeans.settings
import com.musabadru.hijeans.ui
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

@Suppress("UNUSED")
class ImageToolboxLibraryFeaturePlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            configureDetekt(extensions.getByType<DetektExtension>())
            dependencies {
                implementation(projects.core.data)
                implementation(projects.core.ui)
                implementation(projects.core.domain)
                implementation(projects.core.resources)
                implementation(projects.core.settings)
                implementation(projects.core.di)
                implementation(projects.core.crash)
            }
        }
    }
}
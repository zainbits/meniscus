pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "meniscus"
include(":meniscus")
include(":sample")

// The glass engine Cohesion (io.github.zainbits:cohesion) comes from Maven Central. With a Cohesion
// checkout next to this one (../cohesion) it is built from that source instead, to work on both
// together. -Pcohesion.fromMaven=true turns that off; releases set it, so the published library is
// always built against the published engine.
val cohesionCheckout = file("../cohesion")
val cohesionFromMaven = providers.gradleProperty("cohesion.fromMaven").orNull == "true"
if (!cohesionFromMaven && cohesionCheckout.resolve("settings.gradle.kts").isFile) {
    includeBuild(cohesionCheckout) {
        dependencySubstitution {
            substitute(module("io.github.zainbits:cohesion")).using(project(":cohesion"))
        }
    }
}

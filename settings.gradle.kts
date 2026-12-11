pluginManagement {
    repositories {
        google()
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

rootProject.name = "ExpenseTracking"

include(
    ":app",
    ":core:design-system",
    ":feature:transaction",
    ":feature:category",
    ":feature:statistics",
    ":feature:budget",
    ":feature:data-management",
    ":feature:settings",
)

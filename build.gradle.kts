import org.gradle.api.artifacts.ProjectDependency

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.ksp) apply false
}

tasks.register<Exec>("validateContracts") {
    group = "verification"
    description = "Validates all JSON Schema contracts and their examples using Draft 2020-12 with format checks."

    val pythonExecutable = providers.gradleProperty("contractPythonExecutable").orElse("python3")
    commandLine(
        pythonExecutable.get(),
        "scripts/contracts/validate_contracts.py",
    )
}

val allowedProjectDependencies = mapOf(
    // Gradle creates these parent projects for nested module paths.
    ":core" to emptySet(),
    ":feature" to emptySet(),
    ":app" to setOf(
        ":core:design-system",
        ":feature:transaction",
        ":feature:category",
        ":feature:statistics",
        ":feature:budget",
        ":feature:data-management",
        ":feature:settings",
    ),
    ":core:design-system" to emptySet(),
    ":feature:transaction" to setOf(":core:design-system"),
    ":feature:category" to setOf(":core:design-system"),
    ":feature:statistics" to setOf(":core:design-system", ":feature:transaction"),
    ":feature:budget" to setOf(":core:design-system", ":feature:transaction"),
    ":feature:data-management" to setOf(
        ":core:design-system",
        ":feature:transaction",
        ":feature:category",
        ":feature:budget",
        ":feature:settings",
    ),
    ":feature:settings" to setOf(":core:design-system"),
)

tasks.register("verifyModuleBoundaries") {
    group = "verification"
    description = "Checks direct Gradle project dependencies against the approved module dependency matrix."

    doLast {
        val violations = mutableListOf<String>()

        subprojects.forEach { module ->
            val allowed = allowedProjectDependencies[module.path]
                ?: throw GradleException("No dependency policy registered for ${module.path}")

            val declared = mutableSetOf<String>()
            module.configurations.forEach { configuration ->
                configuration.dependencies
                    .withType(ProjectDependency::class.java)
                    .forEach { dependency ->
                        // AGP contributes an internal self-reference to some configurations.
                        // It is not an inter-module dependency and must not affect this check.
                        if (dependency.path != module.path) {
                            declared += dependency.path
                        }
                    }
            }

            (declared - allowed).sorted().forEach { dependency ->
                violations += "${module.path} must not depend on $dependency"
            }
        }

        if (violations.isNotEmpty()) {
            throw GradleException(
                "Module dependency boundary violations:\n" + violations.joinToString("\n")
            )
        }

        logger.lifecycle("Module dependency boundaries are consistent with the approved matrix.")
    }
}

tasks.register("checkArchitecture") {
    group = "verification"
    description = "Runs static contract validation and Gradle module dependency checks."
    dependsOn("validateContracts", "verifyModuleBoundaries")
}

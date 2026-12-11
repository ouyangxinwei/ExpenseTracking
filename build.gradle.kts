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

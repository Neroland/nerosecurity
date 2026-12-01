// Intentionally inert.
//
// This is NOT the root build script: settings.gradle.kts points Stonecutter's controller at
// stonecutter.gradle.kts, which holds all shared root configuration. Gradle never evaluates this file.
//
// It exists only so Dependabot's Gradle updater recognises the repository as a Gradle project
// (it aborts with "Repo must contain a build.gradle / build.gradle.kts file" without one).

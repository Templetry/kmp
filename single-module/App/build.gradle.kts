plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.androidKotlinMultiplatform) apply false
    alias(libs.plugins.composeHotReload) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
}

// tpl:if web
// The web build tooling that the Kotlin plugin installs asks for versions with
// known advisories, and no release of the parents allows the fixed ones. Drop
// each line once they do, then run kotlinUpgradeYarnLock and
// kotlinWasmUpgradeYarnLock.
val patchedNpm = mapOf(
    "ws" to "8.23.4",
    // Major upgrades, limited to the package that needs them.
    "**/mocha/diff" to "^8.0.3",
    "**/mocha/glob" to "^15.0.14",
    "**/mocha/minimatch" to "^11.0.8",
    "**/mocha/serialize-javascript" to "^7.1.3",
    "**/karma-webpack/minimatch" to "^11.0.8",
)

plugins.withType<org.jetbrains.kotlin.gradle.targets.js.yarn.YarnPlugin> {
    val yarn = the<org.jetbrains.kotlin.gradle.targets.js.yarn.YarnRootExtension>()
    patchedNpm.forEach { (path, version) -> yarn.resolution(path, version) }
}
plugins.withType<org.jetbrains.kotlin.gradle.targets.wasm.yarn.WasmYarnPlugin> {
    val yarn = the<org.jetbrains.kotlin.gradle.targets.wasm.yarn.WasmYarnRootExtension>()
    yarn.resolution("ws", patchedNpm.getValue("ws"))
}
// tpl:endif

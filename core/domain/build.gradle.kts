plugins {
    alias(libs.plugins.sleepguard.jvm.library)
}

dependencies {
    // The domain's only library: coroutines are part of the language's toolbox
    // (suspend, Flow), not a framework (domain-layer.md).
    api(libs.kotlinx.coroutines.core)

    testImplementation(projects.core.testing)
}

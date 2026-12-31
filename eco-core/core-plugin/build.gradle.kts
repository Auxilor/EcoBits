import wiki.ecohub.gradle.modules.EcoModulesExtension

apply(plugin = "wiki.ecohub.eco-modules")

group = "wiki.ecohub"
version = rootProject.version

dependencies {
    api(project(":eco-core:core-api"))

    compileOnly("io.papermc.paper:paper-api:1.21.8-R0.1-SNAPSHOT")
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1") {
        exclude("*", "*")
    }

    compileOnly(fileTree("../../lib") { include("*.jar") })

    testImplementation("org.junit.jupiter:junit-jupiter:6.1.3")
    testImplementation("io.mockk:mockk:1.14.12")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:6.1.3")
}

configure<EcoModulesExtension> {
    use("economy", "leaderboards")
}

configurations.testImplementation.get().extendsFrom(configurations.compileOnly.get())

tasks {
    test {
        useJUnitPlatform()
    }
}

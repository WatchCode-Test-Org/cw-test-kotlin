plugins {
    kotlin("jvm") version "2.2.0"
    application
}

repositories { mavenCentral() }

// Old versions on purpose: see expected-findings.json
dependencies {
    implementation("org.apache.logging.log4j:log4j-core:2.14.1")
    implementation("org.apache.commons:commons-text:1.9")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.9.8")
    implementation("commons-collections:commons-collections:3.2.1")
}

application { mainClass.set("qa.AppKt") }

dependencyLocking { lockAllConfigurations() }

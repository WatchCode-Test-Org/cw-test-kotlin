plugins { kotlin("jvm") version "2.2.20" }

repositories { mavenCentral() }

dependencies {
    implementation("com.aallam.openai:openai-client:4.0.1")
    implementation("com.anthropic:anthropic-java:2.10.0")
    implementation("dev.langchain4j:langchain4j-ollama:1.8.0")
}

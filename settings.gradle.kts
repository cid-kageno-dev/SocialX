pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral() } }
rootProject.name = "SocialXAI"
include(":app", ":core", ":ai", ":memory", ":contacts", ":chat", ":screencapture", ":ui")

rootProject.name = "atm-project"

include("atm-core")
include("common")
include("common-security")
include("atm-service")
include("auth-service")
include("routing-service")
include("bank-service")

pluginManagement {
    val dependencyManagement: String by settings
    val springframeworkBoot: String by settings

    plugins {
        id("io.spring.dependency-management") version dependencyManagement
        id("org.springframework.boot") version springframeworkBoot
    }
}

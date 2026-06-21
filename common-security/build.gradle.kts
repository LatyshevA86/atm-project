dependencies {
    implementation(project(":common"))

    implementation("ch.qos.logback:logback-classic")
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.security:spring-security-oauth2-jose")

    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
}

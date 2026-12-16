plugins {
    id("java")
    id("org.springframework.boot") version "4.1.1"
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web:4.1.1")
    implementation("org.springframework.boot:spring-boot-starter-actuator:4.1.1")
    implementation("org.springframework.boot:spring-boot-starter-jdbc:4.1.1")
    implementation("org.springframework.boot:spring-boot-starter-flyway:4.1.1")
    implementation("org.springframework.boot:spring-boot-starter-kafka:4.1.1")
    implementation("org.postgresql:postgresql:42.7.13")
    implementation("org.flywaydb:flyway-database-postgresql:12.4.0")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.1.0")
    implementation(project(":src:HW4:common"))

    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.springframework.boot:spring-boot-starter-test:4.1.1")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test:4.1.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.bootJar {
    archiveFileName.set("payments.jar")
}

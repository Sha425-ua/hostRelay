plugins {
    id("java")
    id("jacoco")
    id("info.solidsoft.pitest") version "1.19.0"
}

group = "com.hostRelay"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockito:mockito-junit-jupiter:5.25.0")
    testImplementation("org.assertj:assertj-core:3.27.7")
    mockitoAgent("org.mockito:mockito-core:5.25.0") {
        isTransitive = false
    }
}

jacoco {
    toolVersion = "0.8.12"
}

configurations {
    mockitoAgent
}

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
    jvmArgs("-javaagent:${mockitoAgent.asPath}")
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required = true
        html.required = true
    }
}

pitest {
    junit5PluginVersion = "1.2.3"
}
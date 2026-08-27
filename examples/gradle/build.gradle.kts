plugins {
	java
	id("org.springframework.boot") version "4.1.1"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "io.github.ibrahimbayramli"
version = "0.1.0-SNAPSHOT"

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(21))
	}
}

repositories {
	mavenLocal()
	mavenCentral()
}

dependencies {
	implementation("io.github.ibrahimbayramli:actuator-dashboard-spring-boot-starter:0.1.0-SNAPSHOT")
}

tasks.withType<Test> {
	useJUnitPlatform()
}

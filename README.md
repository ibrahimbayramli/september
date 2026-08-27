# actuator-dashboard-spring-boot-starter

Spring Boot starter that mounts a Thymeleaf Actuator / Micrometer dashboard on the **same port** as the host application.

This repository is a multi-module Maven project:

| Module | Role |
| --- | --- |
| `actuator-dashboard-spring-boot-starter` | Auto-configuration JAR (`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`) |
| `sample-app` | Host application that depends on the starter only |

Target stack: **Java 21+**, **Spring Boot 4.1.x**, Spring Web MVC, Thymeleaf, Actuator, Micrometer.

## Skeleton

The first commit contains the module layout, auto-configuration hook, and sample application entry point. Dashboard screens, metric catalog, and tests land in follow-up work.

## Local build

```bash
mvn -q verify
```

Do not push commits from this workspace unless explicitly requested.

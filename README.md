# Actuator Dashboard

Spring Boot starter that mounts a Thymeleaf Actuator / Micrometer dashboard on the **same port** as the host application.

**Maven Central coordinates**

```xml
<dependency>
	<groupId>io.github.ibrahimbayramli</groupId>
	<artifactId>actuator-dashboard-spring-boot-starter</artifactId>
	<version>0.1.0-SNAPSHOT</version>
</dependency>
```

Published artifacts: parent POM `actuator-dashboard` and the starter JAR. Example apps are **not** published.

Target stack: **Java 21+**, **Spring Boot 4.1.x**. Default UI: [http://localhost:8080/monitor](http://localhost:8080/monitor)

## Modules

| Path | Artifact | Maven Central |
| --- | --- | --- |
| `actuator-dashboard-spring-boot-starter` | `actuator-dashboard-spring-boot-starter` | yes |
| `examples/maven` | `actuator-dashboard-examples-maven` | no |
| `examples/gradle` | Gradle example | no |

## Maven example

```bash
mvn -q verify
mvn -pl examples/maven spring-boot:run
```

Then open `/monitor` and `/monitor/metrics`.

## Gradle example

```bash
mvn -q install -DskipTests
cd examples/gradle
./gradlew bootRun
```

```kotlin
repositories {
	mavenCentral()
}

dependencies {
	implementation("io.github.ibrahimbayramli:actuator-dashboard-spring-boot-starter:0.1.0")
}
```

## Configuration

```yaml
actuator:
  dashboard:
    enabled: true
    base-path: /monitor
    title: Acme Monitor
    logo-path: /actuator-dashboard/logo.png
    cache-admin-enabled: false
```

| Property | Default | Meaning |
| --- | --- | --- |
| `actuator.dashboard.enabled` | `true` | Set `false` to disable the UI completely |
| `actuator.dashboard.base-path` | `/monitor` | Path prefix on the host port |
| `actuator.dashboard.title` | `Actuator Dashboard` | Top-bar / document title |
| `actuator.dashboard.logo-path` | `/actuator-dashboard/logo.png` | Logo URL (starter static or host override) |
| `actuator.dashboard.cache-admin-enabled` | `false` | Optional localhost-only cache admin |

Static assets live under `/actuator-dashboard/**`. Templates load from the starter JAR (`classpath:/templates/actuator-dashboard/`).

Do **not** `spring.config.import` large data YAML files just to browse `/env`.

## Host Actuator settings

The starter does not change Actuator exposure. Suggested local defaults:

```yaml
management:
  endpoints:
    access:
      default: unrestricted
    web:
      exposure:
        include: health,info,metrics,env,configprops,beans,caches,mappings
  endpoint:
    loggers:
      enabled: false
    shutdown:
      enabled: false
    health:
      show-details: always
    env:
      show-values: never
```

Dangerous endpoints (`shutdown`, `heapdump`, `env` with `show-values: always`) stay a host responsibility. Do not expose the dashboard unauthenticated in production.

## Publish to Maven Central

Requires a Sonatype Central Portal account, a `~/.m2/settings.xml` server id `central`, and a GPG key.

1. Rename the GitHub repository to `actuator-dashboard` so SCM URLs match (this workspace remote is still `september`).
2. Drop `-SNAPSHOT` from the version.
3. Deploy:

```bash
mvn -Pcentral -pl actuator-dashboard-spring-boot-starter -am deploy
```

Examples are skipped (`maven.deploy.skip`).

## Screens

- **Endpoints** — discovery from `/actuator` `_links`.
- **Metrics** — name + unit only, live `type=search` filter. Detail pages add EN/TR copy, Safe/Caution/Danger bands, and formatted measurements.
- **Endpoint explorer** — structured tables for beans, health, env, configprops, caches, and more.

![Endpoint explorer](docs/screenshots/endpoints.png)
![Metrics list](docs/screenshots/metrics.png)
![Metric detail](docs/screenshots/metric-detail.png)

## Security notes

- Intended for **local / dev**. Production: authenticate both `/monitor/**` and `/actuator/**`.
- Cache admin (when enabled) is **localhost-only**.
- The starter never enables `shutdown` or heap dumps by itself.

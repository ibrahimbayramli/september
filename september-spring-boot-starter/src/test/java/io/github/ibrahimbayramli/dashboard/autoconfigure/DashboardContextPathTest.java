package io.github.ibrahimbayramli.dashboard.autoconfigure;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
		classes = DashboardTestApplication.class,
		webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
		properties = {
				"server.servlet.context-path=/app",
				"september.dashboard.base-path=/monitor",
				"management.endpoints.web.exposure.include=*"
		}
)
class DashboardContextPathTest {

	@LocalServerPort
	private int port;

	@Test
	void homeLinksPointToDashboardRoutes() {
		assertThat(get("/app/monitor"))
				.contains(
						"href=\"/app/monitor\"",
						"href=\"/app/monitor/view/beans\"",
						"href=\"/app/monitor/metrics\"",
						"href=\"/app/actuator\"",
						"src=\"/app/september/logo.png\"");
	}

	@Test
	void rendersRequestedEndpointWithWorkingChildLinks() {
		assertThat(get("/app/monitor/view/beans"))
				.contains("class=\"data-table ui-table\"")
				.doesNotContain("class=\"payload\"");
		assertThat(get("/app/monitor/view/metrics")).contains("href=\"/app/monitor/view/metrics/jvm.memory.used\"");
	}

	private String get(String path) {
		return RestClient.create()
				.get()
				.uri("http://127.0.0.1:" + port + path)
				.retrieve()
				.body(String.class);
	}
}

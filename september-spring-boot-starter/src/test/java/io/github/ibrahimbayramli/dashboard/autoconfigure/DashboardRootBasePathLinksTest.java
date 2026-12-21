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
				"september.dashboard.base-path=/",
				"management.endpoints.web.exposure.include=*"
		}
)
class DashboardRootBasePathLinksTest {

	@LocalServerPort
	private int port;

	@Test
	void homeLinksPointToDashboardRoutes() {
		assertThat(get("/"))
				.contains("href=\"/\"", "href=\"/view/beans\"", "href=\"/metrics\"")
				.doesNotContain("href=\"//");
	}

	@Test
	void rendersRequestedEndpointWithWorkingChildLinks() {
		assertThat(get("/view/beans"))
				.contains("class=\"data-table ui-table\"")
				.doesNotContain("class=\"payload\"");
		assertThat(get("/view/metrics")).contains("href=\"/view/metrics/jvm.memory.used\"");
	}

	private String get(String path) {
		return RestClient.create()
				.get()
				.uri("http://127.0.0.1:" + port + path)
				.retrieve()
				.body(String.class);
	}
}

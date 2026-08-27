package io.github.ibrahimbayramli.dashboard.autoconfigure;

import io.github.ibrahimbayramli.dashboard.web.DashboardController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
		classes = DashboardTestApplication.class,
		webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
		properties = {
				"actuator.dashboard.enabled=true",
				"actuator.dashboard.base-path=/monitor",
				"actuator.dashboard.title=Test Monitor",
				"management.endpoints.web.exposure.include=*",
				"management.endpoints.access.default=unrestricted"
		}
)
class DashboardAutoConfigurationSmokeTest {

	@Autowired
	private ApplicationContext context;

	@LocalServerPort
	private int port;

	@Test
	void registersDashboardAndServesUiOnHostPort() {
		assertThat(context.getBeansOfType(DashboardController.class)).hasSize(1);

		RestClient client = RestClient.create();
		ResponseEntity<String> home = client.get()
				.uri("http://127.0.0.1:" + port + "/monitor")
				.retrieve()
				.toEntity(String.class);

		assertThat(home.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(home.getBody()).contains("Test Monitor");
		assertThat(home.getBody()).contains("actuator-dashboard/logo.png");
		assertThat(home.getBody()).contains("Endpoint Explorer");

		ResponseEntity<String> metrics = client.get()
				.uri("http://127.0.0.1:" + port + "/monitor/metrics")
				.retrieve()
				.toEntity(String.class);
		assertThat(metrics.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(metrics.getBody()).contains("type=\"search\"");
		assertThat(metrics.getBody()).contains("jvm.memory.used");
		assertThat(metrics.getBody()).doesNotContain("Health bands");
	}
}

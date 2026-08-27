package io.github.ibrahimbayramli.dashboard.autoconfigure;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DashboardPropertiesTest {

	@Test
	void normalizesBasePath() {
		DashboardProperties properties = new DashboardProperties();
		properties.setBasePath("dashboard/");
		assertThat(properties.getBasePath()).isEqualTo("/dashboard");

		properties.setBasePath("");
		assertThat(properties.getBasePath()).isEqualTo("/monitor");
	}
}

package io.github.ibrahimbayramli.september.autoconfigure;

import io.github.ibrahimbayramli.september.web.DashboardController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
		classes = DashboardTestApplication.class,
		properties = "september.dashboard.enabled=false"
)
class DashboardAutoConfigurationDisabledTest {

	@Autowired
	private ApplicationContext context;

	@Test
	void doesNotRegisterDashboardWhenDisabled() {
		assertThat(context.getBeansOfType(DashboardController.class)).isEmpty();
		assertThat(context.getBeansOfType(DashboardAutoConfiguration.class)).isEmpty();
	}
}

package io.github.ibrahimbayramli.dashboard.autoconfigure;

import io.github.ibrahimbayramli.dashboard.web.DashboardHttpExchangesFilter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.web.exchanges.HttpExchangeRepository;
import org.springframework.boot.actuate.web.exchanges.InMemoryHttpExchangeRepository;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.servlet.actuate.web.exchanges.HttpExchangesFilter;
import org.springframework.boot.servlet.autoconfigure.actuate.web.exchanges.ServletHttpExchangesAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class DashboardHttpExchangesConditionsTest {

	private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(
					DashboardAutoConfiguration.class,
					ServletHttpExchangesAutoConfiguration.class))
			.withBean(MeterRegistry.class, SimpleMeterRegistry::new);

	@Test
	void registersNoFilterWhenRecordingDisabled() {
		contextRunner
				.withBean(HttpExchangeRepository.class, InMemoryHttpExchangeRepository::new)
				.withPropertyValues("management.httpexchanges.recording.enabled=false")
				.run(context -> {
					assertThat(context).doesNotHaveBean(DashboardHttpExchangesFilter.class);
					assertThat(context).doesNotHaveBean(HttpExchangesFilter.class);
				});
	}

	@Test
	void recordsHostCachePathWhenCacheAdminIsEnabledButNotRegistered() {
		contextRunner
				.withBean(HttpExchangeRepository.class, InMemoryHttpExchangeRepository::new)
				.withPropertyValues(
						"september.dashboard.base-path=/",
						"september.dashboard.cache-admin-enabled=true")
				.run(context -> {
					HttpExchangeRepository repository = context.getBean(HttpExchangeRepository.class);
					context.getBean(DashboardHttpExchangesFilter.class).doFilter(
							new MockHttpServletRequest("GET", "/cache"),
							new MockHttpServletResponse(),
							new MockFilterChain());
					assertThat(repository.findAll()).hasSize(1);
				});
	}

	@Test
	void excludesCachePathWhenCacheAdminIsRegistered() {
		contextRunner
				.withBean(HttpExchangeRepository.class, InMemoryHttpExchangeRepository::new)
				.withBean(CacheManager.class, CaffeineCacheManager::new)
				.withPropertyValues(
						"september.dashboard.base-path=/",
						"september.dashboard.cache-admin-enabled=true")
				.run(context -> {
					HttpExchangeRepository repository = context.getBean(HttpExchangeRepository.class);
					context.getBean(DashboardHttpExchangesFilter.class).doFilter(
							new MockHttpServletRequest("GET", "/cache"),
							new MockHttpServletResponse(),
							new MockFilterChain());
					assertThat(repository.findAll()).isEmpty();
				});
	}

	@Test
	void registersNoFilterWhenNoRepositoryBeanExists() {
		contextRunner
				.run(context -> {
					assertThat(context).doesNotHaveBean(DashboardHttpExchangesFilter.class);
					assertThat(context).doesNotHaveBean(HttpExchangesFilter.class);
				});
	}
}

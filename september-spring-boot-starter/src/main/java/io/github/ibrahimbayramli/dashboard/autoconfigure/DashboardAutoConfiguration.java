package io.github.ibrahimbayramli.dashboard.autoconfigure;

import io.github.ibrahimbayramli.dashboard.web.ActuatorBrowseService;
import io.github.ibrahimbayramli.dashboard.web.CacheAdminController;
import io.github.ibrahimbayramli.dashboard.web.CacheAdminService;
import io.github.ibrahimbayramli.dashboard.web.CacheAdminWebConfiguration;
import io.github.ibrahimbayramli.dashboard.web.DashboardController;
import io.github.ibrahimbayramli.dashboard.web.DashboardModelAdvice;
import io.github.ibrahimbayramli.dashboard.web.DashboardPaths;
import io.github.ibrahimbayramli.dashboard.web.LocalhostOnlyInterceptor;
import io.github.ibrahimbayramli.dashboard.web.PayloadUiMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.DispatcherServlet;
import org.thymeleaf.spring6.SpringTemplateEngine;
import com.fasterxml.jackson.databind.json.JsonMapper;

@AutoConfiguration(afterName = {
		"org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration",
		"org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration",
		"org.springframework.boot.thymeleaf.autoconfigure.ThymeleafAutoConfiguration",
		"org.springframework.boot.actuate.autoconfigure.endpoint.web.WebEndpointAutoConfiguration"
})
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass({DispatcherServlet.class, SpringTemplateEngine.class})
@ConditionalOnProperty(prefix = "september.dashboard", name = "enabled", matchIfMissing = true)
@EnableConfigurationProperties(DashboardProperties.class)
@Import({
		DashboardController.class,
		ActuatorBrowseService.class,
		PayloadUiMapper.class,
		DashboardModelAdvice.class
})
public class DashboardAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean
	DashboardPaths dashboardPaths(DashboardProperties properties, Environment environment) {
		return new DashboardPaths(properties, environment);
	}

	@Bean
	@ConditionalOnMissingBean(JsonMapper.class)
	JsonMapper dashboardJsonMapper() {
		return JsonMapper.builder().build();
	}

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(name = {
			"org.springframework.cache.CacheManager",
			"org.springframework.cache.caffeine.CaffeineCache"
	})
	@ConditionalOnBean(type = "org.springframework.cache.CacheManager")
	@ConditionalOnProperty(prefix = "september.dashboard", name = "cache-admin-enabled", havingValue = "true")
	@Import({
			CacheAdminController.class,
			CacheAdminService.class,
			LocalhostOnlyInterceptor.class,
			CacheAdminWebConfiguration.class
	})
	static class CacheAdminConfiguration {
	}
}

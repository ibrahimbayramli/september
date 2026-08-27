package io.github.ibrahimbayramli.dashboard.web;

import io.github.ibrahimbayramli.dashboard.autoconfigure.DashboardProperties;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

public class CacheAdminWebConfiguration implements WebMvcConfigurer {

	private final LocalhostOnlyInterceptor localhostOnlyInterceptor;
	private final DashboardProperties properties;

	public CacheAdminWebConfiguration(
			LocalhostOnlyInterceptor localhostOnlyInterceptor,
			DashboardProperties properties) {
		this.localhostOnlyInterceptor = localhostOnlyInterceptor;
		this.properties = properties;
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		String base = properties.getBasePath();
		registry.addInterceptor(localhostOnlyInterceptor)
				.addPathPatterns(base + "/cache", base + "/cache/**");
	}
}

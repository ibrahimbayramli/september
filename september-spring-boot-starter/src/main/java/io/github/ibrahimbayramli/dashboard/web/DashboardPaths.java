package io.github.ibrahimbayramli.dashboard.web;

import io.github.ibrahimbayramli.dashboard.autoconfigure.DashboardProperties;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

public class DashboardPaths {

	public static final String STATIC_PREFIX = "/september";

	private final DashboardProperties properties;
	private final Environment environment;

	public DashboardPaths(DashboardProperties properties, Environment environment) {
		this.properties = properties;
		this.environment = environment;
	}

	public String basePath() {
		return properties.getBasePath();
	}

	/**
	 * Base path for building child paths: empty when the dashboard is mounted at the root.
	 */
	public String basePathPrefix() {
		String basePath = basePath();
		return "/".equals(basePath) ? "" : basePath;
	}

	public String actuatorBasePath() {
		return DashboardProperties.normalizeBasePath(
				environment.getProperty("management.endpoints.web.base-path", "/actuator"));
	}

	public String viewRoot() {
		return basePathPrefix() + "/view";
	}

	public String view(String relativePath) {
		String normalized = trimSlashes(relativePath);
		if (!StringUtils.hasText(normalized)) {
			return viewRoot();
		}
		StringBuilder builder = new StringBuilder(viewRoot());
		for (String segment : normalized.split("/")) {
			builder.append('/').append(UriUtils.encodePathSegment(segment, StandardCharsets.UTF_8));
		}
		return builder.toString();
	}

	public String metrics() {
		return basePathPrefix() + "/metrics";
	}

	public String metric(String name) {
		return metrics() + "/" + UriUtils.encodePathSegment(name, StandardCharsets.UTF_8);
	}

	public String cache() {
		return basePathPrefix() + "/cache";
	}

	public String cache(String name) {
		return cache() + "?name=" + UriUtils.encodeQueryParam(name, StandardCharsets.UTF_8);
	}

	public String lookup() {
		return basePathPrefix() + "/lookup";
	}

	public static String trimSlashes(String value) {
		if (value == null) {
			return "";
		}
		String result = value.trim();
		while (result.startsWith("/")) {
			result = result.substring(1);
		}
		while (result.endsWith("/")) {
			result = result.substring(0, result.length() - 1);
		}
		return result;
	}
}

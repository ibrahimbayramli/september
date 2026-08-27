package io.github.ibrahimbayramli.dashboard.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "actuator.dashboard")
public class DashboardProperties {

	/**
	 * Whether the dashboard UI is registered.
	 */
	private boolean enabled = true;

	/**
	 * URL prefix for the dashboard (same port as the host application).
	 */
	private String basePath = "/monitor";

	/**
	 * Brand title shown in the top bar and page titles.
	 */
	private String title = "Actuator Dashboard";

	/**
	 * Public URL of the logo image served from the starter (or a host override).
	 */
	private String logoPath = "/actuator-dashboard/logo.svg";

	/**
	 * Enables the optional localhost-only cache admin UI.
	 */
	private boolean cacheAdminEnabled = false;

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getBasePath() {
		return normalizeBasePath(basePath);
	}

	public void setBasePath(String basePath) {
		this.basePath = basePath;
	}

	public String getTitle() {
		return title == null || title.isBlank() ? "Actuator Dashboard" : title.trim();
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getLogoPath() {
		return logoPath == null || logoPath.isBlank()
				? "/actuator-dashboard/logo.svg"
				: logoPath.trim();
	}

	public void setLogoPath(String logoPath) {
		this.logoPath = logoPath;
	}

	public boolean isCacheAdminEnabled() {
		return cacheAdminEnabled;
	}

	public void setCacheAdminEnabled(boolean cacheAdminEnabled) {
		this.cacheAdminEnabled = cacheAdminEnabled;
	}

	public static String normalizeBasePath(String value) {
		if (value == null || value.isBlank()) {
			return "/monitor";
		}
		String path = value.trim();
		if (!path.startsWith("/")) {
			path = "/" + path;
		}
		while (path.length() > 1 && path.endsWith("/")) {
			path = path.substring(0, path.length() - 1);
		}
		return path;
	}
}

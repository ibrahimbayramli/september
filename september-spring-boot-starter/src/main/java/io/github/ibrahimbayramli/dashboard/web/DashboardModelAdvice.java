package io.github.ibrahimbayramli.dashboard.web;

import io.github.ibrahimbayramli.dashboard.autoconfigure.DashboardProperties;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "io.github.ibrahimbayramli.dashboard.web")
public class DashboardModelAdvice {

	private final DashboardProperties properties;
	private final DashboardPaths paths;

	public DashboardModelAdvice(DashboardProperties properties, DashboardPaths paths) {
		this.properties = properties;
		this.paths = paths;
	}

	@ModelAttribute("dashboardTitle")
	public String dashboardTitle() {
		return properties.getTitle();
	}

	@ModelAttribute("dashboardLogoPath")
	public String dashboardLogoPath() {
		return properties.getLogoPath();
	}

	@ModelAttribute("dashboardHomePath")
	public String dashboardHomePath() {
		return paths.basePath();
	}

	@ModelAttribute("dashboardBasePath")
	public String dashboardBasePath() {
		return paths.basePathPrefix();
	}

	@ModelAttribute("actuatorBasePath")
	public String actuatorBasePath() {
		return paths.actuatorBasePath();
	}

	@ModelAttribute("dashboardCssPath")
	public String dashboardCssPath() {
		return DashboardPaths.STATIC_PREFIX + "/css/dashboard.css";
	}

	@ModelAttribute("cacheAdminEnabled")
	public boolean cacheAdminEnabled(HttpServletRequest request) {
		return properties.isCacheAdminEnabled() && LocalhostOnlyInterceptor.isLocalRequest(request);
	}
}

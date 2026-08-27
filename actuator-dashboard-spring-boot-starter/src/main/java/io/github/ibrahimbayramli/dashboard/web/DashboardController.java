package io.github.ibrahimbayramli.dashboard.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;

@Controller
@RequestMapping("${actuator.dashboard.base-path:/monitor}")
public class DashboardController {

	private final ActuatorBrowseService browseService;
	private final DashboardPaths paths;

	public DashboardController(ActuatorBrowseService browseService, DashboardPaths paths) {
		this.browseService = browseService;
		this.paths = paths;
	}

	@GetMapping({"", "/"})
	public String index(Model model) {
		List<ActuatorLink> links = browseService.listDiscoveryLinks();
		long directCount = links.stream().filter(link -> !link.templated()).count();

		model.addAttribute("pageTitle", "Actuator Monitor");
		model.addAttribute("activeNav", "endpoints");
		model.addAttribute("links", links);
		model.addAttribute("directCount", directCount);
		model.addAttribute("metricCount", browseService.listMetricNames(null).size());
		return "actuator-dashboard/index";
	}

	@GetMapping("/view")
	public String viewRoot(Model model) {
		return renderView("", model);
	}

	@GetMapping("/view/**")
	public String viewNested(HttpServletRequest request, Model model) {
		return renderView(extractRelativePath(request), model);
	}

	@GetMapping("/lookup")
	public RedirectView lookup(
			@RequestParam String templatePath,
			@RequestParam String value) {
		String relative = browseService.resolveTemplate(templatePath, value);
		return new RedirectView(browseService.toMonitorPath(relative), true);
	}

	@GetMapping("/metrics")
	public String metrics(@RequestParam(required = false) String q, Model model) {
		List<MetricView.MetricSummary> metrics = browseService.listMetrics(null);
		model.addAttribute("pageTitle", "Metrics");
		model.addAttribute("activeNav", "metrics");
		model.addAttribute("query", q == null ? "" : q);
		model.addAttribute("metrics", metrics);
		model.addAttribute("metricCount", metrics.size());
		return "actuator-dashboard/metrics";
	}

	@GetMapping("/metrics/{name}")
	public String metricDetail(
			@PathVariable String name,
			@RequestParam(required = false) List<String> tag,
			Model model) {
		List<String> tags = tag == null ? List.of() : tag;
		MetricView metric = browseService.getMetric(name, tags);

		model.addAttribute("pageTitle", metric.name());
		model.addAttribute("activeNav", "metrics");
		model.addAttribute("metric", metric);
		model.addAttribute("selectedTags", tags);
		return "actuator-dashboard/metric-detail";
	}

	private String renderView(String relativePath, Model model) {
		EndpointView view = browseService.viewPath(relativePath);
		model.addAttribute("pageTitle", view.title());
		model.addAttribute("activeNav", "endpoints");
		model.addAttribute("view", view);
		model.addAttribute("isMetrics", view.actuatorPath().startsWith(paths.actuatorBasePath() + "/metrics"));
		return "actuator-dashboard/endpoint";
	}

	private String extractRelativePath(HttpServletRequest request) {
		String uri = request.getRequestURI();
		String contextPath = request.getContextPath();
		if (StringUtils.hasText(contextPath) && uri.startsWith(contextPath)) {
			uri = uri.substring(contextPath.length());
		}
		String marker = paths.viewRoot() + "/";
		int index = uri.indexOf(marker);
		if (index < 0) {
			return "";
		}
		String relative = uri.substring(index + marker.length());
		return StringUtils.hasText(relative) ? relative : "";
	}
}

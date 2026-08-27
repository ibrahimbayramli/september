package io.github.ibrahimbayramli.dashboard.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("${actuator.dashboard.base-path:/monitor}/cache")
public class CacheAdminController {

	private final CacheAdminService cacheAdminService;
	private final DashboardPaths paths;

	public CacheAdminController(CacheAdminService cacheAdminService, DashboardPaths paths) {
		this.cacheAdminService = cacheAdminService;
		this.paths = paths;
	}

	@GetMapping
	public String page(
			@RequestParam(required = false) String name,
			Model model) {
		List<String> cacheNames = cacheAdminService.listCacheNames();
		String selected = StringUtils.hasText(name) ? name.trim() : null;
		if (selected == null || !cacheNames.contains(selected)) {
			selected = cacheNames.isEmpty() ? null : cacheNames.getFirst();
		}

		CacheDetailView detail = selected == null
				? cacheAdminService.emptyView(CacheAdminService.DEFAULT_CACHE)
				: cacheAdminService.getCache(selected);

		model.addAttribute("pageTitle", "Cache");
		model.addAttribute("activeNav", "cache");
		model.addAttribute("cacheNames", cacheNames);
		model.addAttribute("selectedCache", selected == null ? "" : selected);
		model.addAttribute("cache", detail);
		model.addAttribute("hasSelectedCache", selected != null);
		model.addAttribute("defaultCache", CacheAdminService.DEFAULT_CACHE);
		return "actuator-dashboard/cache";
	}

	@PostMapping("/put")
	public String put(
			@RequestParam String cacheName,
			@RequestParam String key,
			@RequestParam String value,
			RedirectAttributes redirectAttributes) {
		try {
			cacheAdminService.put(cacheName, key, value);
			redirectAttributes.addFlashAttribute("flashSuccess", "Entry saved: " + key.trim());
		}
		catch (Exception ex) {
			redirectAttributes.addFlashAttribute("flashError", ex.getMessage());
		}
		return redirectTo(cacheName);
	}

	@PostMapping("/evict")
	public String evict(
			@RequestParam String cacheName,
			@RequestParam String key,
			RedirectAttributes redirectAttributes) {
		try {
			cacheAdminService.evict(cacheName, key);
			redirectAttributes.addFlashAttribute("flashSuccess", "Entry removed: " + key.trim());
		}
		catch (Exception ex) {
			redirectAttributes.addFlashAttribute("flashError", ex.getMessage());
		}
		return redirectTo(cacheName);
	}

	@PostMapping("/clear")
	public String clear(
			@RequestParam String cacheName,
			RedirectAttributes redirectAttributes) {
		try {
			cacheAdminService.clear(cacheName);
			redirectAttributes.addFlashAttribute("flashSuccess", "Entries cleared: " + cacheName);
		}
		catch (Exception ex) {
			redirectAttributes.addFlashAttribute("flashError", ex.getMessage());
		}
		return redirectTo(cacheName);
	}

	@PostMapping("/remove")
	public String remove(
			@RequestParam String cacheName,
			RedirectAttributes redirectAttributes) {
		try {
			cacheAdminService.remove(cacheName);
			redirectAttributes.addFlashAttribute("flashSuccess", "Cache removed: " + cacheName);
			return "redirect:" + paths.cache();
		}
		catch (Exception ex) {
			redirectAttributes.addFlashAttribute("flashError", ex.getMessage());
			return redirectTo(cacheName);
		}
	}

	@PostMapping("/create")
	public String create(
			@RequestParam String cacheName,
			RedirectAttributes redirectAttributes) {
		String name = cacheName == null ? "" : cacheName.trim();
		if (!StringUtils.hasText(name)) {
			redirectAttributes.addFlashAttribute("flashError", "Cache name is required");
			return "redirect:" + paths.cache();
		}
		try {
			cacheAdminService.create(name);
			redirectAttributes.addFlashAttribute("flashSuccess", "Cache ready: " + name);
		}
		catch (Exception ex) {
			redirectAttributes.addFlashAttribute("flashError", ex.getMessage());
			return "redirect:" + paths.cache();
		}
		return redirectTo(name);
	}

	private String redirectTo(String cacheName) {
		return "redirect:" + paths.cache(cacheName);
	}
}

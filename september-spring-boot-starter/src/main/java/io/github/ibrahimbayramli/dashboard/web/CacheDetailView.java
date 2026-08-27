package io.github.ibrahimbayramli.dashboard.web;

import java.util.List;

public record CacheDetailView(
		String name,
		int size,
		List<CacheEntryView> entries
) {
}

package io.github.ibrahimbayramli.september.web;

import java.util.List;

public record CacheDetailView(
		String name,
		int size,
		List<CacheEntryView> entries
) {
}

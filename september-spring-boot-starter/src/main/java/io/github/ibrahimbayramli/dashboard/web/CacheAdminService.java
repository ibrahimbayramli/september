package io.github.ibrahimbayramli.dashboard.web;

import com.github.benmanes.caffeine.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

public class CacheAdminService {

	public static final String DEFAULT_CACHE = "manual";

	private static final int MAX_DISPLAY_CHARS = 280;

	private final CacheManager cacheManager;
	private final JsonMapper jsonMapper;

	public CacheAdminService(CacheManager cacheManager, JsonMapper jsonMapper) {
		this.cacheManager = cacheManager;
		this.jsonMapper = jsonMapper;
	}

	public List<String> listCacheNames() {
		List<String> names = new ArrayList<>(cacheManager.getCacheNames());
		names.sort(String::compareToIgnoreCase);
		return names;
	}

	public boolean exists(String cacheName) {
		return StringUtils.hasText(cacheName) && cacheManager.getCacheNames().contains(cacheName.trim());
	}

	public CacheDetailView getCache(String cacheName) {
		String name = resolveCacheName(cacheName);
		org.springframework.cache.Cache cache = requireExisting(name);
		List<CacheEntryView> entries = readEntries(cache).stream()
				.sorted(Comparator.comparing(CacheEntryView::key, String.CASE_INSENSITIVE_ORDER))
				.toList();
		return new CacheDetailView(name, entries.size(), entries);
	}

	public CacheDetailView emptyView(String cacheName) {
		return new CacheDetailView(resolveCacheName(cacheName), 0, List.of());
	}

	public void put(String cacheName, String key, String value) {
		String name = resolveCacheName(cacheName);
		if (!StringUtils.hasText(key)) {
			throw new ResponseStatusException(BAD_REQUEST, "Key is required");
		}
		if (value == null) {
			throw new ResponseStatusException(BAD_REQUEST, "Value is required");
		}
		createOrGet(name).put(key.trim(), value);
	}

	public void evict(String cacheName, String key) {
		String name = resolveCacheName(cacheName);
		if (!StringUtils.hasText(key)) {
			throw new ResponseStatusException(BAD_REQUEST, "Key is required");
		}
		requireExisting(name).evict(key.trim());
	}

	public void clear(String cacheName) {
		requireExisting(resolveCacheName(cacheName)).clear();
	}

	public void remove(String cacheName) {
		String name = resolveCacheName(cacheName);
		if (!exists(name)) {
			return;
		}
		org.springframework.cache.Cache cache = cacheManager.getCache(name);
		if (cache != null) {
			cache.clear();
		}
		if (cacheManager instanceof CaffeineCacheManager caffeineCacheManager) {
			caffeineCacheManager.removeCache(name);
			return;
		}
		throw new ResponseStatusException(BAD_REQUEST, "Cache removal is only supported for CaffeineCacheManager");
	}

	public void create(String cacheName) {
		createOrGet(resolveCacheName(cacheName));
	}

	private String resolveCacheName(String cacheName) {
		return StringUtils.hasText(cacheName) ? cacheName.trim() : DEFAULT_CACHE;
	}

	private org.springframework.cache.Cache createOrGet(String name) {
		org.springframework.cache.Cache cache = cacheManager.getCache(name);
		if (cache == null) {
			throw new ResponseStatusException(NOT_FOUND, "Unable to create or resolve cache: " + name);
		}
		return cache;
	}

	private org.springframework.cache.Cache requireExisting(String name) {
		if (!exists(name)) {
			throw new ResponseStatusException(NOT_FOUND, "Cache not found: " + name);
		}
		org.springframework.cache.Cache cache = cacheManager.getCache(name);
		if (cache == null) {
			throw new ResponseStatusException(NOT_FOUND, "Cache not found: " + name);
		}
		return cache;
	}

	private List<CacheEntryView> readEntries(org.springframework.cache.Cache cache) {
		if (!(cache instanceof CaffeineCache caffeineCache)) {
			Object value = cache.getNativeCache();
			return List.of(new CacheEntryView("_unsupported", displayValue(value)));
		}
		@SuppressWarnings("unchecked")
		Cache<Object, Object> nativeCache = (Cache<Object, Object>) caffeineCache.getNativeCache();
		List<CacheEntryView> entries = new ArrayList<>();
		nativeCache.asMap().forEach((key, value) -> entries.add(new CacheEntryView(
				Objects.toString(key, ""),
				displayValue(value))));
		return entries;
	}

	String displayValue(Object value) {
		if (value == null) {
			return "-";
		}
		if (value instanceof CharSequence || value instanceof Number || value instanceof Boolean) {
			return truncate(value.toString());
		}
		if (value instanceof Collection<?> collection) {
			if (collection.isEmpty()) {
				return "[]";
			}
			Object first = collection.iterator().next();
			return collection.getClass().getSimpleName()
					+ "[size=" + collection.size()
					+ ", first=" + truncate(displayValue(first))
					+ "]";
		}
		if (value instanceof Map<?, ?> map) {
			return "Map[size=" + map.size() + "]";
		}
		try {
			return truncate(jsonMapper.writeValueAsString(value));
		}
		catch (JacksonException | IllegalArgumentException ex) {
			return truncate(value.getClass().getSimpleName());
		}
	}

	private static String truncate(String text) {
		if (text == null) {
			return "-";
		}
		if (text.length() <= MAX_DISPLAY_CHARS) {
			return text;
		}
		return text.substring(0, MAX_DISPLAY_CHARS - 1) + "…";
	}
}

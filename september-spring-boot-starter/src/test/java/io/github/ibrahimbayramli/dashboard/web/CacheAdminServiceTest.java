package io.github.ibrahimbayramli.dashboard.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class CacheAdminServiceTest {

	@Mock
	private CacheManager cacheManager;

	private CacheAdminService service;

	@BeforeEach
	void setUp() {
		service = new CacheAdminService(cacheManager, JsonMapper.builder().build());
	}

	@Test
	void displaysSimpleAndStructuredValuesWithoutIdentityHash() {
		assertThat(service.displayValue("plain")).isEqualTo("plain");
		assertThat(service.displayValue(List.of("a", "b")))
				.contains("size=2")
				.doesNotContain("@");
		assertThat(service.displayValue(Map.of("k", "v"))).isEqualTo("Map[size=1]");
	}
}

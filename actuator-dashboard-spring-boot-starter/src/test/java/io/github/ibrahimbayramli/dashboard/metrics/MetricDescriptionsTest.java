package io.github.ibrahimbayramli.dashboard.metrics;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MetricDescriptionsTest {

	@Test
	void returnsLocalizedDescriptionsForKnownMetrics() {
		MetricDescriptions.Description description = MetricDescriptions.describe("jvm.memory.used", null);

		assertThat(description.en()).containsIgnoringCase("memory");
		assertThat(description.tr()).containsIgnoringCase("bellek");
		assertThat(description.health().safeEn()).isNotBlank();
		assertThat(description.health().dangerTr()).containsIgnoringCase("OOM");
	}

	@Test
	void fallsBackToMicrometerDescriptionWhenUnknown() {
		MetricDescriptions.Description description = MetricDescriptions.describe(
				"custom.metric", "Custom meter from app");

		assertThat(description.en()).isEqualTo("Custom meter from app");
		assertThat(description.tr()).isEqualTo("Custom meter from app");
		assertThat(description.health().safeEn()).contains("informational");
	}

	@Test
	void evaluatesUpperBoundThresholds() {
		MetricDescriptions.Description cpu = MetricDescriptions.describe("process.cpu.usage", null);

		assertThat(MetricDescriptions.evaluate(cpu.health(), 0.2d)).isEqualTo(MetricDescriptions.HealthLevel.SAFE);
		assertThat(MetricDescriptions.evaluate(cpu.health(), 0.8d)).isEqualTo(MetricDescriptions.HealthLevel.CAUTION);
		assertThat(MetricDescriptions.evaluate(cpu.health(), 0.95d)).isEqualTo(MetricDescriptions.HealthLevel.DANGER);
	}
}

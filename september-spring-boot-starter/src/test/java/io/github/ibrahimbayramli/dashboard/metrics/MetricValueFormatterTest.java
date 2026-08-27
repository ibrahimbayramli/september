package io.github.ibrahimbayramli.dashboard.metrics;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MetricValueFormatterTest {

	@Test
	void formatsBytesAcrossScales() {
		assertThat(MetricValueFormatter.format(512d, "bytes")).isEqualTo("512 B");
		assertThat(MetricValueFormatter.format(2048d, "bytes")).isEqualTo("2 KB");
		assertThat(MetricValueFormatter.format(1_572_864d, "bytes")).isEqualTo("1.50 MB");
		assertThat(MetricValueFormatter.format(2_147_483_648d, "bytes")).isEqualTo("2 GB");
	}

	@Test
	void formatsSecondsAcrossScales() {
		assertThat(MetricValueFormatter.format(0.0000005d, "seconds")).endsWith(" ns");
		assertThat(MetricValueFormatter.format(0.0005d, "seconds")).endsWith(" µs");
		assertThat(MetricValueFormatter.format(0.025d, "seconds")).isEqualTo("25 ms");
		assertThat(MetricValueFormatter.format(1.5d, "seconds")).isEqualTo("1.50 s");
	}

	@Test
	void appendsCustomUnitsAndHandlesMissingUnit() {
		assertThat(MetricValueFormatter.format(12.5d, "requests")).isEqualTo("12.50 requests");
		assertThat(MetricValueFormatter.format(1000d, null)).isEqualTo("1,000");
		assertThat(MetricValueFormatter.unitLabel(null)).isEqualTo("count (no unit)");
		assertThat(MetricValueFormatter.shortUnit("bytes")).isEqualTo("bytes");
	}
}

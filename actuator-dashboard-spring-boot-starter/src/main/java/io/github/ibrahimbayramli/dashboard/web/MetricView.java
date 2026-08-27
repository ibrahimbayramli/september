package io.github.ibrahimbayramli.dashboard.web;

import java.util.List;

public record MetricView(
		String name,
		String description,
		String descriptionEn,
		String descriptionTr,
		String baseUnit,
		String unitLabel,
		HealthGuideView health,
		String healthLevel,
		List<MeasurementView> measurements,
		List<TagView> availableTags
) {

	public record MeasurementView(String statistic, Double value, String displayValue) {
	}

	public record TagView(String tag, List<String> values) {
	}

	public record HealthGuideView(
			String safeEn,
			String safeTr,
			String cautionEn,
			String cautionTr,
			String dangerEn,
			String dangerTr
	) {
	}

	public record MetricSummary(
			String name,
			String unit,
			String descriptionEn,
			String descriptionTr,
			HealthGuideView health
	) {
	}
}

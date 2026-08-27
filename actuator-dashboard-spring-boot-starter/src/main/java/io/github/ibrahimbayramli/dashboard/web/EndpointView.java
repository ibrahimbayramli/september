package io.github.ibrahimbayramli.dashboard.web;

import java.util.List;

public record EndpointView(
		String title,
		String actuatorPath,
		String rawActuatorUrl,
		String payload,
		boolean binary,
		boolean writeOnly,
		List<ChildLink> children,
		String childSectionTitle,
		boolean supportsLookup,
		String lookupPlaceholder,
		StructuredView ui
) {
}

package io.github.ibrahimbayramli.september.web;

public record ActuatorLink(
		String name,
		String href,
		String actuatorPath,
		String monitorPath,
		boolean templated,
		String templateHint
) {
}

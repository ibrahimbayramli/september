package io.github.ibrahimbayramli.dashboard.metrics;

import java.util.Locale;

/**
 * Formats Micrometer measurement values with a readable unit (e.g. bytes → MB).
 */
public final class MetricValueFormatter {

	private MetricValueFormatter() {
	}

	public static String format(double value, String baseUnit) {
		if (Double.isNaN(value) || Double.isInfinite(value)) {
			return String.valueOf(value);
		}
		String unit = normalize(baseUnit);
		if (unit == null) {
			return formatNumber(value);
		}
		return switch (unit) {
			case "bytes" -> formatBytes(value);
			case "seconds" -> formatDurationSeconds(value);
			default -> formatNumber(value) + " " + unit;
		};
	}

	public static String unitLabel(String baseUnit) {
		String unit = normalize(baseUnit);
		if (unit == null) {
			return "count (no unit)";
		}
		return switch (unit) {
			case "bytes" -> "bytes (shown as B / KB / MB / GB)";
			case "seconds" -> "seconds (shown as ns / µs / ms / s)";
			default -> unit;
		};
	}

	public static String shortUnit(String baseUnit) {
		String unit = normalize(baseUnit);
		return unit == null ? "—" : unit;
	}

	private static String normalize(String baseUnit) {
		if (baseUnit == null) {
			return null;
		}
		String trimmed = baseUnit.trim();
		return trimmed.isEmpty() ? null : trimmed.toLowerCase(Locale.ROOT);
	}

	private static String formatBytes(double bytes) {
		double abs = Math.abs(bytes);
		if (abs < 1024d) {
			return formatNumber(bytes) + " B";
		}
		if (abs < 1024d * 1024d) {
			return formatScaled(bytes / 1024d) + " KB";
		}
		if (abs < 1024d * 1024d * 1024d) {
			return formatScaled(bytes / (1024d * 1024d)) + " MB";
		}
		if (abs < 1024d * 1024d * 1024d * 1024d) {
			return formatScaled(bytes / (1024d * 1024d * 1024d)) + " GB";
		}
		return formatScaled(bytes / (1024d * 1024d * 1024d * 1024d)) + " TB";
	}

	private static String formatDurationSeconds(double seconds) {
		double abs = Math.abs(seconds);
		if (abs < 1e-6d) {
			return formatScaled(seconds * 1_000_000_000d) + " ns";
		}
		if (abs < 1e-3d) {
			return formatScaled(seconds * 1_000_000d) + " µs";
		}
		if (abs < 1d) {
			return formatScaled(seconds * 1_000d) + " ms";
		}
		if (abs < 60d) {
			return formatScaled(seconds) + " s";
		}
		if (abs < 3600d) {
			return formatScaled(seconds / 60d) + " min";
		}
		return formatScaled(seconds / 3600d) + " h";
	}

	private static String formatScaled(double value) {
		double abs = Math.abs(value);
		if (abs >= 100d || abs == 0d) {
			return formatNumber(Math.rint(value));
		}
		if (Math.abs(value - Math.rint(value)) < 1e-9d) {
			return formatNumber(Math.rint(value));
		}
		if (abs >= 10d) {
			return String.format(Locale.ROOT, "%.1f", value);
		}
		return String.format(Locale.ROOT, "%.2f", value);
	}

	private static String formatNumber(double value) {
		if (value == Math.rint(value) && Math.abs(value) < 1e15d) {
			return String.format(Locale.ROOT, "%,.0f", value);
		}
		return String.format(Locale.ROOT, "%,.4g", value);
	}
}

package io.github.ibrahimbayramli.dashboard.web;

import java.util.List;

public record StructuredView(
		StatusBanner status,
		List<DataTable> tables,
		List<KeyValueGroup> keyValues,
		String plainText
) {

	public boolean hasContent() {
		return status != null
				|| (tables != null && !tables.isEmpty())
				|| (keyValues != null && !keyValues.isEmpty())
				|| (plainText != null && !plainText.isBlank());
	}

	public record StatusBanner(String status, String label) {
	}

	public record DataTable(
			String title,
			List<String> columns,
			List<DataRow> rows,
			boolean filterable,
			List<String> widths
	) {
		public DataTable {
			if (widths == null || widths.isEmpty()) {
				widths = equalWidths(columns.size());
			}
		}

		public static DataTable of(
				String title,
				List<String> columns,
				List<DataRow> rows,
				boolean filterable,
				String... widths) {
			return new DataTable(title, columns, rows, filterable, List.of(widths));
		}

		private static List<String> equalWidths(int count) {
			if (count <= 0) {
				return List.of();
			}
			int base = 100 / count;
			int rem = 100 - (base * count);
			java.util.ArrayList<String> widths = new java.util.ArrayList<>(count);
			for (int i = 0; i < count; i++) {
				int value = base + (i == count - 1 ? rem : 0);
				widths.add(value + "%");
			}
			return List.copyOf(widths);
		}
	}

	public record DataRow(List<String> cells, String href) {
	}

	public record KeyValueGroup(String title, List<KeyValue> items) {
	}

	public record KeyValue(String key, String value) {
	}
}

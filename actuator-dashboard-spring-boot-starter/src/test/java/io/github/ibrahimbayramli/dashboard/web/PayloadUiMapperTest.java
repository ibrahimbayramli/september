package io.github.ibrahimbayramli.dashboard.web;

import org.springframework.core.env.StandardEnvironment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import io.github.ibrahimbayramli.dashboard.autoconfigure.DashboardProperties;

import static org.assertj.core.api.Assertions.assertThat;

class PayloadUiMapperTest {

	private PayloadUiMapper mapper;

	@BeforeEach
	void setUp() {
		DashboardProperties properties = new DashboardProperties();
		DashboardPaths paths = new DashboardPaths(properties, new StandardEnvironment());
		mapper = new PayloadUiMapper(JsonMapper.builder().build(), paths, properties);
	}

	@Test
	void mapsConfigPropsDetailToPropertyTable() {
		String payload = """
				{
				  "contexts": {
				    "application": {
				      "beans": {
				        "catalog-com.example.CatalogProperties": {
				          "prefix": "catalog",
				          "inputs": {
				            "series": [
				              {
				                "code": {
				                  "value": "TP.DK.USD.A.YTL",
				                  "origin": "class path resource [series-catalog.yaml] - 7:13",
				                  "originParents": ["class path resource [application.yaml] - 40:13"]
				                },
				                "keywords": [
				                  {
				                    "value": "usd",
				                    "origin": "class path resource [series-catalog.yaml] - 9:18",
				                    "originParents": ["class path resource [application.yaml] - 40:13"]
				                  }
				                ]
				              }
				            ]
				          }
				        }
				      }
				    }
				  }
				}
				""";

		StructuredView view = mapper.map("configprops/catalog", payload);

		assertThat(view.tables()).hasSize(1);
		StructuredView.DataTable table = view.tables().getFirst();
		assertThat(table.columns()).containsExactly("Property", "Value", "Origin");
		assertThat(table.rows()).hasSize(2);
		assertThat(table.rows().getFirst().cells().get(0)).isEqualTo("series[0].code");
		assertThat(table.rows().getFirst().cells().get(1)).isEqualTo("TP.DK.USD.A.YTL");
		assertThat(table.rows().getFirst().cells().get(2))
				.isEqualTo("series-catalog.yaml:7:13 ← application.yaml:40:13");
		assertThat(table.rows().get(1).cells().get(0)).isEqualTo("series[0].keywords[0]");
		assertThat(view.keyValues()).isNotEmpty();
	}

	@Test
	void mapsEnvPropertySourcesWithCountAndShortNames() {
		String payload = """
				{
				  "activeProfiles": [],
				  "propertySources": [
				    {
				      "name": "Config resource 'class path resource [application.yaml]' via location 'optional:classpath:/'",
				      "properties": { "server.port": { "value": 8080 } }
				    },
				    {
				      "name": "systemProperties",
				      "properties": { "user.home": { "value": "/tmp" }, "os.name": { "value": "mac" } }
				    }
				  ]
				}
				""";

		StructuredView view = mapper.map("env", payload);

		assertThat(view.tables()).hasSize(1);
		StructuredView.DataTable table = view.tables().getFirst();
		assertThat(table.columns()).containsExactly("Source", "Count");
		assertThat(table.rows().getFirst().cells()).containsExactly("application.yaml", "1");
		assertThat(table.rows().get(1).cells()).containsExactly("systemProperties", "2");
		assertThat(view.keyValues().getFirst().items().getFirst().value()).isEqualTo("(none)");
	}
}

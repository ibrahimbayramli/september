package io.github.ibrahimbayramli.september.web;

import org.springframework.core.env.StandardEnvironment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import io.github.ibrahimbayramli.september.autoconfigure.DashboardProperties;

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
		StructuredView.DataTable table = view.tables().get(0);
		assertThat(table.columns()).containsExactly("Property", "Value", "Origin");
		assertThat(table.rows()).hasSize(2);
		assertThat(table.rows().get(0).cells().get(0)).isEqualTo("series[0].code");
		assertThat(table.rows().get(0).cells().get(1)).isEqualTo("TP.DK.USD.A.YTL");
		assertThat(table.rows().get(0).cells().get(2))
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
		StructuredView.DataTable table = view.tables().get(0);
		assertThat(table.columns()).containsExactly("Source", "Count");
		assertThat(table.rows().get(0).cells()).containsExactly("application.yaml", "1");
		assertThat(table.rows().get(1).cells()).containsExactly("systemProperties", "2");
		assertThat(view.keyValues().get(0).items().get(0).value()).isEqualTo("(none)");
	}

	@Test
	void mapsHttpExchangesToTablePreservingOrder() {
		String payload = """
				{
				  "exchanges": [
				    {
				      "timestamp": "2026-12-14T14:19:22.123Z",
				      "request": {
				        "method": "GET",
				        "uri": "http://localhost:8080/api/orders",
				        "headers": { "accept": ["application/json"] }
				      },
				      "response": {
				        "status": 200,
				        "headers": { "content-type": ["application/json"] }
				      },
				      "timeTaken": "PT0.2513009S"
				    },
				    {
				      "timestamp": "2026-12-14T14:18:10.000Z",
				      "request": {
				        "method": "POST",
				        "uri": "http://localhost:8080/api/orders"
				      },
				      "response": {
				        "status": 201
				      },
				      "timeTaken": "PT1.5S"
				    }
				  ]
				}
				""";

		StructuredView view = mapper.map("httpexchanges", payload);

		assertThat(view.tables()).hasSize(1);
		StructuredView.DataTable table = view.tables().get(0);
		assertThat(table.columns()).containsExactly("Method", "URI", "Status", "Duration", "Time");
		assertThat(table.rows()).hasSize(2);
		assertThat(table.rows().get(0).cells()).containsExactly(
				"GET",
				"http://localhost:8080/api/orders",
				"200",
				"251 ms",
				"2026-12-14T14:19:22.123Z");
		assertThat(table.rows().get(1).cells()).containsExactly(
				"POST",
				"http://localhost:8080/api/orders",
				"201",
				"1.50 s",
				"2026-12-14T14:18:10.000Z");
	}

	@Test
	void mapsEmptyHttpExchangesToKeyValueFallback() {
		String payload = """
				{
				  "exchanges": []
				}
				""";

		StructuredView view = mapper.map("httpexchanges", payload);

		assertThat(view.tables()).isEmpty();
		assertThat(view.keyValues()).hasSize(1);
		assertThat(view.keyValues().get(0).title()).isEqualTo("HTTP exchanges");
		assertThat(view.keyValues().get(0).items()).containsExactly(
				new StructuredView.KeyValue("exchanges", "none"));
	}

	@Test
	void mapsHttpExchangeWithMissingTimeTakenAsDash() {
		String payload = """
				{
				  "exchanges": [
				    {
				      "timestamp": "2026-12-14T14:19:22.123Z",
				      "request": {
				        "method": "GET",
				        "uri": "http://localhost:8080/actuator/health"
				      },
				      "response": {
				        "status": 200
				      }
				    }
				  ]
				}
				""";

		StructuredView view = mapper.map("httpexchanges", payload);

		assertThat(view.tables()).hasSize(1);
		assertThat(view.tables().get(0).rows()).hasSize(1);
		assertThat(view.tables().get(0).rows().get(0).cells()).containsExactly(
				"GET",
				"http://localhost:8080/actuator/health",
				"200",
				"-",
				"2026-12-14T14:19:22.123Z");
	}

	@Test
	void mapsHttpExchangeWithInvalidTimeTakenAsDash() {
		String payload = """
				{
				  "exchanges": [
				    {
				      "timestamp": "2026-12-14T14:19:22.123Z",
				      "request": {
				        "method": "DELETE",
				        "uri": "http://localhost:8080/api/orders/1"
				      },
				      "response": {
				        "status": 204
				      },
				      "timeTaken": "not-a-duration"
				    }
				  ]
				}
				""";

		StructuredView view = mapper.map("httpexchanges", payload);

		assertThat(view.tables()).hasSize(1);
		assertThat(view.tables().get(0).rows()).hasSize(1);
		assertThat(view.tables().get(0).rows().get(0).cells()).containsExactly(
				"DELETE",
				"http://localhost:8080/api/orders/1",
				"204",
				"-",
				"2026-12-14T14:19:22.123Z");
	}

	@Test
	void mapsHttpExchangeWithNullTimeTakenAsDash() {
		String payload = """
				{
				  "exchanges": [
				    {
				      "timestamp": "2026-12-14T14:19:22.123Z",
				      "request": {
				        "method": "GET",
				        "uri": "http://localhost:8080/api/orders"
				      },
				      "response": {
				        "status": 200
				      },
				      "timeTaken": null
				    }
				  ]
				}
				""";

		StructuredView view = mapper.map("httpexchanges", payload);

		assertThat(view.tables()).hasSize(1);
		assertThat(view.tables().get(0).rows()).hasSize(1);
		assertThat(view.tables().get(0).rows().get(0).cells()).containsExactly(
				"GET",
				"http://localhost:8080/api/orders",
				"200",
				"-",
				"2026-12-14T14:19:22.123Z");
	}

	@Test
	void mapsStartupStepsToTableSortedBySlowestFirst() {
		String payload = """
				{
				  "springBootVersion": "4.1.1",
				  "timeline": {
				    "startTime": "2026-12-26T10:00:00.000Z",
				    "events": [
				      {
				        "startTime": "2026-12-26T10:00:00.100Z",
				        "endTime": "2026-12-26T10:00:00.112Z",
				        "duration": "PT0.012S",
				        "startupStep": {
				          "name": "spring.beans.instantiate",
				          "id": 2,
				          "parentId": 1,
				          "tags": [
				            { "key": "beanName", "value": "homeController" }
				          ]
				        }
				      },
				      {
				        "startTime": "2026-12-26T10:00:00.200Z",
				        "endTime": "2026-12-26T10:00:01.700Z",
				        "duration": "PT1.5S",
				        "startupStep": {
				          "name": "spring.context.config-classes.parse",
				          "id": 3,
				          "tags": []
				        }
				      },
				      {
				        "startTime": "2026-12-26T10:00:00.000Z",
				        "endTime": "2026-12-26T10:00:00.250Z",
				        "duration": "PT0.25S",
				        "startupStep": {
				          "name": "spring.boot.application.starting",
				          "id": 1,
				          "tags": [
				            { "key": "mainApplicationClass", "value": "com.example.StartupApplication" }
				          ]
				        }
				      }
				    ]
				  }
				}
				""";

		StructuredView view = mapper.map("startup", payload);

		assertThat(view.tables()).hasSize(1);
		StructuredView.DataTable table = view.tables().get(0);
		assertThat(table.title()).isEqualTo("Slowest startup steps (3)");
		assertThat(table.columns()).containsExactly("Step", "Duration", "ID", "Parent ID", "Details");
		assertThat(table.rows()).hasSize(3);
		assertThat(table.rows().get(0).cells()).containsExactly(
				"spring.context.config-classes.parse",
				"1.50 s",
				"3",
				"-",
				"-");
		assertThat(table.rows().get(1).cells()).containsExactly(
				"spring.boot.application.starting",
				"250 ms",
				"1",
				"-",
				"mainApplicationClass=com.example.StartupApplication");
		assertThat(table.rows().get(2).cells()).containsExactly(
				"spring.beans.instantiate",
				"12 ms",
				"2",
				"1",
				"beanName=homeController");
	}

	@Test
	void mapsAllStartupStepsSortedSlowestFirstWithoutLimit() {
		StringBuilder events = new StringBuilder();
		for (int i = 0; i < 25; i++) {
			if (i > 0) {
				events.append(',');
			}
			events.append("{\"duration\":\"PT").append(i + 1).append("S\",")
					.append("\"startupStep\":{\"name\":\"step-").append(i).append("\",\"id\":").append(i)
					.append("}}");
		}
		String payload = "{\"timeline\":{\"events\":[" + events + "]}}";

		StructuredView view = mapper.map("startup", payload);

		assertThat(view.tables()).hasSize(1);
		StructuredView.DataTable table = view.tables().get(0);
		assertThat(table.title()).isEqualTo("Slowest startup steps (25)");
		assertThat(table.rows()).hasSize(25);
		assertThat(table.rows().get(0).cells()).containsExactly("step-24", "25 s", "24", "-", "-");
		assertThat(table.rows().get(24).cells()).containsExactly("step-0", "1 s", "0", "-", "-");
		for (int i = 0; i < 25; i++) {
			assertThat(table.rows().get(i).cells().get(0)).isEqualTo("step-" + (24 - i));
		}
	}

	@Test
	void mapsStartupStepsWithMissingInvalidOrNullDurationAsDashAndSortsThemLast() {
		String payload = """
				{
				  "timeline": {
				    "events": [
				      { "startupStep": { "name": "no-duration" } },
				      { "duration": "not-a-duration", "startupStep": { "name": "invalid-duration" } },
				      { "duration": null, "startupStep": { "name": "null-duration" } },
				      { "duration": "PT0.5S", "startupStep": { "name": "valid-duration" } }
				    ]
				  }
				}
				""";

		StructuredView view = mapper.map("startup", payload);

		assertThat(view.tables()).hasSize(1);
		StructuredView.DataTable table = view.tables().get(0);
		assertThat(table.rows()).hasSize(4);
		assertThat(table.rows().get(0).cells()).containsExactly("valid-duration", "500 ms", "-", "-", "-");
		assertThat(table.rows().get(1).cells()).containsExactly("no-duration", "-", "-", "-", "-");
		assertThat(table.rows().get(2).cells()).containsExactly("invalid-duration", "-", "-", "-", "-");
		assertThat(table.rows().get(3).cells()).containsExactly("null-duration", "-", "-", "-", "-");
	}

	@Test
	void mapsStartupStepWithoutNameIdOrTagsAsDash() {
		String payload = """
				{
				  "timeline": {
				    "events": [
				      { "duration": "PT0.25S" },
				      { "duration": "PT0.1S", "startupStep": { "name": "null-ids", "id": null, "parentId": null } }
				    ]
				  }
				}
				""";

		StructuredView view = mapper.map("startup", payload);

		assertThat(view.tables()).hasSize(1);
		assertThat(view.tables().get(0).rows()).hasSize(2);
		assertThat(view.tables().get(0).rows().get(0).cells()).containsExactly("-", "250 ms", "-", "-", "-");
		assertThat(view.tables().get(0).rows().get(1).cells()).containsExactly("null-ids", "100 ms", "-", "-", "-");
	}

	@Test
	void joinsMultipleStartupTagsSkipsBlankKeysAndShowsMissingOrNullValuesAsDash() {
		String payload = """
				{
				  "timeline": {
				    "events": [
				      {
				        "duration": "PT0.1S",
				        "startupStep": {
				          "name": "spring.beans.instantiate",
				          "id": 5,
				          "parentId": 4,
				          "tags": [
				            { "key": "beanName", "value": "orderService" },
				            { "key": "", "value": "ignored" },
				            { "key": "beanType", "value": "com.example.OrderService" },
				            { "key": "missingValue" },
				            { "key": "nullValue", "value": null }
				          ]
				        }
				      }
				    ]
				  }
				}
				""";

		StructuredView view = mapper.map("startup", payload);

		assertThat(view.tables()).hasSize(1);
		assertThat(view.tables().get(0).rows().get(0).cells()).containsExactly(
				"spring.beans.instantiate",
				"100 ms",
				"5",
				"4",
				"beanName=orderService, beanType=com.example.OrderService, missingValue=-, nullValue=-");
	}

	@Test
	void keepsOriginalOrderForEqualDurationsAndTreatsNonStringDurationAsDash() {
		String payload = """
				{
				  "timeline": {
				    "events": [
				      { "duration": "PT1S", "startupStep": { "name": "first" } },
				      { "duration": "PT1S", "startupStep": { "name": "second" } },
				      { "duration": 123, "startupStep": { "name": "numeric" } },
				      { "duration": "PT2S", "startupStep": { "name": "slowest" } }
				    ]
				  }
				}
				""";

		StructuredView view = mapper.map("startup", payload);

		assertThat(view.tables()).hasSize(1);
		StructuredView.DataTable table = view.tables().get(0);
		assertThat(table.rows()).hasSize(4);
		assertThat(table.rows().get(0).cells()).containsExactly("slowest", "2 s", "-", "-", "-");
		assertThat(table.rows().get(1).cells()).containsExactly("first", "1 s", "-", "-", "-");
		assertThat(table.rows().get(2).cells()).containsExactly("second", "1 s", "-", "-", "-");
		assertThat(table.rows().get(3).cells()).containsExactly("numeric", "-", "-", "-", "-");
	}

	@Test
	void mapsEmptyStartupToKeyValueFallback() {
		for (String payload : new String[] {"{\"timeline\":{\"events\":[]}}", "{}"}) {
			StructuredView view = mapper.map("startup", payload);

			assertThat(view.tables()).isEmpty();
			assertThat(view.keyValues()).hasSize(1);
			assertThat(view.keyValues().get(0).title()).isEqualTo("Startup steps");
			assertThat(view.keyValues().get(0).items()).containsExactly(
					new StructuredView.KeyValue("steps", "none"));
		}
	}
}

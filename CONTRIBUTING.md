# Contributing

Thanks for your interest in improving this project. Issues and pull requests are welcome.

## Getting started

Requirements: Java 21+ and Maven (or the included wrapper, if there is one).

```bash
git clone https://github.com/ibrahimbayramli/september.git
cd september
mvn verify
```

## Good places to start

Look for issues labeled [`good first issue`](https://github.com/ibrahimbayramli/september/labels/good%20first%20issue). Some ideas:

- Add descriptions for more metrics in `MetricDescriptions`.
- Move the UI text in the Thymeleaf templates into message bundles so the dashboard can be translated.
- Add a structured view in `PayloadUiMapper` for an endpoint that has none yet (for example `httpexchanges`, `flyway` or `quartz`).
- Improve the docs or add examples.

## Pull requests

1. For anything larger than a small fix, open an issue first so we can agree on the approach.
2. Keep each pull request focused on one change.
3. Add or update tests for behavior changes, and make sure `mvn verify` passes.
4. Update the README if you change configuration properties or user-facing behavior.

## Reporting bugs

Please include the Java and Spring Boot versions, the steps to reproduce, what you expected and what happened. A minimal sample project helps a lot.

## Security issues

Please do not open a public issue for security problems. Use GitHub's private vulnerability reporting on the repository's **Security** tab instead.

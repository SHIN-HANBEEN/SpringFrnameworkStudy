# AGENTS.md

## Repository Expectations

- This is a Maven-based Java 21 Spring Framework study project.
- Prefer small, focused changes that preserve the existing package structure under `springbook.user`.
- Keep source and resource files UTF-8. Some existing Korean text may appear mojibake in the terminal; do not "fix" encoding unless explicitly asked.
- After Java, XML, SQL, or `pom.xml` changes, run `mvn test` when practical.
- Do not edit generated files under `target/` unless the user explicitly asks.

## Review Guidelines

- Treat broken transaction behavior, database cleanup issues, and test isolation regressions as high priority.
- Check that DAO and service tests remain deterministic against the configured database.

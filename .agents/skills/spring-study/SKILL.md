---
name: spring-study
description: Use for changes in this Spring Framework study repo, especially Maven, Spring XML configuration, JDBC DAO, service logic, and JUnit 4 tests.
---

Follow this workflow for repository changes:

1. Inspect `pom.xml`, `src/main/resources/applicationContext.xml`, and the relevant class or test before editing.
2. Preserve the existing Java package layout under `springbook.user`.
3. Prefer Spring Framework 5.3.x, JUnit 4, and the existing XML configuration style unless the user asks to modernize the project.
4. After code or configuration changes, run `mvn test` when practical and report any database or environment failures clearly.
5. Avoid modifying generated files under `target/`.

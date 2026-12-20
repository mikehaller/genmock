# GenMock development guide

## Requirements

- JDK 17+
- Maven 3.9+
- For the pre-commit hooks: `pre-commit` (via pip or pipx) and Node.js
  (used by markdownlint)

## Build

```sh
mvn package
```

## Test and check

```sh
mvn verify
```

This runs, in order:

1. Unit tests (JUnit 4)
2. Checkstyle — see `config/checkstyle/checkstyle.xml`
3. Javadoc with doclint

### Checkstyle

The configuration lives in `config/checkstyle/checkstyle.xml` and is
enforced both by `mvn verify` (via `maven-checkstyle-plugin`, Checkstyle
10.21.4 pinned in `pom.xml`) and by the pre-commit hook. It focuses on:

- correctness-prone patterns (unused imports/variables, `equals`/`hashCode`
  consistency, string literal equality, missing `@Override`)
- javadoc on the public API (`JavadocType`, `JavadocMethod`,
  `MissingJavadocMethod`, `MissingJavadocType`, `JavadocStyle`)

Run it standalone with:

```sh
mvn checkstyle:check
```

Formatting rules are deliberately not enforced; the code keeps its historic
indentation style (tabs).

## Pre-commit hooks

`.pre-commit-config.yaml` defines:

- file hygiene (trailing whitespace, end-of-file newline, YAML validity,
  large files, merge-conflict markers) via `pre-commit-hooks`
- `checkstyle` — runs `mvn checkstyle:check` (Java + javadoc)
- `javadoc` — runs `mvn javadoc:javadoc` (doclint)
- `markdownlint` — Markdown style, configured in `.markdownlint.jsonc`

Setup:

```sh
pip install pre-commit
pre-commit install
```

Run manually against everything:

```sh
pre-commit run --all-files
```

## CI

GitHub Actions (`.github/workflows/build.yml`) builds with JDK 17 and runs
`mvn verify` on every push and pull request to `main`.

## Project layout

```text
config/checkstyle/checkstyle.xml  Checkstyle rules
docs/                             usage and development guides
src/main/java/com/smartwerkz/     framework core (GenMock and friends)
src/test/java/                    unit tests and example fixtures
```

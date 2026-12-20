# GenMock

A small Java mock framework built on `java.lang.reflect.Proxy`, in the
tradition of EasyMock/JMock: record expected calls, replay them against
your code under test, then verify. Everything a mock does is traced with
numbered log output, so you can see exactly what your tests recorded and
replayed.

- Zero runtime dependencies
- Java 17+, single module, ~800 lines of core

## Quick start

```java
GenMock genMock = new GenMock();
ILegacySystem legacySystem = genMock.createMock(ILegacySystem.class);

// Record: expect one argument-less call
legacySystem.doSomethingWithoutArguments();

// Replay: run the code under test
genMock.replay();
MyLegacyClient cut = new MyLegacyClient();
cut.legacySystem = legacySystem;
cut.doesSomething();

// Verify: fail the test if the call counts differ
genMock.verify();
```

More details, including return values and argument matching, in
[docs/usage.md](docs/usage.md).

## Build and test

Requires Java 17+ and Maven:

```sh
mvn verify
```

`verify` runs the unit tests, Checkstyle (including javadoc rules for the
public API), and the Javadoc tool with doclint.

## Linting

Pre-commit hooks cover Java/javadoc (Checkstyle via Maven) and Markdown
(markdownlint), plus basic file hygiene:

```sh
pip install pre-commit
pre-commit install
pre-commit run --all-files
```

See [docs/development.md](docs/development.md) for details.

## History

GenMock was developed around 2008 as a streamlined, Maven-ized replacement
for the earlier SmartMock project. It dropped SmartMock's `javax.mock`
standardization layer to focus purely on a reliable, well-tested mock core.
It is a single-author experiment and is not actively maintained.

## License

Apache License 2.0 — see [LICENSE](LICENSE).

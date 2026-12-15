> **Archive notice:** This project is an archive of experiments from 20+ years
> ago. It is not a mature project, is not maintained, and is provided as-is
> for historical reference.
>
> **Legal notice:** This project is **not legally cleared for open-sourcing**.
> Any license file in this repository is historical and does not grant rights
> of reuse.

# Smartwerkz GenMock

A Java mock framework providing **mock proxy creation**, **extensive
logging**, and **test setup support**.

## Features

- **Record/replay/verify** lifecycle — same model as EasyMock/JMock
- **`IMockBehaviour` hooks** — inject custom callbacks before and after
  mocked method invocations
- **Detailed logging** — understand exactly what your mocks do during tests
- Zero external dependencies

## History

Developed around **2008** by Mike Haller as a streamlined, Maven-ized
replacement for his earlier **SmartMock** project (see `github.com/mikehaller/smartmock`).

GenMock dropped SmartMock's ambitious `javax.mock` standardization layer
and the ObjectGraphDiff comparison engine to focus purely on a reliable,
well-tested mock core with CI (Continuum, Cobertura, PMD, FindBugs).

## Building

Requires Java 17+ and Maven:

```sh
mvn package
```

## License

Apache License 2.0 — see [LICENSE](LICENSE).

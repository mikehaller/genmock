# GenMock usage guide

## The record / replay / verify lifecycle

A `GenMock` instance manages one or more mocks and a single global mode:

1. **Recording** (the default): every call on a mock proxy is recorded as
   an *expected* call. Calls return `null` (or `0` for `int`) unless a
   return value was explicitly set.
2. **Replay**: call `genMock.replay()` once. Now every call on a mock is
   recorded as an *actual* call and the matching expected return value is
   returned.
3. **Verify**: call `genMock.verify()` after the code under test has run.
   It fails if the recorded expectations were not met.

> Note: the mode is shared by all mocks of one `GenMock` instance, unlike
> per-mock modes in EasyMock. Create one `GenMock` per test.

## Recording calls and setting return values

```java
GenMock genMock = new GenMock();
SomeDAO dao = genMock.createMock(SomeDAO.class);

dao.findByName("alice");                       // expect this call ...
genMock.addExpectedReturnValue(dao, someUser); // ... to return someUser

genMock.replay();
User result = codeUnderTest.run(dao);

genMock.verify();
assertEquals(someUser, result);
```

`addExpectedReturnValue(mock, value, true)` round-trips the value through
serialization first, so the mock returns an independent copy on every call.

## Verification and exceptions

- `MockVerifyException` — the number of expected and actual calls differs.
- `MockWrongMethodCallException` — a call happened with unexpected
  arguments; the message contains a deep comparison of the differing
  properties.

## Argument matching

Recorded arguments are compared with `equals()`, falling back to a deep
bean-property comparison for user types. For convenience, `Date`,
`java.sql.Date`, and `Calendar` values are ignored during comparison.
Arguments are defensively copied via serialization when recorded.

## Logging

Every mock invocation is traced: mode, mocked interface, method, arguments,
and return values are written to standard output with a monotonic counter,
so test runs double as a transcript of mock interactions.

## Limitations

- Only **interfaces** can be mocked (JDK dynamic proxies); classes cannot.
- Only `int` gets a default return value in recording mode; other primitive
  return types will fail with a `NullPointerException` on unboxing unless a
  return value is set.
- `IMockBehaviour` exists as an extension point for intercepting
  invocations, but it is not wired into the core yet.

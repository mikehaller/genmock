package com.smartwerkz.genmock;

public class MockWrongMethodCallException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public MockWrongMethodCallException(MethodWrapper expected,
			MethodWrapper actual) {
		super(buildMessage(expected, actual));
	}

	private static String buildMessage(MethodWrapper expected,
			MethodWrapper actual) {
		final StringBuilder sb = new StringBuilder();
		sb.append("Wrong Method Call:\n");
		sb.append(expected.compareArguments(actual));
		return sb.toString();
	}

}

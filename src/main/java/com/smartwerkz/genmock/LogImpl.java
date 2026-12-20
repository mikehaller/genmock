package com.smartwerkz.genmock;

import java.util.concurrent.atomic.AtomicLong;

class LogImpl implements Log {

	private final String clazzName;

	private static final AtomicLong counter = new AtomicLong();

	public LogImpl(final Class<?> clazz) {
		if (clazz != null) {
			clazzName = clazz.getName();
		} else {
			clazzName = "Unknown";
		}
	}

	public void warn(final String message) {
		print("WARN", message);
	}

	private void print(final String prefix, final String message) {
		final StringBuilder sb = new StringBuilder();
		sb.append(counter.getAndIncrement());
		sb.append(": ");
		sb.append(prefix);
		sb.append(": ");
		sb.append(clazzName);
		sb.append(": ");
		sb.append(message);
		System.out.println(sb);
	}

	public void error(final String message) {
		print("ERROR", message);
	}

	public void debug(final String message) {
		print("DEBUG", message);
	}

	public boolean isDebugEnabled() {
		return true;
	}

}

/*
 * Copyright 2008-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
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

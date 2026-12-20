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

/**
 * Thrown when a mocked method was called with unexpected arguments.
 */
public class MockWrongMethodCallException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Creates the exception.
	 *
	 * @param expected
	 *            the recorded method call
	 * @param actual
	 *            the call that actually happened
	 */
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

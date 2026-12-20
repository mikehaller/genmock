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

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

final class MockDetails {

	private static final Log log = Factory.newLog(MockDetails.class);

	private final GenMock genMock;
	private final Class<?> mockedInterface;

	private final List<MethodWrapper> actualMethodCalls = new ArrayList<MethodWrapper>();
	private final List<MethodWrapper> expectedMethodCalls = new ArrayList<MethodWrapper>();

	/**
	 * Creates the tracking details for a mock.
	 *
	 * @param genMock
	 *            the owning GenMock instance
	 * @param mockedInterface
	 *            the interface being mocked
	 */
	MockDetails(GenMock genMock, Class<?> mockedInterface) {
		this.genMock = genMock;
		this.mockedInterface = mockedInterface;
	}

	public long getActualMethodCalls() {
		return actualMethodCalls.size();
	}

	public long getExpectedMethodCalls() {
		return expectedMethodCalls.size();
	}

	public Class<?> getMockedInterface() {
		return mockedInterface;
	}

	protected void addExpectedMethodCall(Method method, Object[] args) {
		expectedMethodCalls.add(new MethodWrapper(this.genMock, method, args));
	}

	public void addActualMethodCall(Method method, Object[] args) {
		actualMethodCalls.add(new MethodWrapper(this.genMock, method, args));
	}

	/**
	 * Verifies that the actual method calls match the recorded ones.
	 *
	 * @throws MockVerifyException
	 *             when the mock was not called correctly
	 */
	public void verify() {
		if (expectedMethodCalls.size() != actualMethodCalls.size()) {
			final String message = "Number of method calls differ between expected ("
					+ expectedMethodCalls.size()
					+ ") and actual ("
					+ actualMethodCalls.size() + ") for " + mockedInterface;
			log.error(message);
			throw new MockVerifyException(message);
		}
		for (int i = 0; i < expectedMethodCalls.size(); i++) {
			MethodWrapper expected = expectedMethodCalls.get(i);
			if (expected.isIgnoreArguments()) {
				log
						.warn("Method call is set to ignore arguments. Will not verify #"
								+ i);
				continue;
			}
			MethodWrapper actual = actualMethodCalls.get(i);
			if (!expected.equals(actual)) {
				log.error("Wrong Method calls for method: " + expected);
				throw new MockWrongMethodCallException(expected, actual);
			}
		}
	}

	public void verifyLatestMethodCall() {
		if (actualMethodCalls.size() < 1) {
			throw new IllegalStateException(
					"No actual method calls yet, nothing to verify.");
		}
		int i = actualMethodCalls.size() - 1;
		MethodWrapper expected = expectedMethodCalls.get(i);
		if (expected.isIgnoreArguments()) {
			log
					.warn("Latest method call is set to ignore arguments. Will not verify.");
			return;
		}
		MethodWrapper actual = actualMethodCalls.get(i);
		if (!expected.equals(actual)) {
			log.error("Wrong Method calls");
			throw new MockWrongMethodCallException(expected, actual);
		}
	}

	public MethodWrapper getLastExpectedMethodCall() {
		return expectedMethodCalls.get(expectedMethodCalls.size() - 1);
	}

	public Object getExpectedReturnValue() {
		if (expectedMethodCalls.size() == 0) {
			throw new GenMockException("No expected method calls");
		}
		if (actualMethodCalls.size() == 0) {
			throw new GenMockException("No actual method calls");
		}
		if (actualMethodCalls.size() > expectedMethodCalls.size()) {
			throw new GenMockException(
					"More actual method calls than expected method calls");
		}
		return expectedMethodCalls.get(actualMethodCalls.size() - 1)
				.getExpectedReturnValue();
	}
}

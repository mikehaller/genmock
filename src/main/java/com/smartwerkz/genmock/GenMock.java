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

import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Same as EasyMock, but with additional logging.
 * 
 * @author Mike Haller
 */
public final class GenMock implements InvocationHandler {

	private static final Log log = Factory.newLog(GenMock.class);

	private final Map<Object, MockDetails> mocks = new IdentityHashMap<Object, MockDetails>();

	private Mode currentMode = Mode.RECORDING;

	/**
	 * Creates a new mock for the given interface.
	 *
	 * @param <T>
	 *            the interface to mock
	 * @param clazz
	 *            the interface class to mock
	 * @return a new mock object
	 */
	@SuppressWarnings("unchecked")
	public <T> T createMock(final Class<T> clazz) {
		final Object mock = Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class[] { clazz }, this);
		final MockDetails mockDetails = new MockDetails(this, clazz);
		mocks.put(mock, mockDetails);
		return (T) mock;
	}

	/**
	 * Performs a deep array comparison with equals(), but ignores Dates and
	 * Calendars.
	 *
	 * @param args
	 *            base array
	 * @param args2
	 *            array to compare with
	 * @return true if both arrays contain the same data (deep compare); Date
	 *         objects are ignored for convenience
	 */
	public boolean deepArrayEqualsIgnoringDates(Object[] args, Object[] args2) {
		for (int i = 0; i < args.length; i++) {
			Object object = args[i];
			Object other = args2[i];
			if (object == null && other == null) {
				continue;
			}
			if (object.getClass().isArray()) {
				if (!deepArrayEqualsIgnoringDates((Object[]) object,
						(Object[]) other)) {
					return false;
				}
				continue;
			}
			// Ignore date values
			if (object instanceof java.util.Date) {
				continue;
			}
			if (object instanceof java.sql.Date) {
				continue;
			}
			if (object instanceof java.util.Calendar) {
				continue;
			}
			if (object.getClass().getName().startsWith("java")
					|| object.getClass().isPrimitive()) {
				if (!object.equals(other)) {
					return false;
				}
			} else {
				if (!deepEqualsIgnoringDates(object, other)) {
					return false;
				}
			}
		}
		return true;
	}

	private boolean deepEqualsIgnoringDates(Object object, Object other) {
		try {
			BeanInfo beanInfo = Introspector.getBeanInfo(object.getClass());
			PropertyDescriptor[] propertyDescriptors = beanInfo
					.getPropertyDescriptors();
			for (PropertyDescriptor propertyDescriptor : propertyDescriptors) {
				if ("class".equals(propertyDescriptor.getName())) {
					continue;
				}
				Method readMethod = propertyDescriptor.getReadMethod();
				if (readMethod == null) {
					continue;
				}
				Object expectedValue = readMethod.invoke(object, new Object[0]);
				Object actualValue = readMethod.invoke(other, new Object[0]);
				if (expectedValue == null && actualValue == null) {
					continue;
				}
				if (safeEqual(expectedValue, actualValue)) {
					// Ignore stuff which is probably changing all the time
					if (propertyDescriptor.getPropertyType().isAssignableFrom(
							java.util.Date.class)) {
						log.debug("Ignoring Dates in equal check");
						continue;
					}
					if (propertyDescriptor.getPropertyType().isAssignableFrom(
							java.sql.Date.class)) {
						log.debug("Ignoring Dates in equal check");
						continue;
					}
					if (propertyDescriptor.getPropertyType().isAssignableFrom(
							java.util.Calendar.class)) {
						log.debug("Ignoring Dates in equal check");
						continue;
					}
					return false;
				}
			}
		} catch (IntrospectionException e) {
			log.warn("Error inspecting beans");
		} catch (IllegalArgumentException e) {
			log.warn("Error inspecting beans");
		} catch (IllegalAccessException e) {
			log.warn("Error inspecting beans");
		} catch (InvocationTargetException e) {
			log.warn("Error inspecting beans");
		}
		return true;
	}

	private boolean safeEqual(Object expectedValue, Object actualValue) {
		return expectedValue != null && actualValue != null
				&& !expectedValue.equals(actualValue);
	}

	/**
	 * Internal only. Handles every invocation on a mock proxy.
	 *
	 * @param proxy
	 *            the mock proxy the method was called on
	 * @param method
	 *            the mocked method that was called
	 * @param args
	 *            the arguments of the call
	 * @return in recording mode the default return value, in replay mode the
	 *         expected return value recorded earlier
	 * @throws GenMockException
	 *             if more calls happened than were recorded
	 * @throws IllegalStateException
	 *             if the instance is in an invalid mode
	 * @throws Throwable
	 *             if the invocation cannot be processed
	 */
	public Object invoke(final Object proxy, final Method method,
			final Object[] args) throws Throwable {
		final MockDetails mockDetails = mocks.get(proxy);
		if (log.isDebugEnabled()) {
			if (currentMode == Mode.RECORDING) {
				log.debug("Method call encountered: #"
						+ mockDetails.getExpectedMethodCalls());
			} else if (currentMode == Mode.REPLAYING) {
				log.debug("Method call encountered: #"
						+ mockDetails.getActualMethodCalls());
			}
			log.debug("\tCurrent Mode:\t" + currentMode);
			log.debug("\tMocked Interface:\t"
					+ mockDetails.getMockedInterface().getSimpleName() + " / "
					+ mockDetails.getMockedInterface());
			log
					.debug("\tMocked Method :\t" + method.getName() + " / "
							+ method);
			if (args != null) {
				log.debug("\tArguments:");
				for (Object arg : args) {
					log.debug("\t\t[" + arg + "]");
				}
			}
		}
		// If in recording mode
		if (currentMode == Mode.RECORDING) {
			mockDetails.addExpectedMethodCall(method, args);
			// TODO: If return value is a primitive type, proxies are required
			// to return something
			Class<?> returnType = method.getReturnType();
			if (returnType.isPrimitive()) {
				log.debug("Returning default value while in recording mode: "
						+ returnType);
				if (returnType == int.class) {
					return Integer.valueOf(0);
				}
			}
			return null;
		} else if (currentMode == Mode.REPLAYING) {
			mockDetails.addActualMethodCall(method, args);
			if (mockDetails.getExpectedMethodCalls() < mockDetails
					.getActualMethodCalls()) {
				throw new GenMockException(
						"Less expected method calls than actual method calls. You need to add a method call before the replay() command.");
			}
			Class<?> returnType = method.getReturnType();
			if (returnType == void.class) {
				log.debug("\tMethod without return value (void return type)");
				return null;
			}
			final Object returnValue = mockDetails.getExpectedReturnValue();
			if (returnValue == null) {
				log
						.warn("Attention: No explicit return value, might be hard to find when primitives are used (default values, autoboxing)");
			}
			if (returnValue != null && log.isDebugEnabled()) {
				log.debug("Returning instance " + returnValue.hashCode() + ": "
						+ returnValue);
			}
			if (returnValue == null) {
				log.debug("Returning null");
			}
			return returnValue;
		}
		throw new IllegalStateException(
				"Neither in recording mode nor on replay mode.");
	}

	/**
	 * Switches from recording mode to replay mode.
	 *
	 * @throws IllegalStateException
	 *             if not previously in recording mode
	 */
	public void replay() {
		if (currentMode == Mode.RECORDING) {
			currentMode = Mode.REPLAYING;
		} else {
			throw new IllegalStateException("Previously not in recording mode");
		}
	}

	/**
	 * Verifies that all mocks of this instance were called exactly as recorded.
	 *
	 * @throws IllegalStateException
	 *             if not in replay mode
	 * @throws MockVerifyException
	 *             if the number of method calls differs
	 * @throws MockWrongMethodCallException
	 *             if a method was called with unexpected arguments
	 */
	public void verify() {
		if (currentMode != Mode.REPLAYING) {
			throw new IllegalStateException("Must be in replay mode");
		}
		// All mocks must have been called
		final Collection<MockDetails> mockDetails = mocks.values();
		for (final MockDetails mockDetail : mockDetails) {
			log.debug("Verifying: " + mockDetail);
			mockDetail.verify();
		}
	}

	/**
	 * Returns the number of calls actually recorded for a mock in replay mode.
	 *
	 * @param object
	 *            the mock
	 * @return the number of actual method calls
	 */
	public long getActualMethodCalls(final Object object) {
		final MockDetails mockDetails = mocks.get(object);
		return mockDetails.getActualMethodCalls();
	}

	/**
	 * Returns the number of expected calls recorded for a mock.
	 *
	 * @param object
	 *            the mock
	 * @return the number of expected method calls
	 */
	public long getExpectedMethodCalls(final Object object) {
		final MockDetails mockDetails = mocks.get(object);
		return mockDetails.getExpectedMethodCalls();
	}

	/**
	 * Sets the return value for the last expected method call.
	 *
	 * @param object
	 *            the mock
	 * @param returnValue
	 *            the value the mocked method should return
	 * @throws IllegalStateException
	 *             if not in recording mode
	 */
	public void addExpectedReturnValue(final Object object,
			final Object returnValue) {
		addExpectedReturnValue(object, returnValue, false);
	}

	/**
	 * Sets the return value for the last expected method call, optionally
	 * round-tripping it through serialization to obtain an independent copy.
	 *
	 * @param object
	 *            the mock
	 * @param returnValue
	 *            the value the mocked method should return
	 * @param serialize
	 *            if true, the return value is serialized and deserialized first
	 * @throws IllegalStateException
	 *             if not in recording mode
	 */
	public void addExpectedReturnValue(final Object object,
			final Object returnValue, boolean serialize) {
		if (currentMode != Mode.RECORDING) {
			throw new IllegalStateException("Must be in recording mode");
		}
		final MockDetails mockDetails = mocks.get(object);
		MethodWrapper methodWrapper = mockDetails.getLastExpectedMethodCall();
		if (serialize) {
			methodWrapper
					.setExpectedReturnValue(deserialize(serialize(returnValue)));
		} else {
			methodWrapper.setExpectedReturnValue(returnValue);
		}
		if (log.isDebugEnabled()) {
			log
					.debug("Setting return value instance "
							+ returnValue.hashCode());
		}
	}

	static byte[] serialize(final Object object) {
		final ByteArrayOutputStream baos = new ByteArrayOutputStream();
		try {
			final ObjectOutputStream oos = new ObjectOutputStream(baos);
			oos.writeObject(object);
			oos.close();
			return baos.toByteArray();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	static Object deserialize(final byte[] bytes) {
		final ByteArrayInputStream baos = new ByteArrayInputStream(bytes);
		try {
			final ObjectInputStream oos = new ObjectInputStream(baos);
			return oos.readObject();
		} catch (IOException e) {
			throw new RuntimeException(e);
		} catch (ClassNotFoundException e) {
			throw new RuntimeException(e);
		}
	}

	void ignoreArguments(final Object object) {
		if (currentMode != Mode.RECORDING) {
			throw new IllegalStateException("Must be in recording mode");
		}
		final MockDetails mockDetails = mocks.get(object);
		MethodWrapper methodWrapper = mockDetails.getLastExpectedMethodCall();
		methodWrapper.setIgnoreArguments(true);
		if (log.isDebugEnabled()) {
			log.debug("Ignoring the arguments on the last method call for: "
					+ methodWrapper);
		}
	}
}

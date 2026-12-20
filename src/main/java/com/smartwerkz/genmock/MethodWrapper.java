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
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;

final class MethodWrapper {

	private static final Log log = Factory.newLog(MethodWrapper.class);

	private final GenMock genMock;
	private final Method method;
	private final Object[] args;
	private Object expectedReturnValue;
	private boolean ignoreArguments;

	public MethodWrapper(GenMock genMock, Method method, Object[] args) {
		this.genMock = genMock;
		this.method = method;
		this.args = (Object[]) GenMock.deserialize(GenMock.serialize(args));
	}

	@Override
	public int hashCode() {
		int result = 1;
		result = 31 * result + Arrays.hashCode(args);
		result = 31 * result + ((method == null) ? 0 : method.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		final MethodWrapper other = (MethodWrapper) obj;
		if (method == null) {
			if (other.method != null)
				return false;
		} else if (!method.equals(other.method))
			return false;
		if (!Arrays.equals(args, other.args)
				&& !this.genMock.deepArrayEqualsIgnoringDates(args, other.args)) {
			return false;
		}
		return true;
	}

	public Method getMethod() {
		return method;
	}

	public Object[] getArgs() {
		return args;
	}

	public String compareArguments(final MethodWrapper actual) {
		if (args == null || args.length == 0) {
			final StringBuilder sb = new StringBuilder();
			sb.append("Expected call to method ");
			sb.append(getMethod().getName());
			sb.append(", but got call to method ");
			sb.append(actual.getMethod().getName());
			sb.append(" (no arguments)");
			return sb.toString();
		}
		final StringBuilder sb = new StringBuilder();
		Class<?>[] parameterTypes = getMethod().getParameterTypes();
		for (int i = 0; i < args.length; i++) {
			Object expectedArg = args[i];
			Object actualArg = null;
			if (actual.getArgs() != null && actual.getArgs().length > i) {
				actualArg = actual.getArgs()[i];
			}
			if (expectedArg == null && actualArg == null) {
				continue;
			}
			if (expectedArg.equals(actualArg)) {
				continue;
			}
			sb.append(parameterTypes[i].getSimpleName());
			sb.append(":\t[");
			sb.append(expectedArg);
			sb.append("] => [");
			sb.append(actualArg);
			sb.append("]");
			sb.append("\n");
			if (!parameterTypes[i].isPrimitive()
					&& !parameterTypes[i].getName().startsWith("java")) {
				sb.append(deepCompareObjects(expectedArg, actualArg));
			}
		}
		return sb.toString();
	}

	private String deepCompareObjects(final Object expected, final Object actual) {
		final StringBuilder sb = new StringBuilder();
		try {
			BeanInfo beanInfo = Introspector.getBeanInfo(expected.getClass());
			PropertyDescriptor[] propertyDescriptors = beanInfo
					.getPropertyDescriptors();
			for (PropertyDescriptor propertyDescriptor : propertyDescriptors) {
				if ("class".equals(propertyDescriptor.getName())) {
					continue;
				}
				Method readMethod = propertyDescriptor.getReadMethod();
				Object expectedValue = readMethod.invoke(expected,
						new Object[0]);
				Object actualValue = readMethod.invoke(actual, new Object[0]);
				if (expectedValue == null && actualValue == null) {
					continue;
				}
				if (expectedValue != null && actualValue != null) {
					if (expectedValue.equals(actualValue)) {
						continue;
					}
					if (expectedValue.toString().equals(actualValue.toString())) {
						sb
								.append("Attention! Following property's toString() produces same output, but equals() returns false. Indication for hidden information:");
					}
				}
				sb.append(expected.getClass().getSimpleName());
				sb.append(".");
				sb.append(propertyDescriptor.getName());
				sb.append("\n\tExpected: [");
				sb.append(expectedValue);
				sb.append("]\n\tActual: [");
				sb.append(actualValue);
				sb.append("]\n");
				if (isUserType(propertyDescriptor)) {
					sb.append(deepCompareObjects(expectedValue, actualValue));
				}
				if (safeEquals(expectedValue, actualValue)) {
					sb.append("\t");
					sb.append(deepCompareObjects(expectedValue, actualValue));
				}
			}
		} catch (IntrospectionException e) {
			log.warn("Error inspecting beans: " + expected);
		} catch (IllegalArgumentException e) {
			log.warn("Error inspecting beans: " + expected);
		} catch (IllegalAccessException e) {
			log.warn("Error inspecting beans: " + expected);
		} catch (InvocationTargetException e) {
			log.warn("Error inspecting beans: " + expected);
		}
		return sb.toString();
	}

	private boolean safeEquals(Object expectedValue, Object actualValue) {
		return expectedValue != null && actualValue != null
				&& expectedValue.toString().equals(actualValue.toString());
	}

	private boolean isUserType(PropertyDescriptor propertyDescriptor) {
		return !propertyDescriptor.getPropertyType().isPrimitive()
				&& !propertyDescriptor.getPropertyType().getName().startsWith(
						"java");
	}

	protected void setExpectedReturnValue(Object expectedReturnValue) {
		this.expectedReturnValue = expectedReturnValue;
	}

	protected Object getExpectedReturnValue() {
		return expectedReturnValue;
	}

	public void setIgnoreArguments(boolean ignoreArguments) {
		this.ignoreArguments = ignoreArguments;
	}

	public boolean isIgnoreArguments() {
		return ignoreArguments;
	}

}

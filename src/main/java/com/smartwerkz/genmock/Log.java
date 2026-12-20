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
 * Logging abstraction used to trace mock behavior.
 */
public interface Log {

	/**
	 * Logs a warning.
	 *
	 * @param message
	 *            the message to log
	 */
	void warn(String message);

	/**
	 * Logs an error.
	 *
	 * @param message
	 *            the message to log
	 */
	void error(String message);

	/**
	 * Logs a debug message.
	 *
	 * @param message
	 *            the message to log
	 */
	void debug(String message);

	/**
	 * Returns whether debug logging is enabled.
	 *
	 * @return true if debug messages should be logged
	 */
	boolean isDebugEnabled();

}

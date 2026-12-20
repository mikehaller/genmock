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
package org.exampleapp;

import java.math.BigDecimal;

public class ClassUnderTest {

	private final ILegacySystem tobeMocked;

	public ClassUnderTest(ILegacySystem tobeMocked) {
		this.tobeMocked = tobeMocked;
	}
	
	public void performSomeOperationsOnTheMock() {
		tobeMocked.calculateSomething(1, new BigDecimal("5"));
		ParameterObject aParameter = new ParameterObject();
		aParameter.setId(Long.valueOf(tobeMocked.hashCode()));
		tobeMocked.changeParameter(aParameter);
		tobeMocked.doSomethingWithoutArguments();
	}
	
}

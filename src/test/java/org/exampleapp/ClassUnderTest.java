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

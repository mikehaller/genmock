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
 * Interface for behaviours which are invoked before or after a mocked method is or has been called.
 * 
 * <p>
 * Implementations are attached to a mock.
 * 
 * @author Mike Haller
 */
public interface IMockBehaviour
{

   /**
    * Called for every invocation on the attached mock.
    *
    * @param mockedObject
    *            the mock the method was called on
    * @param method
    *            the recorded method call
    * @param mockDetails
    *            the tracking details of the mock
    */
   public void onInvocation(Object mockedObject, MethodWrapper method, MockDetails mockDetails);
}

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

import static org.junit.Assert.assertEquals;

import org.exampleapp.ILegacySystem;
import org.exampleapp.MyLegacyClient;
import org.exampleapp.ParameterObject;
import org.junit.Assert;
import org.junit.Test;

public class ExamplesTest
{

   @Test
   public void legacySystem() throws Exception
   {

      // Test Setup
      GenMock genMock = new GenMock();
      ILegacySystem legacySystem = genMock.createMock( ILegacySystem.class );
      legacySystem.doSomethingWithoutArguments();

      genMock.replay();

      MyLegacyClient cut = new MyLegacyClient();
      cut.legacySystem = legacySystem;

      cut.doesSomething();

      genMock.verify();
   }

   @Test
   public void legacySystemGenMockVerifies() throws Exception
   {

      // Test Setup
      GenMock genMock = new GenMock();
      ILegacySystem legacySystem = genMock.createMock( ILegacySystem.class );
      legacySystem.doSomethingWithoutArguments();

      genMock.replay();

      MyLegacyClient cut = new MyLegacyClient();
      cut.legacySystem = legacySystem;

      try
      {
         genMock.verify();
         Assert.fail( "MockVerifyException expected" );
      }
      catch( MockVerifyException expected )
      {
         Assert.assertEquals(
                              "Number of method calls differ between expected (1) and actual (0) for interface org.exampleapp.ILegacySystem",
                              expected.getMessage() );
      }
   }

   /**
    * Shows how to use Behaviour Adapter to add behaviour to Mocks, such as modifying a by-reference
    * parameter.
    * 
    * @throws Exception
    */
   @Test
   public void behaviourAdapter() throws Exception
   {
      GenMock genMock = new GenMock();
      ILegacySystem legacySystem = genMock.createMock( ILegacySystem.class );
      final ParameterObject parameter = new ParameterObject();
      parameter.setId( 1L );
      legacySystem.changeParameter( parameter );
//      genMock.addAfterBehaviour( legacySystem, new IMockBehaviour() );
      genMock.replay();

      MyLegacyClient cut = new MyLegacyClient();
      cut.legacySystem = legacySystem;

      ParameterObject parameter2 = cut.callChangeParameter( parameter );
//      assertEquals( 2L, parameter2.getId() );

      genMock.verify();

   }

}

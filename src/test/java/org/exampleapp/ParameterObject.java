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

/**
 * An example mutable object.
 * 
 * @author Mike Haller
 */
public class ParameterObject implements java.io.Serializable
{

   private static final long serialVersionUID = 1L;


   private Long id;

   public Long getId()
   {
      return this.id;
   }

   public void setId( Long aId )
   {
      this.id = aId;
   }

   // equals intentionally not implemented to simulate objects without equals
   // and use own equals-adapter in GenMock for such parameters

}

package org.exampleapp;

import java.math.BigDecimal;

public class MyLegacyClient
{

   public ILegacySystem legacySystem;

   public void doesSomething()
   {
      this.legacySystem.doSomethingWithoutArguments();
   }

   public int calculateIt( int a, BigDecimal b )
   {
      return this.legacySystem.calculateSomething( a, b );
   }

   public ParameterObject callChangeParameter( ParameterObject aParameter )
   {
      this.legacySystem.changeParameter( aParameter );
      return aParameter;
   }

}

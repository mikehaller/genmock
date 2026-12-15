package org.exampleapp;

import java.math.BigDecimal;

public interface ILegacySystem
{

   public void doSomethingWithoutArguments();

   public int calculateSomething( int a, BigDecimal b );

   /**
    * Changes the ID of the parameter
    * @param aParameter
    */
   public void changeParameter( ParameterObject aParameter );

}

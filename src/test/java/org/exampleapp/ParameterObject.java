package org.exampleapp;

/**
 * An example mutable object.
 * 
 * @author Mike Haller
 */
public class ParameterObject
{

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

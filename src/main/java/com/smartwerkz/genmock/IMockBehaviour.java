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

   public void onInvocation(Object mockedObject, MethodWrapper method, MockDetails mockDetails);
}

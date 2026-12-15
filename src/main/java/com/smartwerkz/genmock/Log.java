package com.smartwerkz.genmock;

public interface Log {

	void warn(String message);

	void error(String message);

	void debug(String message);

	boolean isDebugEnabled();

}

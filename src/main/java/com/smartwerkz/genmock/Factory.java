package com.smartwerkz.genmock;

final class Factory {

	public static Log newLog(Class<?> clazz) {
		return new LogImpl(clazz);
	}

}

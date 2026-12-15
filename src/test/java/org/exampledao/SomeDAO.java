package org.exampledao;

public interface SomeDAO {

	void insert(SomeDTO dto);
	
	void delete(Long pk);
	
	void delete(SomeDTO dto);
	
}

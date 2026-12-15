package com.smartwerkz.genmock;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.Ignore;
import org.junit.Test;

public class UsageExperimentTest {

	@Ignore("Junk placeholder test (~2004): the body is new BigDecimal(\"lots\"), which can never parse. Kept for the archive; disabled so the build is green.")
	@Test
	public void testCtrlShiftSpace() throws Exception {
		BigDecimal loan = new BigDecimal("lots");
	}

}

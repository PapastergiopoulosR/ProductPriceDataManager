package testControllermethods;
import dto.YearDTO;
import java.util.List;
import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class testForUC1 {
	private controller.ControllerImplementation c;

	@Before
	public void setUp() throws Exception {
		c = new controller.ControllerImplementation();
		String iniPath= "src/main/resources/config/config.ini";
		if(iniPath==null || iniPath.trim().isEmpty()) {
			throw new IllegalArgumentException("iniPath error");
		}
		c.initializeFromIni(iniPath, "\t");
	}

	@Test
	public void testForUC1_HappyDay() throws Exception{
		
		String inipath= "src/main/resources/config/config.ini";
		int A = c.initializeFromIni(inipath, "\t");
		assertTrue(A>0);
		List<YearDTO> allYears = c.reportAllYearsAllProductPrices();
		assertNotNull(allYears); // an einai null bgazei error
		assertFalse(allYears.isEmpty()); // an einai kenh bgazei error 
		
	}
	
	@Test
	public void testForUC1_RainyDay() throws Exception{
		try {
		String kenoIniPath="";
		c.initializeFromIni(kenoIniPath, "\t");
	   }catch(IllegalArgumentException e) {   // epeidi sto initializeFromIni petame IllegalArgumentException to pianoume me try catch
	   }
	}
	
}

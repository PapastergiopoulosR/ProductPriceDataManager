package testControllermethods;
import java.util.List;
import dto.CategoryHighlightDTO;
import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class testForUC6 {
	private controller.ControllerImplementation c;

	@Before
	public void setUp() throws Exception {
		c = new controller.ControllerImplementation();
		String iniPath = "src/main/resources/config/config.ini";
		c.initializeFromIni(iniPath, "\t");
	}

	@Test
	public void testForUC6_HappyDay() throws Exception{
		String katigoriaEnergy= "Energy";
		List<CategoryHighlightDTO> highlights = c.reportCategoryHighlights(katigoriaEnergy); // highlights gia thn kathgoria energy
		assertNotNull(highlights); 
		assertFalse(highlights.isEmpty());
		
		for(CategoryHighlightDTO h: highlights) { // kathe seira tis lista einai sosta simpliromeni
			assertTrue(h.getYear()>0);  // to year>0
			assertNotNull(h.getProduct()); // to proion na min einai null
			assertFalse(h.getProduct().trim().isEmpty()); //to proion na min einai keno
			
			assertNotNull(h.getHeadline()); // na min einai null to headline
			assertFalse(h.getHeadline().trim().isEmpty()); // na min einai keno to headline
		}
	}
	
	@Test
	public void testForUC6_RainyDay() throws Exception{
		String akurhkatigoria= "akurhkatigoria";
		
		try {
			List<CategoryHighlightDTO> highlights = c.reportCategoryHighlights(akurhkatigoria);
			
			if(highlights!=null) {
				assertTrue(highlights.isEmpty());
			}
		}catch (IllegalArgumentException e) {
			
		}
	}

}

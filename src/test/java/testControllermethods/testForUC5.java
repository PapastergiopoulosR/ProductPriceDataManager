package testControllermethods;
import java.util.List;
import dto.ProductHighlightDTO;
import dto.ProductDTO;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class testForUC5 {
	private controller.ControllerImplementation c;

	@Before
	public void setUp() throws Exception {
		c = new controller.ControllerImplementation();
		String iniPath = "src/main/resources/config/config.ini";
		c.initializeFromIni(iniPath, "\t");
	}

	@Test
	public void testForUC5_HappyDay() throws Exception{
		List<ProductDTO> allProducts = c.listProducts();  // lista olon ton proionton
		assertNotNull(allProducts);  // na min einai null h lista
		assertFalse(allProducts.isEmpty());  // na min einai keni h lista
		
		ProductDTO chosenProduct= null;
		List<ProductHighlightDTO> highlights = null;
		
		for(ProductDTO p : allProducts) {  // ena apo ola ta proionta
			List<ProductHighlightDTO> h = c.reportProductHighlights(p.getName());
			if(h!=null && !h.isEmpty()) {  // briskoume proion pou exei highlights
				chosenProduct = p;
				highlights = h;
				break;
			}
		}
		
		assertNotNull(chosenProduct); // gia na exoyme toylaxiston ena proion me highlight
		assertNotNull(highlights);  // gia na exei mesa ta highlights enos toulaxiston proiontos
		assertFalse(highlights.isEmpty());
		
		for(ProductHighlightDTO A : highlights) {
			assertTrue(A.getYear()>0); // to etos tou highlight na einai >0
			assertNotNull(A.getHeadline()); // na min exei Null Headline
			
		}
	}
	
	@Test
	public void testForUC5_RainyDay() throws Exception{
		String anuparktoProion= "anuparktoProion";
		
		try {
			c.reportProductHighlights(anuparktoProion);
		}catch(IllegalArgumentException e) {
			
		}
	}

}

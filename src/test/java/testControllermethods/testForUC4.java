package testControllermethods;

import java.util.List;
import dto.ProductDTO;
import dto.MeasurementDTO;
import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;


public class testForUC4 {
	private controller.ControllerImplementation c;

	@Before
	public void setUp() throws Exception {
		c = new controller.ControllerImplementation();
		String iniPath = "src/main/resources/config/config.ini";
		c.initializeFromIni(iniPath, "\t");
	}

	@Test
	public void testForUC4_HappyDay() throws Exception{
		List<ProductDTO> allProducts = c.listProducts();  //list me ola ta proionta poy brethikan
		assertNotNull(allProducts);  //na min einai Null
		assertFalse(allProducts.isEmpty());  // na min einai adeia dhladh toulaxiston 1
		
		ProductDTO protoProduct = allProducts.get(0);
		String productName = protoProduct.getName();  // pairno to onoma apo to proto proion tis listas
		
		ProductDTO allYearsForProduct = c.getProductMeasurements(productName); //pairno oles ta eti/times gia to proion
		assertNotNull(allYearsForProduct);
		assertEquals(productName, allYearsForProduct.getName());
		assertNotNull(allYearsForProduct.getMeasurements());
		assertFalse(allYearsForProduct.getMeasurements().isEmpty());
		
		int minYear = Integer.MAX_VALUE;
		int maxYear = Integer.MIN_VALUE;
		for(MeasurementDTO m : allYearsForProduct.getMeasurements()) {
			int y = m.getYear();
			if(y< minYear) {
				minYear = y;
			}  // to mikrotero etos
			if(y> maxYear) {
				maxYear = y; // to megalutero etos
			}
		}
		
		ProductDTO filtered = c.filterProductMeasurements(productName, minYear,maxYear); // gia to sugkekrimeno proion thelo tis metriseis gia to sygkkrimeno euros
		
		assertNotNull(filtered);
		assertEquals(productName, filtered.getName());
		assertNotNull(filtered.getMeasurements());
		assertFalse(filtered.getMeasurements().isEmpty());
	}
	
	@Test
	public void testForUC4_RainyDay() throws Exception{
		List<ProductDTO> allProducts = c.listProducts();  //list me ola ta proionta poy brethikan
		assertNotNull(allProducts);  //na min einai Null
		assertFalse(allProducts.isEmpty());  // na min einai adeia dhladh toulaxiston 1
		
		ProductDTO protoProduct = allProducts.get(0);
		String productName = protoProduct.getName();  // pairno to onoma apo to proto proion tis listas
		
		ProductDTO allYearsForProduct = c.getProductMeasurements(productName); //pairno oles ta eti/times gia to proion
		assertNotNull(allYearsForProduct);
		assertEquals(productName, allYearsForProduct.getName());
		assertNotNull(allYearsForProduct.getMeasurements());
		assertFalse(allYearsForProduct.getMeasurements().isEmpty());
		
		int minYear = Integer.MAX_VALUE;
		int maxYear = Integer.MIN_VALUE;
		for(MeasurementDTO m : allYearsForProduct.getMeasurements()) {
			int y = m.getYear();
			if(y< minYear) {
				minYear = y;  // to mikrotero etos
			}  
			if(y> maxYear) {
				maxYear = y; // to megalutero etos
			}
		}
		int wrongMin= maxYear;
		int wrongMax= minYear;
		
		try {
			c.filterProductMeasurements(productName, wrongMin, wrongMax);
		}catch(IllegalArgumentException e) {
			
		}
	}
}

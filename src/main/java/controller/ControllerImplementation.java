package controller;

import java.io.IOException;
import java.util.List;
import java.io.BufferedReader;  
import java.io.FileReader;      
import java.util.ArrayList;     
import java.util.HashMap;       

import dto.CategoryHighlightDTO;
import dto.MeasurementDTO;
import dto.ProductDTO;
import dto.ProductHighlightDTO;
import dto.ProductStatsDTO;
import dto.Top10AppearanceDTO;
import dto.YearDTO;

public class ControllerImplementation implements IController {
	
	private final HashMap<String,String> aliasToTitle = new HashMap<>();
	private final HashMap<String,String> aliasToCategory = new HashMap<>();
	private final HashMap<String,String> titleToAlias = new HashMap<>();
	private final HashMap<Integer,HashMap<String,Double>> pricesbyyear = new HashMap<>();
	private final HashMap<Integer,ArrayList<String>> top10byyear = new HashMap<>();
	private final HashMap<Integer,ArrayList<String>> headlinesbyyear = new HashMap<>();
	private final ArrayList<String> aliasorder=new ArrayList<>();
	private final HashMap<String,String> keyToAlias = new HashMap<>();
	
	private HashMap<String,String> readConfigIniPaths(String path) throws IOException{  // Διαβαζει το .ini(αγνοει σχολια(#,;, κενες γραμμες)/και οτι ειναι σε αγκυλες ) και επιστρεφει HashΜap με ονομα αρχειου και το Path του
		HashMap<String,String> m = new HashMap<>();
		BufferedReader br = null;
		try {
			br = new BufferedReader(new FileReader(path));
			String line;
			while ((line = br.readLine()) != null){
				line= line.trim();
				if (line.isEmpty() || line.startsWith("#") || line.startsWith(";") || line.startsWith("[")) {
					continue;
				}
				String[] parts = line.split("=", 2);
				if(parts.length == 2) {
					String key = parts[0].trim();
					String value =parts[1].trim();
					m.put(key, value);
				}
			}
		}finally {
			if(br != null) {
				br.close();
			}
		}
		return m;
	}
	
	private void load_metadatatsv(String metapath) throws IOException{  // Διαβαζει το αρχειο metadata και γεμιζει τα aliasToTitle, aliasToCategory, titleToAlias και keyToAlias  
		this.aliasToTitle.clear();
		this.aliasToCategory.clear();
		this.titleToAlias.clear();
		this.keyToAlias.clear();
		
		BufferedReader br= null;
		try {
			br= new BufferedReader(new FileReader(metapath));
			String line;
			while((line= br.readLine()) != null) {
				String[] c = line.split("\t", -1);
				if(c.length <3) {
					continue;
				}
				String title = c[0].trim();
				String alias= c[1].trim(); //"san kwdikos proiontos"
				String category= c[2].trim();
				if (alias.length()==0) {
					continue;
				}
				this.aliasToTitle.put(alias, title);
				this.aliasToCategory.put(alias, category);
				if (title.length()>0) {
					this.titleToAlias.put(title.toLowerCase(), alias);
					this.keyToAlias.put(replace(title), alias);
				}
				this.keyToAlias.put(replace(alias), alias);
			}
		}finally {
			if(br != null) {
				br.close();
			}
		}
	}
	
	private int load_datatsv(String datapath, String delimiter) throws IOException{   // delimiter = tab  (gia emas einai to tab giati xwrizontai oi "kathgories" me tab. Episis diabazei to arxeio dedomenon, ftiaxnei ana etos(pricesbyyear) tis times ana proion kai parallhla gemizei tis listes top10byyear kai headlinesbyyear
		this.pricesbyyear.clear();
		this.top10byyear.clear();
		this.headlinesbyyear.clear();
		this.aliasorder.clear();
		
		BufferedReader br= null;
		try {
			br= new BufferedReader(new FileReader(datapath));
			
			String header= br.readLine();
			if(header == null) {
				return 0;
			}
			String[] columns = header.split(delimiter, -1);
			String[] colAliases= new String[columns.length];
			for(int i=1; i<columns.length; i++) {
				String title=columns[i].trim();
				
				if(title.equals("CommodityTop10") || title.equals("News Headline")){
					colAliases[i]=null;
					continue;
				}
				String alias=findAlias(title);
	
				colAliases[i]=alias;
				if(!this.aliasorder.contains(alias)) {
					this.aliasorder.add(alias);
				}
			}
			
			String line;
			while ((line=br.readLine()) != null) {
				String[] c = line.split(delimiter,-1);
				if (c.length == 0) {
					continue;
				}
				
				int year;
				try {
					year= Integer.parseInt(c[0].trim());
				}catch(Exception e) {
					continue;
				}
				
				HashMap<String, Double> row= this.pricesbyyear.get(year);
				if(row == null) {
					row= new HashMap<>();
					this.pricesbyyear.put(year, row);
				}
				
				ArrayList<String> yeartop10= new ArrayList<>();
				ArrayList<String> yearheadlines= new ArrayList<>();
				
				for(int i=1; i<columns.length; i++) {
					if (i>=c.length) {
						continue;
					}
					
					String title = columns[i].trim();
					String valueText= c[i].trim();
					
					if(valueText.length()==0) {
						continue;
					}			
					if (title.equals("CommodityTop10")) {
						String listText= valueText.replace(';',',');
						String[] parts= listText.split(",",-1);
						for(String p: parts) {
							String t= p.trim();
							if(t.length()==0) {
								continue;
							}
							String sh = findAlias(t);
							yeartop10.add(sh);
						}
						continue;
					}
					if(title.equals("News Headline")){
						String[] blocks= valueText.split("\\|",-1);
						for(String p: blocks) {
							String h= p.trim();
							if(!h.isEmpty()) {
								yearheadlines.add(h);
							}else {
								yearheadlines.add("");
							}
						}
						continue;
					}
					
					String alias= colAliases[i];
					if (alias == null) {
						continue;
					}		
					if(valueText.equals("NA") || valueText.equals("na") || valueText.equals("Na") || valueText.equals("nA")) {
						continue;
					}
			
					try {
						double value= Double.parseDouble(valueText);
						row.put(alias, value);
					}catch(Exception e) {
						continue;
					}
				}	
				if(!yeartop10.isEmpty()) {
					this.top10byyear.put(year, yeartop10);
				}
				if(!yearheadlines.isEmpty()) {
					this.headlinesbyyear.put(year, yearheadlines);
				}
			}
		}finally {
			if(br != null) {
				br.close();
			}
		}
		return this.pricesbyyear.size();		
	}
	
	private String Delimiter(String d) { // αν δοθει κενο ή null ή \\t επιστρεφει το \t δηλαδη το tab μας αλλιως το d που δοθηκε. 
		if(d==null) {
			return "\t";
		}
		d=d.trim();
		if(d.length()==0) {
			return "\t";
		}
		if(d.equals("\\t")) {
			return "\t";
		}
		return d;
	}
	
	private String replace(String s) { // χρησιμοποιειται για την κανονικοποιηση του s(δηλαδη αγνοει (,),-,κενα , /) επισης το μετατρεπει σε πεζα γραμματα
		if(s==null) {
			return "";
		}
		s=s.toLowerCase();
		s=s.replace("(", "");
		s=s.replace(")", "");
		s=s.replace("-", "");
		s=s.replace("/", "");
		s=s.replace(" ", "");
		
		return s;
	}
	
	private String findAlias(String t) { // κανονικοποιει το string t μεσω το replace και αν γινει ταιριασμα με alias το επιστρεφει αλλιως βλεπει αν υπαρχει ταιριασμα με κανονικοποιημενο alias ή το αντιστροφω και επιστρεφει το alias αλλιως επιστρεφει t
		String k=replace(t);
		String a=this.keyToAlias.get(k);
		if(a!=null) {
			return a;
		}
		for(String alias: this.aliasToTitle.keySet()) {
			String ka=replace(alias);
			if(k.contains(ka) || ka.contains(k)) {
				return alias;
			}
		}
		return t;
	}
	
	@Override
	public int initializeFromIni(String iniPath, String delimiter) throws IOException {
		// TODO Auto-generated method stub
		delimiter=Delimiter(delimiter);
		if(iniPath==null || iniPath.trim().isEmpty()) {
			throw new IllegalArgumentException("iniPath error");
		}
		if(delimiter==null || delimiter.length()==0) {
			throw new IllegalArgumentException("delimiter error");
		}

		HashMap<String,String> config = readConfigIniPaths(iniPath);
		String dataPath= config.get("dataFile");
		String metadataPath= config.get("metadataFile");
		
		if(dataPath==null || dataPath.trim().isEmpty()) {
			throw new IllegalArgumentException("dataFile missing");
		}
		if(metadataPath==null || metadataPath.trim().isEmpty()) {
			throw new IllegalArgumentException("metadataFile missing");
		}
		
		load_metadatatsv(metadataPath);
		return load_datatsv(dataPath, delimiter);
	}

	@Override
	public void loadFile(String path, String delimiter) throws IOException {
		// TODO Auto-generated method stub
		delimiter=Delimiter(delimiter);
		if(path==null || path.trim().isEmpty()) {
			throw new IllegalArgumentException("path error");
		}
		if(delimiter==null || delimiter.length()==0) {
			throw new IllegalArgumentException("delimiter error");
		}
		
		this.aliasToTitle.clear();
		this.aliasToCategory.clear();
		this.pricesbyyear.clear();
		this.titleToAlias.clear();
		this.top10byyear.clear();
		this.headlinesbyyear.clear();
		this.aliasorder.clear();
		this.keyToAlias.clear();
		
		BufferedReader br= null;
		try {
			br= new BufferedReader(new FileReader(path));
			
			String header= br.readLine();
			if(header == null) {
				throw new IllegalArgumentException("file has no header");
			}
			
			String[] columns = header.split(delimiter, -1);
			for(int i=1; i<columns.length; i++) {
				String title= columns[i].trim();
				if(title.length()==0) {
					continue;
				}
				if(title.equals("CommodityTop10") || title.equals("News Headline")){
					continue;
				}
				
				String alias=title;
				this.aliasToTitle.put(alias,alias);
				this.aliasToCategory.put(alias, "Unknown");
				this.titleToAlias.put(title.toLowerCase(), alias);
				this.keyToAlias.put(replace(title), alias);
				this.keyToAlias.put(replace(alias), alias);
				
				if(!this.aliasorder.contains(alias)) {
					this.aliasorder.add(alias);
				}
			}
		}finally {
			if(br != null) {
				br.close();
			}
		}
		
		load_datatsv(path,delimiter);
	}
	
	private int[] getSortedYears() { // παίρνει ολα τα ετη απο το pricesbyyear και τα βαζει σε πινακα , επειτα τα ταξινομει αυξανομενα και επιστρεφει τον ταξινομημενο πινακα ετων.
		int n = pricesbyyear.size();
		int[] years = new int[n];
		int i =0;
		for(Integer y : this.pricesbyyear.keySet()) {
			years[i]=y;
			i=i+1;
        }
		for(int a=0; a<n-1; a=a+1) {
			int min= a;
			for(int b = a+1; b<n; b++) {
				if(years[b]<years[min]) {
					min=b;
                }
            }
			if(min!=a) {
				int tmp= years[a];
				years[a]=years[min];
				years[min]= tmp;
            }
        }
		return years;
	}

	@Override
	public List<YearDTO> listYears() {
		// TODO Auto-generated method stub
		List<YearDTO> out = new ArrayList<>();
		int[] years= getSortedYears();
		
		for(int y: years) {
			HashMap<String,Double> row = this.pricesbyyear.get(y);
			List<MeasurementDTO> ms = new ArrayList<>();
			
			if (row!=null) {
				for(String alias: this.aliasorder) {
					Double v= row.get(alias);
					if (v != null) {
						ms.add(new MeasurementDTO(y,alias,v.doubleValue()));
					}
				}
			}
			ArrayList<String> t10= this.top10byyear.get(y);
			ArrayList<String> hl= this.headlinesbyyear.get(y);
			if(t10==null) {
				t10= new ArrayList<String>();
			}
			if(hl==null) {
				hl= new ArrayList<String>();
			}
			out.add(new YearDTO(y,ms,t10,hl));
		}
		return out;
	}

	@Override
	public List<ProductDTO> listProducts() {
		// TODO Auto-generated method stub
		List<ProductDTO> out = new ArrayList<>();
		int[] years= getSortedYears();
		
		for(String alias: this.aliasorder){
			List<MeasurementDTO> ms = new ArrayList<>();		
			for(int y: years) {
				HashMap<String,Double> row = pricesbyyear.get(y);
				if (row==null) {
					continue;
				}
				Double v= row.get(alias);
				if (v != null) {
					ms.add(new MeasurementDTO(y,alias,v.doubleValue()));
				}	
			}
			out.add(new ProductDTO(alias,ms));
		}
		return out;
	}

	@Override
	public YearDTO getYearMeasurements(int year) {
		// TODO Auto-generated method stub
		HashMap<String,Double> row = pricesbyyear.get(year);
		if (row==null) {
			return null;
		}
		List<MeasurementDTO> ms = new ArrayList<>();
		for(String alias: this.aliasorder){
			Double v= row.get(alias);
			if (v != null) {
				ms.add(new MeasurementDTO(year,alias,v.doubleValue()));
			}
		}
		ArrayList<String> t10= this.top10byyear.get(year);
		ArrayList<String> hl= this.headlinesbyyear.get(year);
		if(t10==null) {
			t10= new ArrayList<String>();
		}
		if(hl==null) {
			hl= new ArrayList<String>();
		}	
		return new YearDTO(year,ms,t10,hl);
	}

	@Override
	public ProductDTO getProductMeasurements(String productName) {
		// TODO Auto-generated method stub
		if(productName==null || productName.trim().isEmpty()){
			throw new IllegalArgumentException("Product name is empty");
		}
		String alias=productName.trim();
		List<MeasurementDTO> ms = new ArrayList<>();
		int[] years= getSortedYears();
		for(int y: years) {
			HashMap<String,Double> row = pricesbyyear.get(y);
			if (row==null) {
				continue;
			}
			Double v= row.get(alias);
			if (v != null) {
				ms.add(new MeasurementDTO(y,alias,v.doubleValue()));
			}	
		}
		return new ProductDTO(alias,ms);
	}

	@Override
	public ProductDTO filterProductMeasurements(String productName, int minYear, int maxYear) {
		// TODO Auto-generated method stub
		if(productName==null || productName.trim().isEmpty()){
			throw new IllegalArgumentException("Product name is empty");
		}
		if(minYear>maxYear){
			throw new IllegalArgumentException("minYear>maxYear");
		}
		String alias=productName.trim();
		List<MeasurementDTO> ms = new ArrayList<>();
		int[] years= getSortedYears();
		for(int y: years){
			if(y<minYear || y>maxYear) {
				continue;
			}
			HashMap<String,Double> row = pricesbyyear.get(y);
			if (row==null) {
				continue;
			}
			Double v= row.get(alias);
			if (v != null) {
				ms.add(new MeasurementDTO(y,alias,v.doubleValue()));
			}	
		}
		return new ProductDTO(alias,ms);
	}

	@Override
	public List<ProductHighlightDTO> reportProductHighlights(String productAlias) {
		// TODO Auto-generated method stub
		if(productAlias==null || productAlias.trim().isEmpty()){
			throw new IllegalArgumentException("Product alias is empty");
		}
		String alias=productAlias.trim();
		String mapped=this.titleToAlias.get(alias.toLowerCase());
		if(mapped==null) {
			mapped= this.keyToAlias.get(replace(alias));
		}
		if(mapped!=null) {
			alias=mapped;
		}
		String aliastolowerc= alias.toLowerCase();
		
		List<ProductHighlightDTO> out = new ArrayList<>();
		int[] years= getSortedYears();
		for(int y: years){
			ArrayList<String> t10= this.top10byyear.get(y);
			if(t10==null){
				continue;
			}
			int pos=-1;
			for(int i=0; i<t10.size(); i++){
				String a=t10.get(i);
				if (a !=null && a.trim().toLowerCase().equals(aliastolowerc)) {
					pos=i;
					break;
				}
			}
			if(pos==-1) {
				continue;
			}
			ArrayList<String> hl= this.headlinesbyyear.get(y);
			String headline="";
			if(hl!=null && pos<hl.size()){
				headline=hl.get(pos);
			}
			out.add(new ProductHighlightDTO(y,headline));
		}
		return out;
	}

	@Override
	public List<CategoryHighlightDTO> reportCategoryHighlights(String category) {
		// TODO Auto-generated method stub
		if(category==null || category.trim().isEmpty()){
			throw new IllegalArgumentException("Category is empty");
		}
		String cat=category.trim();
		List<CategoryHighlightDTO> out = new ArrayList<>();
		int[] years= getSortedYears();
		for(int y: years){
			ArrayList<String> t10= this.top10byyear.get(y);
			if(t10==null){
				continue;
			}
			ArrayList<String> hl= this.headlinesbyyear.get(y);
			for(int i=0; i<t10.size(); i++){
				String alias= t10.get(i);
				String c= this.aliasToCategory.get(alias);
				if(c != null && c.equals(cat)){
					String headline="";
					if(hl!=null && i<hl.size()){
						headline=hl.get(i);
					}
					out.add(new CategoryHighlightDTO(y,alias,headline));
				}
			}
		}
		return out;
	}

	@Override
	public List<ProductStatsDTO> computeProductStats() {
		// TODO Auto-generated method stub
		List<ProductStatsDTO> out = new ArrayList<>();
		int[] years= getSortedYears();
		for(String alias: this.aliasorder){
			boolean has=false;
			double min=0.0;
			double max=0.0;
			double sum=0.0;
			int count=0;
			double lastValue=0.0;
			
			for(int y: years){
				HashMap<String,Double> row = pricesbyyear.get(y);
				if (row==null){
					continue;
				}
				Double v= row.get(alias);
				if (v == null){
					continue;
				}
				double val=v.doubleValue();
				if(has==false) {
					min=val;
					max=val;
					has=true;
				}
				if (val<min){
					min=val;
				}
				if(val>max) {
					max=val;
				}
				sum=sum+val;
				count=count+1;
				lastValue=val;
			}
			if(count>0) {
				double avg=sum/count;
				out.add(new ProductStatsDTO(alias,min,avg,max,lastValue));
			}
		}
		return out;
	}

	@Override
	public List<Top10AppearanceDTO> computeTop10ProductAppearances() {
		// TODO Auto-generated method stub
		HashMap<String,Integer> count = new HashMap<>();
		for(Integer y: this.top10byyear.keySet()){
			ArrayList<String> list= this.top10byyear.get(y);
			if(list==null) {
				continue;
			}
			for(String alias: list) {
				if(alias==null) {
					continue;
				}
				Integer cur=count.get(alias);
				if(cur==null) {
					cur=0;
				}
				count.put(alias,cur+1);
			}
		}
		
		List<Top10AppearanceDTO> out = new ArrayList<>();
		
		for(String alias: count.keySet()){
			Integer c =count.get(alias);
			int value = 0;
			if(c!=null) {
				value= c.intValue();
			}
			out.add(new Top10AppearanceDTO(alias,value));
		}
		
		int n = out.size();
		for(int i=0; i<n-1; i++) {
			for(int j=i+1; j<n; j++) {
				Top10AppearanceDTO a = out.get(i);
				Top10AppearanceDTO b = out.get(j);
				
				if(b.getCount()>a.getCount()) {
					out.set(i, b);
					out.set(j, a);
				}
			}
		}
		
		return out;
	}

	@Override
	public List<Top10AppearanceDTO> computeTop10CategoryAppearances() {
		// TODO Auto-generated method stub
		HashMap<String,Integer> count = new HashMap<>();
		for(Integer y: this.top10byyear.keySet()){
			ArrayList<String> list= this.top10byyear.get(y);
			if(list==null) {
				continue;
			}
			for(String alias: list) {
				String cat= this.aliasToCategory.get(alias);
				if(cat==null) {
					continue;
				}
				Integer cur=count.get(cat);
				if(cur==null) {
					cur=0;
				}
				count.put(cat,cur+1);
			}
		}
		
		List<Top10AppearanceDTO> out = new ArrayList<>();
		for(String cat: count.keySet()){
			Integer c=count.get(cat);
			int value=0;
			if(c!=null) {
				value=c.intValue();
			}
			out.add(new Top10AppearanceDTO(cat,value));
		}
		
		int n = out.size();
		for(int i=0; i<n-1; i++) {
			for(int j=i+1; j<n; j++) {
				Top10AppearanceDTO a = out.get(i);
				Top10AppearanceDTO b = out.get(j);
				
				if(b.getCount()>a.getCount()) {
					out.set(i, b);
					out.set(j, a);
				}
			}
		}
		
		return out;
	}
	@Override
	public List<YearDTO> reportAllYearsAllProductPrices() {
		// TODO Auto-generated method stub
		return listYears();
	}

}

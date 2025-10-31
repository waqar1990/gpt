package it.lispa.sisco.amotori.job.ageaams.model.ws;

import java.util.List;

public class AmsdashEsiti {

	private String cuaa;
	private int annoCamp;
	List<AmsAppezzamenti> appezzamenti;
	
	public String getCuaa() {
		return cuaa;
	}
	public void setCuaa(String cuaa) {
		this.cuaa = cuaa;
	}
	public int getAnnoCamp() {
		return annoCamp;
	}
	public void setAnnoCamp(int annoCamp) {
		this.annoCamp = annoCamp;
	}
	public List<AmsAppezzamenti> getAppezzamenti() {
		return appezzamenti;
	}
	public void setAppezzamenti(List<AmsAppezzamenti> appezzamenti) {
		this.appezzamenti = appezzamenti;
	}
	
	@Override
	public String toString() {
		return "AmsdashEsiti [cuaa=" + cuaa + ", annoCamp=" + annoCamp + ", appezzamenti=" + appezzamenti + "]";
	}
	
	
	
}

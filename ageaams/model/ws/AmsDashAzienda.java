package it.lispa.sisco.amotori.job.ageaams.model.ws;

import java.util.ArrayList;

public class AmsDashAzienda {

	private String annoCamp;
	private String tipoCalcolo;
	private String cuaa;
	private String ragioneSociale;
	private int idAtto;
	private ArrayList<Appezzamenti> appezzamenti;
	
	public String getAnnoCamp() {
		return annoCamp;
	}
	public void setAnnoCamp(String annoCamp) {
		this.annoCamp = annoCamp;
	}
	public String getTipoCalcolo() {
		return tipoCalcolo;
	}
	public void setTipoCalcolo(String tipoCalcolo) {
		this.tipoCalcolo = tipoCalcolo;
	}
	public String getCuaa() {
		return cuaa;
	}
	public void setCuaa(String cuaa) {
		this.cuaa = cuaa;
	}	
	public String getRagioneSociale() {
		return ragioneSociale;
	}
	public void setRagioneSociale(String ragioneSociale) {
		this.ragioneSociale = ragioneSociale;
	}
	public int getIdAtto() {
		return idAtto;
	}
	public void setIdAtto(int idAtto) {
		this.idAtto = idAtto;
	}
	public ArrayList<Appezzamenti> getAppezzamenti() {
		return appezzamenti;
	}
	public void setAppezzamenti(ArrayList<Appezzamenti> appezzamenti) {
		this.appezzamenti = appezzamenti;
	}
			
	@Override
	public String toString() {
		return "AmsDashAzienda [annoCamp=" + annoCamp + ", tipoCalcolo=" + tipoCalcolo + ", cuaa=" + cuaa
				+ ", ragioneSociale=" + ragioneSociale + ", idAtto=" + idAtto + ", appezzamenti=" + appezzamenti + "]";
	}
	
	public void importFromAzienda(Azienda a, int idAtto, String ragioneSociale){
		this.annoCamp=a.getAnnoCamp();
		this.tipoCalcolo=a.getTipoCalcolo();
		this.cuaa=a.getCuaa();
		this.idAtto=idAtto;
		this.ragioneSociale=ragioneSociale;
		this.appezzamenti=a.getAppezzamenti();		
	}
}

package it.lispa.sisco.amotori.job.ageaams.model.ws;

import java.util.ArrayList;

public class Azienda {

	private String annoCamp;
	private String tipoCalcolo;
	private String cuaa;
	private int idAtto;
	private ArrayList<Appezzamenti> appezzamenti;
	private ArrayList<Domande> domande;
	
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
		
	public ArrayList<Domande> getDomande() {
		return domande;
	}
	public void setDomande(ArrayList<Domande> domande) {
		this.domande = domande;
	}
	
	@Override
	public String toString() {
		return "Azienda [annoCamp=" + annoCamp + ", tipoCalcolo=" + tipoCalcolo + ", cuaa=" + cuaa + ", idAtto="
				+ idAtto + ", appezzamenti=" + appezzamenti + ", domande=" + domande + "]";
	}
	
}

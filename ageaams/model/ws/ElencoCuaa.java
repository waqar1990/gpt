package it.lispa.sisco.amotori.job.ageaams.model.ws;

import java.util.ArrayList;

public class ElencoCuaa {

	private String annoCamp;
	private String tipoCalcolo;
	private String dataInizio;

	private ArrayList<Azienda> aziende;

	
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


	public String getDataInizio() {
		return dataInizio;
	}


	public void setDataInizio(String dataInizio) {
		this.dataInizio = dataInizio;
	}


	public ArrayList<Azienda> getAziende() {
		return aziende;
	}


	public void setAziende(ArrayList<Azienda> aziende) {
		this.aziende = aziende;
	}


	@Override
	public String toString() {
		return "ElencoCuaa [annoCamp=" + annoCamp + ", tipoCalcolo=" + tipoCalcolo + ", dataInizio=" + dataInizio
				+ ", aziende=" + aziende + "]";
	}
    	
}

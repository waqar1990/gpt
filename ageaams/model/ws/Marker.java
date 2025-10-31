package it.lispa.sisco.amotori.job.ageaams.model.ws;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Marker {

	private int esito;
	private String tipoMarker;
	private int esitoMarker;
	private ArrayList<DateFoto> dateFoto;
	private int percAffidabilita;
	private String dataCalcolo;
	private PercentualiRilevate percentualiRilevate;
	private ColturaRilevata colturaRilevata;
	
	//il campo resta per compatibilita' con AMSDASH
	private String dataFoto;
	public String getDataFoto() {
		return dataFoto;
	}
	public void setDataFoto(String dataFoto) {
		this.dataFoto = dataFoto;
	}
	
	@JsonIgnore
	public int getEsito() {
		return esito;
	}
	@JsonProperty
	public void setEsito(int esito) {
		this.esito = esito;
	}
	public String getTipoMarker() {
		return tipoMarker;
	}
	public void setTipoMarker(String tipoMarker) {
		this.tipoMarker = tipoMarker;
	}
	public int getEsitoMarker() {
		return esitoMarker;
	}
	public void setEsitoMarker(int esitoMarker) {
		this.esitoMarker = esitoMarker;
	}
	public int getPercAffidabilita() {
		return percAffidabilita;
	}
	public void setPercAffidabilita(int percAffidabilita) {
		this.percAffidabilita = percAffidabilita;
	}
	public String getDataCalcolo() {
		return dataCalcolo;
	}
	public void setDataCalcolo(String dataCalcolo) {
		this.dataCalcolo = dataCalcolo;
	}
	public ArrayList<DateFoto> getDateFoto() {
		return dateFoto;
	}
	public void setDateFoto(ArrayList<DateFoto> dateFoto) {
		this.dateFoto = dateFoto;
	}
	public PercentualiRilevate getPercentualiRilevate() {
		return percentualiRilevate;
	}
	public void setPercentualiRilevate(PercentualiRilevate percentualiRilevate) {
		this.percentualiRilevate = percentualiRilevate;
	}
	public ColturaRilevata getColturaRilevata() {
		return colturaRilevata;
	}
	public void setColturaRilevata(ColturaRilevata colturaRilevata) {
		this.colturaRilevata = colturaRilevata;
	}
	
	@Override
	public String toString() {
		return "Marker [esito=" + esito + ", tipoMarker=" + tipoMarker + ", esitoMarker=" + esitoMarker + ", dateFoto="
				+ dateFoto + ", percAffidabilita=" + percAffidabilita + ", dataCalcolo=" + dataCalcolo
				+ ", percentualiRilevate=" + percentualiRilevate + ", colturaRilevata=" + colturaRilevata + "]";
	}
	

}

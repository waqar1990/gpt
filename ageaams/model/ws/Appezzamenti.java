package it.lispa.sisco.amotori.job.ageaams.model.ws;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class Appezzamenti {

	private String tipoCalcolo;
    private int idAppeSIAN;
    private String idAppeOPR;
    private int idAppeDettSIAN;
    private String idAppeDettOPR;
	private Double superficie;
    private ArrayList<Marker> markers;
    private ArrayList<Flag> flags;
	private String codiceSede;
	private String descrizioneSede;
	private String codiceEnte;
	private String descrizioneEnte;
    
    @JsonIgnore
	public String getTipoCalcolo() {
		return tipoCalcolo;
	}
	public void setTipoCalcolo(String tipoCalcolo) {
		this.tipoCalcolo = tipoCalcolo;
	}
	public int getIdAppeSIAN() {
		return idAppeSIAN;
	}
	public void setIdAppeSIAN(int idAppeSIAN) {
		this.idAppeSIAN = idAppeSIAN;
	}
	public String getIdAppeOPR() {
		return idAppeOPR;
	}
	public void setIdAppeOPR(String idAppeOPR) {
		this.idAppeOPR = idAppeOPR;
	}
	public int getIdAppeDettSIAN() {
		return idAppeDettSIAN;
	}
	public void setIdAppeDettSIAN(int idAppeDettSIAN) {
		this.idAppeDettSIAN = idAppeDettSIAN;
	}
	public String getIdAppeDettOPR() {
		return idAppeDettOPR;
	}
	public void setIdAppeDettOPR(String idAppeDettOPR) {
		this.idAppeDettOPR = idAppeDettOPR;
	}
	public Double getSuperficie() {
		return superficie;
	}
	public void setSuperficie(Double superficie) {
		this.superficie = superficie;
	}
	public ArrayList<Marker> getMarkers() {
		return markers;
	}
	public void setMarkers(ArrayList<Marker> markers) {
		this.markers = markers;
	}
	public ArrayList<Flag> getFlags() {
		return flags;
	}
	public void setFlags(ArrayList<Flag> flags) {
		this.flags = flags;
	}
	public String getCodiceSede() {
		return codiceSede;
	}
	public void setCodiceSede(String codiceSede) {
		this.codiceSede = codiceSede;
	}
	public String getDescrizioneSede() {
		return descrizioneSede;
	}
	public void setDescrizioneSede(String descrizioneSede) {
		this.descrizioneSede = descrizioneSede;
	}
	public String getCodiceEnte() {
		return codiceEnte;
	}
	public void setCodiceEnte(String codiceEnte) {
		this.codiceEnte = codiceEnte;
	}
	public String getDescrizioneEnte() {
		return descrizioneEnte;
	}
	public void setDescrizioneEnte(String descrizioneEnte) {
		this.descrizioneEnte = descrizioneEnte;
	}
	
	@Override
	public String toString() {
		return "Appezzamenti [tipoCalcolo=" + tipoCalcolo + ", idAppeSIAN=" + idAppeSIAN + ", idAppeOPR=" + idAppeOPR
				+ ", idAppeDettSIAN=" + idAppeDettSIAN + ", idAppeDettOPR=" + idAppeDettOPR + ", superficie="
				+ superficie + ", markers=" + markers + ", flags=" + flags + ", codiceSede=" + codiceSede
				+ ", descrizioneSede=" + descrizioneSede + ", codiceEnte=" + codiceEnte + ", descrizioneEnte="
				+ descrizioneEnte + "]";
	}
	    
}

package it.lispa.sisco.amotori.job.ageaams.model;

public class AmsDashEsitiAms {

	private int id;
	private String idAppezzamento;
	private String codRegAiuto;
	private int idDomanda;
	private String ConfermaEsito;
	private int esitoBandiera;
	private String utente;
	private String dtAggiornamento;
	private String dtCaricamento;
	private String cuaa;
	private int annoCamp;
	private String idAppeDettSian;
	private String motivoCambiamento;
	private String dtInvio;
	
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getIdAppezzamento() {
		return idAppezzamento;
	}
	public void setIdAppezzamento(String idAppezzamento) {
		this.idAppezzamento = idAppezzamento;
	}
	public String getCodRegAiuto() {
		return codRegAiuto;
	}
	public void setCodRegAiuto(String codRegAiuto) {
		this.codRegAiuto = codRegAiuto;
	}
	public int getIdDomanda() {
		return idDomanda;
	}
	public void setIdDomanda(int idDomanda) {
		this.idDomanda = idDomanda;
	}
	public String getConfermaEsito() {
		return ConfermaEsito;
	}
	public void setConfermaEsito(String confermaEsito) {
		ConfermaEsito = confermaEsito;
	}
	public int getEsitoBandiera() {
		return esitoBandiera;
	}
	public void setEsitoBandiera(int esitoBandiera) {
		this.esitoBandiera = esitoBandiera;
	}
	public String getUtente() {
		return utente;
	}
	public void setUtente(String utente) {
		this.utente = utente;
	}
	public String getDtAggiornamento() {
		return dtAggiornamento;
	}
	public void setDtAggiornamento(String dtAggiornamento) {
		this.dtAggiornamento = dtAggiornamento;
	}
	public String getDtCaricamento() {
		return dtCaricamento;
	}
	public void setDtCaricamento(String dtCaricamento) {
		this.dtCaricamento = dtCaricamento;
	}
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
	public String getIdAppeDettSian() {
		return idAppeDettSian;
	}
	public void setIdAppeDettSian(String idAppeDettSian) {
		this.idAppeDettSian = idAppeDettSian;
	}
	public String getMotivoCambiamento() {
		return motivoCambiamento;
	}
	public void setMotivoCambiamento(String motivoCambiamento) {
		this.motivoCambiamento = motivoCambiamento;
	}
	public String getDtInvio() {
		return dtInvio;
	}
	public void setDtInvio(String dtInvio) {
		this.dtInvio = dtInvio;
	}
	@Override
	public String toString() {
		return "AmsDashEsitiAms [id=" + id + ", idAppezzamento=" + idAppezzamento + ", codRegAiuto=" + codRegAiuto
				+ ", idDomanda=" + idDomanda + ", ConfermaEsito=" + ConfermaEsito + ", esitoBandiera=" + esitoBandiera
				+ ", utente=" + utente + ", dtAggiornamento=" + dtAggiornamento + ", dtCaricamento=" + dtCaricamento
				+ ", cuaa=" + cuaa + ", annoCamp=" + annoCamp + ", idAppeDettSian=" + idAppeDettSian
				+ ", motivoCambiamento=" + motivoCambiamento + ", dtInvio=" + dtInvio + "]";
	}
	
}

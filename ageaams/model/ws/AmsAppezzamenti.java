package it.lispa.sisco.amotori.job.ageaams.model.ws;

public class AmsAppezzamenti {
	
	private String  codRegimeDiAiuto;
	private String idAppeDettSIAN;
	private int esitoFlag;
	private String motivoCambiamento;
	 
	 
	public String getCodRegimeDiAiuto() {
		return codRegimeDiAiuto;
	}
	public void setCodRegimeDiAiuto(String codRegimeDiAiuto) {
		this.codRegimeDiAiuto = codRegimeDiAiuto;
	}
	public String getIdAppeDettSIAN() {
		return idAppeDettSIAN;
	}
	public void setIdAppeDettSIAN(String idAppeDettSIAN) {
		this.idAppeDettSIAN = idAppeDettSIAN;
	}
	public int getEsitoFlag() {
		return esitoFlag;
	}
	public void setEsitoFlag(int esitoFlag) {
		this.esitoFlag = esitoFlag;
	}
	public String getMotivoCambiamento() {
		return motivoCambiamento;
	}
	public void setMotivoCambiamento(String motivoCambiamento) {
		this.motivoCambiamento = motivoCambiamento;
	}
	
	@Override
	public String toString() {
		return "AmsAppezzamenti [codRegimeDiAiuto=" + codRegimeDiAiuto + ", idAppeDettSIAN=" + idAppeDettSIAN
				+ ", esitoFlag=" + esitoFlag + ", motivoCambiamento=" + motivoCambiamento + "]";
	}
		 
}

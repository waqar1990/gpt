package it.lispa.sisco.amotori.job.ageaams.model.ws;

public class Flag {

	private String codRegimeDiAiuto;
    private int esitoFlag;
    private String motivazione;
    
	public String getCodRegimeDiAiuto() {
		return codRegimeDiAiuto;
	}
	public void setCodRegimeDiAiuto(String codRegimeDiAiuto) {
		this.codRegimeDiAiuto = codRegimeDiAiuto;
	}
	public int getEsitoFlag() {
		return esitoFlag;
	}
	public void setEsitoFlag(int esitoFlag) {
		this.esitoFlag = esitoFlag;
	}
	public String getMotivazione() {
		return motivazione;
	}
	public void setMotivazione(String motivazione) {
		this.motivazione = motivazione;
	}
	
	@Override
	public String toString() {
		return "Flag [codRegimeDiAiuto=" + codRegimeDiAiuto + ", esitoFlag=" + esitoFlag + ", motivazione="
				+ motivazione + "]";
	}
	    
}

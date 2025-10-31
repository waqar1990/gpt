package it.lispa.sisco.amotori.job.ageaams.model.ws;

public class Layer {

	private String nomeLayer;
	private String dataInizio;
	private String dataFine;
	
	public String getNomeLayer() {
		return nomeLayer;
	}
	public void setNomeLayer(String nomeLayer) {
		this.nomeLayer = nomeLayer;
	}
	public String getDataInizio() {
		return dataInizio;
	}
	public void setDataInizio(String dataInizio) {
		this.dataInizio = dataInizio;
	}
	public String getDataFine() {
		return dataFine;
	}
	public void setDataFine(String dataFine) {
		this.dataFine = dataFine;
	}
	
	@Override
	public String toString() {
		return "Layer [nomeLayer=" + nomeLayer + ", dataInizio=" + dataInizio + ", dataFine=" + dataFine + "]";
	}
    	
}

package it.lispa.sisco.amotori.job.ageaams.model.ws;

public class PercentualiRilevate {

	private Double percentualeInerbita;
	private Double percentualeNonInerbita;
	private Double percentualeNonDefinita;
	
	public Double getPercentualeInerbita() {
		return percentualeInerbita;
	}
	public void setPercentualeInerbita(Double percentualeInerbita) {
		this.percentualeInerbita = percentualeInerbita;
	}
	public Double getPercentualeNonInerbita() {
		return percentualeNonInerbita;
	}
	public void setPercentualeNonInerbita(Double percentualeNonInerbita) {
		this.percentualeNonInerbita = percentualeNonInerbita;
	}
	public Double getPercentualeNonDefinita() {
		return percentualeNonDefinita;
	}
	public void setPercentualeNonDefinita(Double percentualeNonDefinita) {
		this.percentualeNonDefinita = percentualeNonDefinita;
	}
	
	@Override
	public String toString() {
		return "PercentualiRilevate [percentualeInerbita=" + percentualeInerbita + ", percentualeNonInerbita="
				+ percentualeNonInerbita + ", percentualeNonDefinita=" + percentualeNonDefinita + "]";
	}
		
}

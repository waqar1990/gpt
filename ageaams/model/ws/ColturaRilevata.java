package it.lispa.sisco.amotori.job.ageaams.model.ws;

public class ColturaRilevata {

	private String codiceMacro;
	private String codiceFamiglia;
	private String codiceColtura;
	
	public String getCodiceMacro() {
		return codiceMacro;
	}
	public void setCodiceMacro(String codiceMacro) {
		this.codiceMacro = codiceMacro;
	}
	public String getCodiceFamiglia() {
		return codiceFamiglia;
	}
	public void setCodiceFamiglia(String codiceFamiglia) {
		this.codiceFamiglia = codiceFamiglia;
	}
	public String getCodiceColtura() {
		return codiceColtura;
	}
	public void setCodiceColtura(String codiceColtura) {
		this.codiceColtura = codiceColtura;
	}
	
	@Override
	public String toString() {
		return "ColturaRilevata [codiceMacro=" + codiceMacro + ", codiceFamiglia=" + codiceFamiglia + ", codiceColtura="
				+ codiceColtura + "]";
	}
	
}

package it.lispa.sisco.amotori.job.ageaams.model.ws;

public class Domande {

    private int idAtto;
    private String settore;
    private String codiceDomandaOPR;
    
	public int getIdAtto() {
		return idAtto;
	}
	public void setIdAtto(int idAtto) {
		this.idAtto = idAtto;
	}
	public String getSettore() {
		return settore;
	}
	public void setSettore(String settore) {
		this.settore = settore;
	}
	public String getCodiceDomandaOPR() {
		return codiceDomandaOPR;
	}
	public void setCodiceDomandaOPR(String codiceDomandaOPR) {
		this.codiceDomandaOPR = codiceDomandaOPR;
	}
	
	@Override
	public String toString() {
		return "Domande [idAtto=" + idAtto + ", settore=" + settore + ", codiceDomandaOPR=" + codiceDomandaOPR + "]";
	}
	    
}

package it.lispa.sisco.amotori.job.ageaams.model;

public class AgeaAmsAziendaDomanda {

	private String tipoCalcolo;
	private String ragioneSociale;
	private String idAtto;
    private int idAppeSIAN;
    private String idAppeOPR;
    private int idAppeDettSIAN;
    private String idAppeDettOPR;
	private String codRegimeDiAiuto;
	private Double superficie;
	private String codiceSede;
	private String descrizioneSede;
	private String codiceEnte;
	private String descrizioneEnte;
	
	public String getTipoCalcolo() {
		return tipoCalcolo;
	}
	public void setTipoCalcolo(String tipoCalcolo) {
		this.tipoCalcolo = tipoCalcolo;
	}
	public String getRagioneSociale() {
		return ragioneSociale;
	}
	public void setRagioneSociale(String ragioneSociale) {
		this.ragioneSociale = ragioneSociale;
	}
	public String getIdAtto() {
		return idAtto;
	}
	public void setIdAtto(String idAtto) {
		this.idAtto = idAtto;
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
	public String getCodRegimeDiAiuto() {
		return codRegimeDiAiuto;
	}
	public void setCodRegimeDiAiuto(String codRegimeDiAiuto) {
		this.codRegimeDiAiuto = codRegimeDiAiuto;
	}
	public Double getSuperficie() {
		return superficie;
	}
	public void setSuperficie(Double superficie) {
		this.superficie = superficie;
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
		return "AgeaAmsAziendaDomanda [tipoCalcolo=" + tipoCalcolo + ", ragioneSociale=" + ragioneSociale + ", idAtto="
				+ idAtto + ", idAppeSIAN=" + idAppeSIAN + ", idAppeOPR=" + idAppeOPR + ", idAppeDettSIAN="
				+ idAppeDettSIAN + ", idAppeDettOPR=" + idAppeDettOPR + ", codRegimeDiAiuto=" + codRegimeDiAiuto
				+ ", superficie=" + superficie + ", codiceSede=" + codiceSede + ", descrizioneSede=" + descrizioneSede
				+ ", codiceEnte=" + codiceEnte + ", descrizioneEnte=" + descrizioneEnte + "]";
	}
	
	
}

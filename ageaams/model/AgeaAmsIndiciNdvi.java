package it.lispa.sisco.amotori.job.ageaams.model;

import java.util.Date;

public class AgeaAmsIndiciNdvi {

    private long idIndiciNdviAms;
    private String cuaa;
    private int annoCampagna;
    private long idAppeSian;
    private String dataFoto;
	private Double media;
	private String dataScarico;
	
	public long getIdIndiciNdviAms() {
		return idIndiciNdviAms;
	}
	public void setIdIndiciNdviAms(long idIndiciNdviAms) {
		this.idIndiciNdviAms = idIndiciNdviAms;
	}
	public String getCuaa() {
		return cuaa;
	}
	public void setCuaa(String cuaa) {
		this.cuaa = cuaa;
	}
	public int getAnnoCampagna() {
		return annoCampagna;
	}
	public void setAnnoCampagna(int annoCampagna) {
		this.annoCampagna = annoCampagna;
	}
	public long getIdAppeSian() {
		return idAppeSian;
	}
	public void setIdAppeSian(long idAppeSian) {
		this.idAppeSian = idAppeSian;
	}
	public String getDataFoto() {
		return dataFoto;
	}
	public void setDataFoto(String dataFoto) {
		this.dataFoto = dataFoto;
	}
	public Double getMedia() {
		return media;
	}
	public void setMedia(Double media) {
		this.media = media;
	}
	public String getDataScarico() {
		return dataScarico;
	}
	public void setDataScarico(String dataScarico) {
		this.dataScarico = dataScarico;
	}
	
	@Override
	public String toString() {
		return "AgeaAmsIndiciNdvi [idIndiciNdviAms=" + idIndiciNdviAms + ", cuaa=" + cuaa + ", annoCampagna="
				+ annoCampagna + ", dataFoto=" + dataFoto + ", media=" + media + ", dataScarico=" + dataScarico + "]";
	}
	
	
	
}

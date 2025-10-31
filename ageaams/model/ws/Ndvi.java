package it.lispa.sisco.amotori.job.ageaams.model.ws;

public class Ndvi {

	private String data;
    private Double media;
    
	public String getData() {
		return data;
	}
	public void setData(String data) {
		this.data = data;
	}
	public Double getMedia() {
		return media;
	}
	public void setMedia(Double media) {
		this.media = media;
	}
	
	@Override
	public String toString() {
		return "Ndvi [data=" + data + ", media=" + media + "]";
	}
    	
}

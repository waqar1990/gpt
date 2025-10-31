package it.lispa.sisco.amotori.job.ageaams.ws.client.utility;

public class AgeaAmsWsResponse {

	private int code;
	private String body;
	
	public int getCode() {
		return code;
	}
	public void setCode(int code) {
		this.code = code;
	}
	public String getBody() {
		return body;
	}
	public void setBody(String body) {
		this.body = body;
	}
	
	@Override
	public String toString() {
		return "AgeaAmsWsResponse [code=" + code + ", body=" + body + "]";
	}
			
}

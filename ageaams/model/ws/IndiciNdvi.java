package it.lispa.sisco.amotori.job.ageaams.model.ws;

import java.util.ArrayList;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

public class IndiciNdvi {
	
	String descrizioneErrore;
	
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
	String dataScarico;
	
	private ArrayList<Ndvi> ndvi;

	public ArrayList<Ndvi> getNdvi() {
		return ndvi;
	}

	public void setNdvi(ArrayList<Ndvi> ndvi) {
		this.ndvi = ndvi;
	}

	@Override
	public String toString() {
		return "IndiciNdvi [ndvi=" + ndvi + "]";
	}	
        
	public String getDescrizioneErrore() {
		return descrizioneErrore;
	}
	
	public void setDescrizioneErrore(String descrizioneErrore) {
		this.descrizioneErrore = descrizioneErrore;
	}
	
	public String getDataScarico() {
		return dataScarico;
	}
	
	public void setDataScarico(String dataScarico) {
		this.dataScarico = dataScarico;
	}
}

package it.lispa.sisco.amotori.job.ageaams.model.ws;

import java.util.ArrayList;

public class Layers {

	private ArrayList<Layer> layers;

	public ArrayList<Layer> getLayers() {
		return layers;
	}

	public void setLayers(ArrayList<Layer> layers) {
		this.layers = layers;
	}

	@Override
	public String toString() {
		return "Layers [layers=" + layers + "]";
	}
        
}

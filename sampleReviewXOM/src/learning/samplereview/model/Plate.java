package learning.samplereview.model;

import java.util.ArrayList;
import java.util.List;

public class Plate {
	
    private String id;
    
    private List<Sample> samples = new ArrayList<>();
    
	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}
	
	public List<Sample> getSamples() {
		return samples;
	}
	
	public void setSamples(List<Sample> samples) {
		this.samples = samples;
	}
    
    public int getSampleCount() {
        return samples.size();
    }

    public Sample getSampleAt(int index) {
        return samples.get(index);
    }
    
    public void validateStructure() {
        if (samples == null) {
            throw new IllegalArgumentException(
                    "Plate samples list must not be null.");
        }

        for (int index = 0; index < samples.size(); index++) {
            if (samples.get(index) == null) {
                throw new IllegalArgumentException(
                        "Plate sample at index " + index + " must not be null.");
            }
        }
    }

}

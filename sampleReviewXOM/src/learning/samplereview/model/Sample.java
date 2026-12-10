package learning.samplereview.model;

public class Sample {
	
	private String id;
    private boolean qcPassed;
    private double[] measurements = new double[0];
    private String reviewResult = "NOT_REVIEWED";
    
    //--------------------getters and setters
	
    public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public boolean isQcPassed() {
		return qcPassed;
	}
	public void setQcPassed(boolean qcPassed) {
		this.qcPassed = qcPassed;
	}
	public double[] getMeasurements() {
		return measurements;
	}
	public void setMeasurements(double[] measurements) {
		this.measurements = measurements;
	}
	public String getReviewResult() {
		return reviewResult;
	}
	public void setReviewResult(String reviewResult) {
		this.reviewResult = reviewResult;
	}

	
	//-----------------------helper methods
    
	public int getMeasurementCount() {
	    return measurements == null ? 0 : measurements.length;
	}

	public double calculateAverage() {
	    if (getMeasurementCount() == 0) {
	        throw new IllegalStateException("Cannot average a sample with no measurements");
	    }

	    double total = 0.0;
	    for (double measurement : measurements) {
	        total += measurement;
	    }
	    return total / measurements.length;
	}

}

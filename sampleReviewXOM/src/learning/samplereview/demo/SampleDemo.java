package learning.samplereview.demo;

import learning.samplereview.model.Sample;

public class SampleDemo {
	
    public static void main(String[] args) {
        Sample sample = new Sample();
        sample.setId("S001");
        sample.setQcPassed(true);
        sample.setMeasurements(new double[] {8.0, 12.0});

        System.out.println("Sample: " + sample.getId());
        System.out.println("QC passed: " + sample.isQcPassed());
        System.out.println("Measurement count: " + sample.getMeasurementCount());
        System.out.println("Average: " + sample.calculateAverage());
        System.out.println("Review result: " + sample.getReviewResult());
    }

}

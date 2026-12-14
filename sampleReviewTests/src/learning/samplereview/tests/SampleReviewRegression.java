package learning.samplereview.tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import learning.samplereview.model.Sample;

public class SampleReviewRegression {

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException(
                    "Provide the ruleset archive path as one program argument.");
        }

        Path archive = Path.of(args[0]).toAbsolutePath();
        System.out.println("Ruleset archive = " + archive);
        System.out.println("Archive modified = " + Files.getLastModifiedTime(archive));
        OdmSampleReviewer reviewer = new OdmSampleReviewer(archive);

        int failures = 0;
        failures += check(reviewer, "LOW_TWO", true, new double[] {6, 8}, "LOW");
        failures += check(reviewer, "BOUNDARY_TEN", true, new double[] {8, 12}, "HIGH");
        failures += check(reviewer, "HIGH_TWO", true, new double[] {12, 14}, "HIGH");
        failures += check(reviewer, "HIGH_THREE", true, new double[] {8, 12, 16}, "HIGH");
        failures += check(reviewer, "EMPTY", true, new double[0], "REPEAT");
        failures += check(reviewer, "ONE", true, new double[] {8}, "REPEAT");
        failures += check(reviewer, "QC_FAIL_TWO", false, new double[] {8, 12}, "HOLD");
        failures += check(reviewer, "QC_FAIL_ONE", false, new double[] {8}, "HOLD");
        
        
        Sample reused = new Sample();
        reused.setId("REUSED");
        reused.setQcPassed(false);
        reused.setMeasurements(new double[] {8});
        failures += checkReused(reviewer, "REUSE_HOLD", reused, "HOLD");

        reused.setQcPassed(true);
        failures += checkReused(reviewer, "REUSE_REPEAT", reused, "REPEAT");

        reused.setMeasurements(new double[] {8, 12});
        failures += checkReused(reviewer, "REUSE_HIGH", reused, "HIGH");

        System.out.println("11 executions, " + (11 - failures)
                + " passed, " + failures + " failed");

        if (failures > 0) {
            throw new AssertionError("Regression suite failed: " + failures + " case(s)");
        }
    }

    private static int check(OdmSampleReviewer reviewer, String id,
            boolean qcPassed, double[] measurements, String expected) {

        Sample sample = new Sample();
        sample.setId(id);
        sample.setQcPassed(qcPassed);
        sample.setMeasurements(measurements);
        sample.setReviewResult("NOT_REVIEWED");

        System.out.println("\nRunning " + id + ": QC=" + qcPassed
                + ", measurements=" + Arrays.toString(measurements));

        try {
            String actual = reviewer.review(sample).getReviewResult();
            boolean passed = expected.equals(actual);

            System.out.println((passed ? "PASS " : "FAIL ") + id
                    + ": expected " + expected + ", actual " + actual);

            return passed ? 0 : 1;
        } catch (RuntimeException error) {
            System.out.println("FAIL " + id + ": expected " + expected
                    + ", execution error: " + error);
            return 1;
        }
    }
    
    private static int checkReused(OdmSampleReviewer reviewer, String label,
            Sample sample, String expected) {

        System.out.println("\nRunning " + label
                + ": previous result=" + sample.getReviewResult());

        try {
            Sample result = reviewer.review(sample);
            String actual = result.getReviewResult();
            boolean sameObject = result == sample;
            boolean passed = sameObject && expected.equals(actual);

            System.out.println((passed ? "PASS " : "FAIL ") + label
                    + ": expected " + expected + ", actual " + actual
                    + ", same object=" + sameObject);

            return passed ? 0 : 1;
        } catch (RuntimeException error) {
            System.out.println("FAIL " + label + ": " + error);
            return 1;
        }
    }
}
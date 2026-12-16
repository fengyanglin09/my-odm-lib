package learning.samplereview.tests;

import java.util.Arrays;

import learning.samplereview.model.Plate;
import learning.samplereview.model.Sample;

public class PlateModelCheck {

    public static void main(String[] args) {
        // 1. An empty plate is valid.
        Plate empty = new Plate();
        empty.validateStructure();
        check(empty.getSampleCount() == 0,
                "New plate should contain zero samples.");
        System.out.println("PASS EMPTY_PLATE");

        // 2. A valid plate preserves sample order and references.
        Sample first = new Sample();
        first.setId("S1");

        Sample second = new Sample();
        second.setId("S2");

        Plate valid = new Plate();
        valid.setId("PLATE_1");
        valid.setSamples(Arrays.asList(first, second));
        valid.validateStructure();

        check("PLATE_1".equals(valid.getId()),
                "Plate ID should be preserved.");
        check(valid.getSampleCount() == 2,
                "Plate should contain two samples.");
        check(valid.getSampleAt(0) == first,
                "First sample should be the original S1 object.");
        check(valid.getSampleAt(1) == second,
                "Second sample should be the original S2 object.");
        System.out.println("PASS VALID_PLATE");

        // 3. A missing sample list must be rejected.
        Plate missingList = new Plate();
        missingList.setSamples(null);
        expectRejected("NULL_LIST", missingList);

        // 4. A null entry inside a list must be rejected.
        Plate missingSample = new Plate();
        missingSample.setSamples(Arrays.asList(first, null));
        expectRejected("NULL_SAMPLE", missingSample);

        System.out.println("4 checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectRejected(String name, Plate plate) {
        try {
            plate.validateStructure();
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS " + name + ": "
                    + expected.getMessage());
            return;
        }

        throw new AssertionError(
                name + ": expected rejection, but validation succeeded.");
    }
}
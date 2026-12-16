package learning.samplereview.tests;

import java.nio.file.Path;

import learning.samplereview.model.Plate;
import learning.samplereview.model.Sample;

public class PlateReviewDemo {
    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException(
                    "Supply the path to reviewPlate.dsar.");
        }

        Plate plate = new Plate();
        plate.setId("PLATE-001");

        Sample first = new Sample();
        first.setId("HOLD-001");
        first.setQcPassed(false);
        first.setMeasurements(new double[] {8.0});

        Sample second = new Sample();
        second.setId("LOW-001");
        second.setQcPassed(true);
        second.setMeasurements(new double[] {6.0, 8.0});

        plate.getSamples().add(first);
        plate.getSamples().add(second);

        OdmPlateReviewer reviewer =
                new OdmPlateReviewer(Path.of(args[0]));

        Plate reviewedPlate = reviewer.review(plate);

        System.out.println("Returned plate: " + reviewedPlate.getId());
        for (Sample sample : reviewedPlate.getSamples()) {
            System.out.println(
                    sample.getId() + " -> " + sample.getReviewResult());
        }
    }
}
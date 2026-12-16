package learning.samplereview.tests;

import java.nio.file.Files;
import java.nio.file.Path;

import com.ibm.rules.engine.load.EngineLoader;
import com.ibm.rules.engine.runtime.Engine;
import com.ibm.rules.engine.runtime.EngineDefinition;
import com.ibm.rules.engine.runtime.EngineInput;
import com.ibm.rules.engine.runtime.EngineOutput;

import learning.samplereview.model.Plate;

public class OdmPlateReviewer {
    private final EngineDefinition definition;

    public OdmPlateReviewer(Path archive) {
        if (!Files.isRegularFile(archive)) {
            throw new IllegalArgumentException(
                    "Ruleset archive not found: " + archive);
        }

        definition = new EngineLoader(archive.toFile()).load();
    }

    public Plate review(Plate plate) {
        Engine engine = definition.createEngine();
        EngineInput input = engine.createInput();
        input.setParameter("plate", plate);

        EngineOutput output = engine.execute(input);
        return (Plate) output.getParameter("plate");
    }
}
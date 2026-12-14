package learning.samplereview.tests;

import java.nio.file.Files;
import java.nio.file.Path;

import com.ibm.rules.engine.load.EngineLoader;
import com.ibm.rules.engine.runtime.Engine;
import com.ibm.rules.engine.runtime.EngineDefinition;
import com.ibm.rules.engine.runtime.EngineInput;
import com.ibm.rules.engine.runtime.EngineOutput;

import learning.samplereview.model.Sample;

public class OdmSampleReviewer {
    private final EngineDefinition definition;

    public OdmSampleReviewer(Path archive) {
        if (!Files.isRegularFile(archive)) {
            throw new IllegalArgumentException(
                    "Ruleset archive not found: " + archive);
        }

        definition = new EngineLoader(archive.toFile()).load();
    }

    public Sample review(Sample sample) {
        Engine engine = definition.createEngine();
        EngineInput input = engine.createInput();
        input.setParameter("sample", sample);

        EngineOutput output = engine.execute(input);
        return (Sample) output.getParameter("sample");
    }

}

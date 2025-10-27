package demo;

import io.gatling.app.Gatling;
import io.gatling.shared.cli.GatlingCliOptions;

public class Runner {


    ///
    /// Add --add-opens=java.base/java.lang=ALL-UNNAMED to VM args in idea
    public static void main(String[] args) {
        String[] runParams = new String[]{
                GatlingCliOptions.Simulation.shortOption(), "demo.LLMDemoSimulationV2",
                GatlingCliOptions.RunDescription.shortOption(), "Custom descriptions for test-" + System.currentTimeMillis(),
                GatlingCliOptions.ResultsFolder.shortOption(), "target/gatling"
        };

        Gatling.main(runParams);
    }

}

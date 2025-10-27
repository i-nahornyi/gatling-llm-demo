package demo;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import io.gatling.javaapi.http.SseConnectActionBuilder;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.sse;

@SuppressWarnings("unused")
public class LLMDemoSimulationV2 extends Simulation {



    String api_key = "";

    HttpProtocolBuilder httpProtocol =
            http.baseUrl("https://api.openai.com/v1/chat")
                    .sseUnmatchedInboundMessageBufferSize(1000);



    SseConnectActionBuilder sendLLmQuestion = sse("prompt_send")
            .post("/completions")
            .header("Authorization", "Bearer " + api_key)
            .body(ElFileBody("body/llmRequest.json"))
            .asJson()
            .await(1).on(
                    sse.checkMessage("prompt_ttft").matching(jmesPath("data").exists())
            )
            .await(5).on(
                    sse.checkMessage("prompt_fullTime").matching(jmesPath("data").is("[DONE]"))
            );


    ScenarioBuilder prompt = scenario("Scenario").exec(
            sendLLmQuestion,
            sse("close").close()
    );

    {
        setUp(prompt.injectOpen(atOnceUsers(3))).protocols(httpProtocol);
    }
}

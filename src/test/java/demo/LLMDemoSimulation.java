package demo;

import demo.LlmMetricsTracker.LlmResponseMetric;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import io.gatling.javaapi.http.SseConnectActionBuilder;
import lombok.extern.slf4j.Slf4j;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.sse;


@Slf4j
@SuppressWarnings("unused")
public class LLMDemoSimulation extends Simulation {


    String api_key = "YOUR_KEY";

    HttpProtocolBuilder httpProtocol =
            http.baseUrl("https://api.openai.com/v1/chat")
                    .sseUnmatchedInboundMessageBufferSize(1000);

    SseConnectActionBuilder sendLLmQuestion = sse("prompt_send")
            .post("/completions")
            .header("Authorization", "Bearer " + api_key)
            .body(ElFileBody("body/llmRequest.json"))
            .asJson();

    ScenarioBuilder prompt = scenario("Scenario").exec(
            sendLLmQuestion,
            asLongAs("#{stop.isUndefined()}").on(
                    sse.processUnmatchedMessages(LlmMetricsTracker::handleSseMessages)
            ),
            dummy("prompt_TTFT", "#{metrics.ttft}"),
            dummy("prompt_FullTime", "#{metrics.fullTime}"),
            sse("close").close(),
            exec(session -> {
                LlmResponseMetric metrics = session.get("metrics");
                log.info("LLM metrics ===> {}", metrics);
                return session;
            })

    );


    {
        setUp(prompt.injectOpen(atOnceUsers(1))).protocols(httpProtocol);
    }
}

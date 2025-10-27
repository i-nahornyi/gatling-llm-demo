package demo;

import io.gatling.http.action.sse.SseInboundMessage;
import io.gatling.javaapi.core.Session;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class LlmMetricsTracker {

    public static Session handleSseMessages(List<SseInboundMessage> messages, Session session) {
        long currentTime = System.currentTimeMillis();
        long startTime = session.contains("startTime") ? session.getLong("startTime") : currentTime;


        LlmResponseMetric metrics = session.contains("metrics")
                ? (LlmResponseMetric) session.get("metrics")
                : new LlmResponseMetric(0, 0, new AtomicInteger(0));


        // If first token arrived, record TTFT
        if (metrics.getTtft() == 0 && !messages.isEmpty()) {
            metrics.setTtft((int) (currentTime - startTime));
        }

        messages.forEach(chunk -> {
            ///// Debug
            ///// log.info("====> {}",chunk.message());
            metrics.chunksCounter.incrementAndGet();
        });

        // Check for DONE
        boolean done = messages.stream().anyMatch(m -> m.message().contains("{\"data\":\"[DONE]\"}"));

        if (done) {
            metrics.setFullTime((int) (currentTime - startTime));
            session = session.set("stop", true);
        }

        // Save everything back
        return session
                .set("metrics", metrics)
                .set("startTime",startTime);
    }

    @Data
    @AllArgsConstructor
    public static class LlmResponseMetric {
        private int ttft;
        private int fullTime;
        private AtomicInteger chunksCounter;
    }
}



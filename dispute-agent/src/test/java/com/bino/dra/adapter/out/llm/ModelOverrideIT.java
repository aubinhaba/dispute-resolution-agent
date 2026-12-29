package com.bino.dra.adapter.out.llm;

import com.bino.dra.testsupport.FakeAnthropicServer;
import com.bino.dra.testsupport.NoDatabase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

// A model retirement comes with 60 days' notice, and models from Claude 4.7 on answer 400 to a
// non-default temperature: the migration must be two variables, proved here without a key
@NoDatabase
@SpringBootTest(properties = {
        "spring.ai.anthropic.api-key=fake-key-never-sent-to-anthropic",
        "DRA_MODEL=claude-haiku-5-5",
        "DRA_MODEL_TEMPERATURE="})
class ModelOverrideIT {

    private static final FakeAnthropicServer anthropic = FakeAnthropicServer.start();

    @DynamicPropertySource
    static void endpoints(DynamicPropertyRegistry registry) {
        registry.add("spring.ai.anthropic.base-url", anthropic::baseUrl);
    }

    @Autowired
    private ChatClient.Builder chatClientBuilder;

    @AfterAll
    static void stop() {
        anthropic.close();
    }

    @Test
    void an_overridden_model_and_an_emptied_temperature_reach_the_wire() {
        anthropic.answerText("ok", 10, 5);

        chatClientBuilder.build().prompt().user("dispute").call().content();

        String body = anthropic.requests().getFirst().body();
        assertThat(body).contains("\"model\":\"claude-haiku-5-5\"");
        assertThat(body).doesNotContain("temperature");
    }
}

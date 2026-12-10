package ca.jackielhx.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.PromptMessage;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;

@SpringBootTest
@ActiveProfiles("test")
class ImportHistoricalApplicationsPromptTest {

    @Autowired
    private ImportHistoricalApplicationsPrompt prompt;

    @Test
    void includesGivenSource() {
        GetPromptResult result = prompt.importHistoricalApplications("email");

        assertThat(result.messages()).hasSize(1);
        PromptMessage message = result.messages().get(0);
        assertThat(message.role()).isEqualTo(Role.USER);
        assertThat(((TextContent) message.content()).text()).contains("Source: email");
    }

    @Test
    void fallsBackWhenSourceMissing() {
        assertThat(textOf(prompt.importHistoricalApplications(null))).contains("Source: not specified");
        assertThat(textOf(prompt.importHistoricalApplications("  "))).contains("Source: not specified");
    }

    private String textOf(GetPromptResult result) {
        return ((TextContent) result.messages().get(0).content()).text();
    }
}

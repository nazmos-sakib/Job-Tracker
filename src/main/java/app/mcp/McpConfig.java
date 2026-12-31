package app.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(
        name = "tracker.database-ready",
        havingValue = "true"
)
public class McpConfig {

    @Bean
    public ToolCallbackProvider jobApplicationToolProvider(
            JobApplicationTools jobApplicationTools) {

        return MethodToolCallbackProvider.builder()

                .toolObjects(jobApplicationTools)

                .build();
    }
}
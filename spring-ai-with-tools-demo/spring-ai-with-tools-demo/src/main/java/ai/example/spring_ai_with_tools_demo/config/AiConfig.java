package ai.example.spring_ai_with_tools_demo.config;

import ai.example.spring_ai_with_tools_demo.tool.PortfolioAnalysisTool;
import ai.example.spring_ai_with_tools_demo.tool.StockPriceTool;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.chat.client.ChatClient;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, StockPriceTool tool) {
        return builder
                .defaultTools(tool)  // register both tools
                .build();
    }
}


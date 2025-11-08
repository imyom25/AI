package ai.example.spring_ai_with_tools_demo.tool;

import ai.example.spring_ai_with_tools_demo.data.Portfolio;
import ai.example.spring_ai_with_tools_demo.model.Stock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PortfolioAnalysisTool {

    private final ChatClient chatClient;
    private final StockPriceTool stockPriceTool;

    @Autowired
    public PortfolioAnalysisTool(ChatClient chatClient, StockPriceTool stockPriceTool) {
        this.chatClient = chatClient;
        this.stockPriceTool = stockPriceTool;
    }

    @Tool(description = "Analyze a stock portfolio: takes portfolio details and returns summary including gains/losses.")
    public String analyzePortfolio(String userPrompt) {
        // enrich the user prompt with current stock prices
        StringBuilder enrichedPrompt = new StringBuilder(userPrompt);
        enrichedPrompt.append("\n\nHere are the latest stock prices I fetched:\n");
        log.info("enrichedPrompt: {}", enrichedPrompt);
        for (Stock stock : Portfolio.SHARES) {
            double latestPrice = stockPriceTool.getStockPrice(stock.symbol());
            enrichedPrompt.append(String.format("- %s: ₹%.2f\n", stock.symbol(), latestPrice));
        }
        log.info("called analyzePortfolio tool for summary");
        enrichedPrompt.append("\nPlease use these updated prices in the calculation.");

        return chatClient.prompt()
                .user(enrichedPrompt.toString())
                .call()
                .content();
    }
}


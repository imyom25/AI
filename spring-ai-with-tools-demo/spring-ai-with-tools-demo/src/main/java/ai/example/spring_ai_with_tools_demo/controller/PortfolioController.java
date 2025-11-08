package ai.example.spring_ai_with_tools_demo.controller;

import ai.example.spring_ai_with_tools_demo.data.Portfolio;
import ai.example.spring_ai_with_tools_demo.tool.PortfolioAnalysisTool;
import ai.example.spring_ai_with_tools_demo.tool.StockPriceTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class PortfolioController {

    private final PortfolioAnalysisTool portfolioAnalysisTool;

    public PortfolioController(PortfolioAnalysisTool portfolioAnalysisTool) {
        this.portfolioAnalysisTool = portfolioAnalysisTool;
    }

    /**
     * Handles the request to get a summary of the stock portfolio.
     * The LLM will use the getStockPrice tool to fetch data and then generate a summary.
     */
    @GetMapping("/portfolio/summary")
    public String getPortfolioSummary() {
        // This is the core prompt for the LLM. It provides the context of the portfolio.
        String userPrompt = """
            I have the following Indian stock portfolio.
            My initial investment value was ₹%.2f.
            My holdings are: %s.
            Provide a detailed summary of my portfolio's current value,
            the total gain or loss in rupees and as a percentage,
            and describe the overall performance.
            """.formatted(Portfolio.INITIAL_PORTFOLIO_VALUE, Portfolio.SHARES);

        return portfolioAnalysisTool.analyzePortfolio(userPrompt);
    }

//    @GetMapping("/current/price")
//    public String getCurrentPriceOfStock(@RequestParam String symbol) {
//        // This is the core prompt for the LLM. It provides the context of the portfolio.
//        String userPrompt = """
//            I have the following Indian stock portfolio.
//            My initial investment value was ₹%.2f.
//            My holdings are: %s.
//            Provide a detailed summary of my portfolio's current value,
//            the total gain or loss in rupees and as a percentage,
//            and describe the overall performance.
//            """.formatted(Portfolio.INITIAL_PORTFOLIO_VALUE, Portfolio.SHARES);
//
//        // This is the main interaction. The LLM will receive the user prompt and our tools.
//        // It will decide to call the getStockPrice tool for each stock to get the required data.
//                .tools(stockPriceTool)
//                .user(userPrompt)
//                .call()
//                .content();
//        log.info(aiResponse);
//        return aiResponse;
//    }
}
package ai.example.spring_ai_with_tools_demo.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StockPriceTool {

    // A mock data source for Indian stock prices
    // In a real-world app, this would be an API call to a service like Groww, Twelve Data, or Finnhub.
    private static final java.util.Map<String, Double> MOCK_PRICES = java.util.Map.of(
            "RELIANCE", 2950.00,
            "TCS", 3800.00,
            "INFY", 1550.00,
            "HDFCBANK", 1600.00
    );

    /**
     * This method is a tool that fetches the current or last closed price of a stock.
     * The description is critical; it must clearly explain the tool's purpose to the LLM.
     *
     * @param symbol The stock's ticker symbol on the Nifty exchange (e.g., RELIANCE).
     * @return The last closed price of the stock.
     */
    @Tool(description = "Fetches the current or last closed price of an Indian stock on the Nifty exchange. The stock symbol must be a valid Indian stock ticker.")
    public double getStockPrice(String symbol) {
        // Here, we simulate a network call to a stock API.
        // The LLM will call this method with the stock symbol from the prompt.
        log.info("Calling getStockPrice tool now for {}", symbol);
        Double price = MOCK_PRICES.get(symbol.toUpperCase());
        if (price == null) {
            throw new IllegalArgumentException("Unknown stock symbol: " + symbol);
        }
        return price;
    }
}

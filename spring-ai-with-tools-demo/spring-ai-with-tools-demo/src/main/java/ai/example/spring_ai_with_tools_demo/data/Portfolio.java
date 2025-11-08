package ai.example.spring_ai_with_tools_demo.data;

import ai.example.spring_ai_with_tools_demo.model.Stock;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
public class Portfolio {

    public static final List<Stock> SHARES = List.of(
            new Stock("RELIANCE", 10, 1000),
            new Stock("TCS", 5, 100),
            new Stock("INFY", 15, 800),
            new Stock("HDFCBANK", 20, 570)
    );

    public static final double INITIAL_PORTFOLIO_VALUE = 33900;
}
package troove.interview.demo.repo;

import org.springframework.stereotype.Repository;
import troove.interview.demo.models.Portfolio;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PortfolioRepository {
    private final Map<String, Portfolio> portfolioMap = new ConcurrentHashMap<>();

    public Portfolio save(Portfolio portfolio) {
        portfolioMap.put(portfolio.getUserId(), portfolio);
        return portfolio;
    }

    public Optional<Portfolio> findByUserId(String userId) {
        return Optional.ofNullable(portfolioMap.get(userId));
    }
}
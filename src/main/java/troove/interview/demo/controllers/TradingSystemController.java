package troove.interview.demo.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import troove.interview.demo.models.Asset;
import troove.interview.demo.models.Portfolio;
import troove.interview.demo.models.TradeType;
import troove.interview.demo.models.User;
import troove.interview.demo.repo.PortfolioRepository;
import troove.interview.demo.repo.UserRepository;
import troove.interview.demo.services.RankingService;
import troove.interview.demo.services.TradingService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TradingSystemController {

    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final TradingService tradingService;
    private final RankingService rankingService;

    // 1. Create User
    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestParam String userId, @RequestParam String username) {
        User user = User.builder()
                .userId(userId)
                .username(username)
                .build();

        userRepository.save(user);
        rankingService.updateLeaderboardRanks();
        return ResponseEntity.ok(user);
    }

    // 2. Create Portfolio
    @PostMapping("/portfolios")
    public ResponseEntity<Portfolio> createPortfolio(@RequestParam String userId,
                                                     @RequestParam(defaultValue = "10000") BigDecimal initialCash) {
        Portfolio portfolio = Portfolio.builder()
                .userId(userId)
                .cashBalance(initialCash)
                .build();

        portfolioRepository.save(portfolio);
        return ResponseEntity.ok(portfolio);
    }

    // 3. Add Asset directly to Portfolio
    @PostMapping("/portfolios/{userId}/assets")
    public ResponseEntity<Portfolio> addAsset(@PathVariable String userId, @RequestBody Asset asset) {
        Portfolio portfolio = portfolioRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found"));

        portfolio.findAssetById(asset.getAssetId())
                .ifPresentOrElse(
                        a -> a.setQuantity(a.getQuantity() + asset.getQuantity()),
                        () -> portfolio.getAssets().add(asset)
                );
        portfolioRepository.save(portfolio);
        return ResponseEntity.ok(portfolio);
    }

    // 4. Trade Assets (Buy / Sell)
    @PostMapping("/trade")
    public ResponseEntity<String> tradeAsset(@RequestParam String userId,
                                             @RequestParam TradeType tradeType,
                                             @RequestBody Asset asset) {
        tradingService.executeTrade(userId, tradeType, asset);
        return ResponseEntity.ok("Trade executed successfully!");
    }

    // 5. Get User Stats (Gems & Rank)
    @GetMapping("/users/{userId}/stats")
    public ResponseEntity<Map<String, Object>> getUserStats(@PathVariable String userId) {
        rankingService.updateLeaderboardRanks();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Map<String, Object> stats = new HashMap<>();
        stats.put("userId", user.getUserId());
        stats.put("username", user.getUsername());
        stats.put("gemCount", user.getGemCount());
        stats.put("rank", user.getRank());
        stats.put("totalTrades", user.getTotalTradesCount());
        return ResponseEntity.ok(stats);
    }

    // 6. Get Top N Leaderboard
    @GetMapping("/leaderboard")
    public ResponseEntity<List<User>> getLeaderboard(@RequestParam(defaultValue = "10") int top) {
        return ResponseEntity.ok(rankingService.getTopUsers(top));
    }
}
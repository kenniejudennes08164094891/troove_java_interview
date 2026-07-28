package troove.interview.demo.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import troove.interview.demo.models.Asset;
import troove.interview.demo.models.Portfolio;
import troove.interview.demo.models.TradeType;
import troove.interview.demo.models.User;
import troove.interview.demo.repo.PortfolioRepository;
import troove.interview.demo.repo.UserRepository;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TradingService {

    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final RankingService rankingService;

    public synchronized void executeTrade(String userId, TradeType tradeType, Asset targetAsset) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        Portfolio portfolio = portfolioRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Portfolio not found for user: " + userId));

        BigDecimal totalCost = targetAsset.getPrice().multiply(BigDecimal.valueOf(targetAsset.getQuantity()));

        if (tradeType == TradeType.BUY) {
            // Validate cash balance
            if (portfolio.getCashBalance().compareTo(totalCost) < 0) {
                throw new IllegalStateException("Insufficient cash funds to perform buy order.");
            }
            portfolio.setCashBalance(portfolio.getCashBalance().subtract(totalCost));

            Optional<Asset> existingAsset = portfolio.findAssetById(targetAsset.getAssetId());
            if (existingAsset.isPresent()) {
                Asset asset = existingAsset.get();
                asset.setQuantity(asset.getQuantity() + targetAsset.getQuantity());
                asset.setPrice(targetAsset.getPrice());
            } else {
                portfolio.getAssets().add(
                        Asset.builder()
                                .assetId(targetAsset.getAssetId())
                                .name(targetAsset.getName())
                                .quantity(targetAsset.getQuantity())
                                .price(targetAsset.getPrice())
                                .build()
                );
            }

        } else if (tradeType == TradeType.SELL) {
            Asset existingAsset = portfolio.findAssetById(targetAsset.getAssetId())
                    .orElseThrow(() -> new IllegalArgumentException("Asset not found in portfolio"));

            if (existingAsset.getQuantity() < targetAsset.getQuantity()) {
                throw new IllegalStateException("Insufficient asset quantity to sell.");
            }

            existingAsset.setQuantity(existingAsset.getQuantity() - targetAsset.getQuantity());
            if (existingAsset.getQuantity() == 0) {
                portfolio.getAssets().remove(existingAsset);
            }
            portfolio.setCashBalance(portfolio.getCashBalance().add(totalCost));
        }

        portfolioRepository.save(portfolio);

        // Calculate Gems and update Leaderboard
        processGamification(user);
        rankingService.updateLeaderboardRanks();
    }

    private void processGamification(User user) {
        user.incrementTradeCount();

        // Base Gem Reward per trade
        int gemsEarned = 1;

        // Milestone Bonuses
        if (user.getTotalTradesCount() == 5) {
            gemsEarned += 5;
        } else if (user.getTotalTradesCount() == 10) {
            gemsEarned += 10;
        }

        user.addGems(gemsEarned);
        userRepository.save(user);
    }
}
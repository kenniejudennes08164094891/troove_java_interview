package troove.interview.demo.tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import troove.interview.demo.models.Asset;
import troove.interview.demo.models.Portfolio;
import troove.interview.demo.models.TradeType;
import troove.interview.demo.models.User;
import troove.interview.demo.repo.PortfolioRepository;
import troove.interview.demo.repo.UserRepository;
import troove.interview.demo.services.RankingService;
import troove.interview.demo.services.TradingService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TradingServiceTest {

    private UserRepository userRepository;
    private PortfolioRepository portfolioRepository;
    private RankingService rankingService;
    private TradingService tradingService;

    @BeforeEach
    void setUp() {
        userRepository= new UserRepository();
        portfolioRepository = new PortfolioRepository();
        rankingService = new RankingService(userRepository);
        tradingService = new TradingService(userRepository, portfolioRepository, rankingService);
    }

    @Test
    void testGemsAndMilestonesWithLombok() {
        User user = User.builder().userId("u1").username("Alice").build();
        userRepository.save(user);

        Portfolio portfolio = Portfolio.builder()
                .userId("u1")
                .cashBalance(new BigDecimal("1000.00"))
                .build();
        portfolioRepository.save(portfolio);

        Asset asset = Asset.builder()
                .assetId("AAPL")
                .name("Apple Inc.")
                .quantity(1)
                .price(new BigDecimal("10.00"))
                .build();

        // 4 trades = 4 gems
        for (int i = 0; i < 4; i++) {
            tradingService.executeTrade("u1", TradeType.BUY, asset);
        }
        assertEquals(4, userRepository.findById("u1").get().getGemCount());

        // 5th trade triggers milestone (+5 bonus) = 4 + 1 (base) + 5 (bonus) = 10 gems
        tradingService.executeTrade("u1", TradeType.BUY, asset);
        assertEquals(10, userRepository.findById("u1").get().getGemCount());
    }

    @Test
    void testRankingTies() {
        User u1 = User.builder().userId("1").username("Alice").gemCount(20).build();
        User u2 = User.builder().userId("2").username("Bob").gemCount(20).build();
        User u3 = User.builder().userId("3").username("Charlie").gemCount(10).build();

        userRepository.save(u1);
        userRepository.save(u2);
        userRepository.save(u3);

        List<User> topUsers = rankingService.getTopUsers(10);

        assertEquals(1, topUsers.stream().filter(u -> u.getUserId().equals("1")).findFirst().get().getRank());
        assertEquals(1, topUsers.stream().filter(u -> u.getUserId().equals("2")).findFirst().get().getRank());
        assertEquals(3, topUsers.stream().filter(u -> u.getUserId().equals("3")).findFirst().get().getRank());
    }
}
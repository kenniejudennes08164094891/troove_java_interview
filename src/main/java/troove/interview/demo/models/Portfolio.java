package troove.interview.demo.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import troove.interview.demo.models.Asset;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Portfolio {
    private String userId;

    @Builder.Default
    private BigDecimal cashBalance = BigDecimal.ZERO;

    @Builder.Default
    private List<Asset> assets = new ArrayList<>();

    // Business Logic Method: Dynamic portfolio valuation
    public BigDecimal getPortfolioValue() {
        BigDecimal totalAssetValue = assets.stream()
                .map(a -> a.getPrice().multiply(BigDecimal.valueOf(a.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return cashBalance.add(totalAssetValue);
    }

    public Optional<Asset> findAssetById(String assetId) {
        return assets.stream()
                .filter(a -> a.getAssetId().equalsIgnoreCase(assetId))
                .findFirst();
    }
}
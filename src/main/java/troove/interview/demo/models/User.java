package troove.interview.demo.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    private String userId;
    private String username;

    @Builder.Default
    private int gemCount = 0;

    @Builder.Default
    private int rank = 0;

    @Builder.Default
    private int totalTradesCount = 0;

    // Domain helper methods
    public void addGems(int count) {
        this.gemCount += count;
    }

    public void incrementTradeCount() {
        this.totalTradesCount++;
    }
}
package troove.interview.demo.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import troove.interview.demo.models.User;
import troove.interview.demo.repo.UserRepository;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RankingService {

    private final UserRepository userRepository;

    /**
     * Dynamically updates user ranks handling ties appropriately (1224 style ranking).
     */
    public synchronized void updateLeaderboardRanks() {
        List<User> sortedUsers = userRepository.findAll().stream()
                .sorted(Comparator.comparingInt(User::getGemCount).reversed())
                .collect(Collectors.toList());

        int currentRank = 1;
        for (int i = 0; i < sortedUsers.size(); i++) {
            if (i > 0 && sortedUsers.get(i).getGemCount() < sortedUsers.get(i - 1).getGemCount()) {
                currentRank = i + 1; // Competition ranking rule
            }
            User user = sortedUsers.get(i);
            user.setRank(currentRank);
            userRepository.save(user);
        }
    }

    public List<User> getTopUsers(int topN) {
        updateLeaderboardRanks();
        return userRepository.findAll().stream()
                .sorted(Comparator.comparingInt(User::getRank))
                .limit(topN)
                .collect(Collectors.toList());
    }
}
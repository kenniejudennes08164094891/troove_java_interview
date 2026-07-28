package troove.interview.demo.repo;

import org.springframework.stereotype.Repository;
import troove.interview.demo.models.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UserRepository {

    // In-memory data store for users
    private final Map<String, User> userMap = new ConcurrentHashMap<>();

    public void save(User user) {
        userMap.put(user.getUserId(), user);
    }

    public Optional<User> findById(String userId) {
        return Optional.ofNullable(userMap.get(userId));
    }

    public List<User> findAll() {
        return new ArrayList<>(userMap.values());
    }

    public boolean existsById(String userId) {
        return userMap.containsKey(userId);
    }
}
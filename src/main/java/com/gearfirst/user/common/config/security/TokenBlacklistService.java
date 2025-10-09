package com.gearfirst.user.common.config.security;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.List;
import java.util.stream.Collectors;
import com.gearfirst.user.api.auth.util.JwtProvider;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class TokenBlacklistService {
    private final Map<String, Long> blacklist = new ConcurrentHashMap<>();

    public void blacklist(String token) {
        blacklist.put(token, System.currentTimeMillis());
    }

    public boolean isBlacklisted(String token) {
        return blacklist.containsKey(token);
    }

    @Autowired
    private JwtProvider jwtProvider;
    // 토큰-사용자 매핑
    private final Map<Long, List<String>> userTokenMap = new ConcurrentHashMap<>();

    public void storeToken(Long userId, String token) {
        userTokenMap.compute(userId, (k, v) -> {
            if (v == null) v = new java.util.ArrayList<>();
            v.add(token);
            return v;
        });
    }

    public List<String> getTokensByUser(Long userId) {
        return userTokenMap.getOrDefault(userId, List.of());
    }

    public void blacklistAllForUser(Long userId) {
        List<String> tokens = getTokensByUser(userId);
        for (String token : tokens) {
            blacklist(token);
        }
        userTokenMap.remove(userId);
    }

    public List<String> getAllTokens() {
        return userTokenMap.values().stream().flatMap(List::stream).collect(Collectors.toList());
    }
}

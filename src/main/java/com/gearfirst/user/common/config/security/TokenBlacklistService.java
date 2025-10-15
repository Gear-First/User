package com.gearfirst.user.common.config.security;

import com.gearfirst.user.api.auth.util.JwtProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class TokenBlacklistService {
    private final Map<String, Long> blacklist = new ConcurrentHashMap<>();

    // 사용자 자체 블랙리스트(세션 강제 종료 이후 로그인/재발급/로그아웃 모두 차단)
    private final Set<Long> userBlacklist = java.util.Collections.newSetFromMap(new ConcurrentHashMap<Long, Boolean>());
    // 토큰-사용자 매핑
    private final Map<Long, List<String>> userTokenMap = new ConcurrentHashMap<>();
    @Autowired
    private JwtProvider jwtProvider;


    public void blacklist(String token) {
        blacklist.put(token, System.currentTimeMillis());
    }

    public boolean isBlacklisted(String token) {
        return blacklist.containsKey(token);
    }

    // 사용자 블랙리스트 관리
    public void blacklistUser(Long userId) {
        userBlacklist.add(userId);
    }

    public void unblacklistUser(Long userId) {
        userBlacklist.remove(userId);
    }

    public boolean isUserBlacklisted(Long userId) {
        return userBlacklist.contains(userId);
    }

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
        // 사용자 자체도 블랙리스트 처리하여 향후 로그인/재발급 등 차단
        blacklistUser(userId);
    }

    public List<String> getAllTokens() {
        return userTokenMap.values().stream().flatMap(List::stream).collect(Collectors.toList());
    }
}

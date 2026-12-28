package com.example.demo.service;

import com.example.demo.dto.LoginUser;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存 token 服务：
 * - token 是 UUID 字符串；
 * - 有效期 12 小时；
 * - 退出时从 map 中删除，旧 token 立即失效；
 * - 服务重启后所有 token 失效，需要重新登录。
 */
@Service
public class TokenService {

    private static final Duration TOKEN_TTL = Duration.ofHours(12);

    private final Map<String, TokenEntry> tokens = new ConcurrentHashMap<>();

    public String issue(LoginUser user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokens.put(token, new TokenEntry(user, Instant.now().plus(TOKEN_TTL)));
        return token;
    }

    public LoginUser parse(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        TokenEntry entry = tokens.get(token);
        if (entry == null) {
            return null;
        }
        if (!entry.expiresAt.isAfter(Instant.now())) {
            tokens.remove(token);
            return null;
        }
        return entry.user;
    }

    public void revoke(String token) {
        if (token != null) {
            tokens.remove(token);
        }
    }

    private static final class TokenEntry {
        private final LoginUser user;
        private final Instant expiresAt;

        private TokenEntry(LoginUser user, Instant expiresAt) {
            this.user = user;
            this.expiresAt = expiresAt;
        }
    }
}

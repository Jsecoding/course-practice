package com.example.demo.service;

import com.example.demo.dto.LoginUser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class TokenServiceTest {

    @Test
    void issueParseAndRevoke() {
        TokenService tokenService = new TokenService();
        LoginUser user = new LoginUser(1, "admin", "系统管理员", "ADMIN");

        String token = tokenService.issue(user);
        assertNotNull(token);

        LoginUser parsed = tokenService.parse(token);
        assertNotNull(parsed);
        assertEquals("admin", parsed.getUsername());

        tokenService.revoke(token);
        assertNull(tokenService.parse(token));
    }

    @Test
    void parseInvalidTokenReturnsNull() {
        TokenService tokenService = new TokenService();
        assertNull(tokenService.parse(null));
        assertNull(tokenService.parse(""));
        assertNull(tokenService.parse("not-exists"));
    }
}

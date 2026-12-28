package com.example.demo.interceptor;

import com.example.demo.dto.LoginUser;
import com.example.demo.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.PrintWriter;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthInterceptorTest {

    @Mock
    private TokenService tokenService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private AuthInterceptor authInterceptor;

    @Test
    void missingTokenReturns401() throws Exception {
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Authorization")).thenReturn(null);
        PrintWriter writer = mock(PrintWriter.class);
        when(response.getWriter()).thenReturn(writer);

        boolean passed = authInterceptor.preHandle(request, response, new Object());

        assertFalse(passed);
        verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        verify(writer).write(
                "{\"code\":401,\"flag\":false,\"message\":\"未登录或登录已过期\",\"data\":null,\"count\":null}");
    }

    @Test
    void validTokenSetsCurrentUserAndToken() throws Exception {
        LoginUser user = new LoginUser(1, "admin", "系统管理员", "ADMIN");
        when(request.getMethod()).thenReturn("GET");
        when(request.getHeader("Authorization")).thenReturn("Bearer token-1");
        when(tokenService.parse("token-1")).thenReturn(user);

        boolean passed = authInterceptor.preHandle(request, response, new Object());

        assertTrue(passed);
        verify(request).setAttribute(AuthInterceptor.CURRENT_USER, user);
        verify(request).setAttribute(AuthInterceptor.AUTH_TOKEN, "token-1");
    }
}

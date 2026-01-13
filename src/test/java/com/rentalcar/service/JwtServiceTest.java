package com.rentalcar.service;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @InjectMocks
    private JwtService jwtService;

    private static final String SECRET = "mySecretKeyForJWTTokenGeneration12345678901234567890";
    private static final Long EXPIRATION = 86400000L; // 24 hours

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtService, "secret", SECRET);
        ReflectionTestUtils.setField(jwtService, "expiration", EXPIRATION);
    }

    @Test
    void testGenerateToken_Success() {
        String token = jwtService.generateToken("testuser", "USER");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testGenerateToken_DifferentRoles() {
        String userToken = jwtService.generateToken("user", "USER");
        String adminToken = jwtService.generateToken("admin", "ADMIN");

        assertNotNull(userToken);
        assertNotNull(adminToken);
        assertNotEquals(userToken, adminToken);
    }

    @Test
    void testGetUsernameFromToken_Success() {
        String token = jwtService.generateToken("testuser", "USER");
        String username = jwtService.getUsernameFromToken(token);

        assertEquals("testuser", username);
    }

    @Test
    void testGetRoleFromToken_Success() {
        String token = jwtService.generateToken("testuser", "USER");
        String role = jwtService.getRoleFromToken(token);

        assertEquals("USER", role);
    }

    @Test
    void testGetRoleFromToken_Admin() {
        String token = jwtService.generateToken("admin", "ADMIN");
        String role = jwtService.getRoleFromToken(token);

        assertEquals("ADMIN", role);
    }

    @Test
    void testGetExpirationDateFromToken_Success() {
        String token = jwtService.generateToken("testuser", "USER");
        Date expiration = jwtService.getExpirationDateFromToken(token);

        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void testValidateToken_ValidToken() {
        String token = jwtService.generateToken("testuser", "USER");
        Boolean isValid = jwtService.validateToken(token);

        assertTrue(isValid);
    }

    @Test
    void testValidateToken_InvalidToken() {
        String invalidToken = "invalid.token.here";
        
        Boolean isValid = jwtService.validateToken(invalidToken);

        assertFalse(isValid);
    }

    @Test
    void testValidateToken_ExpiredToken() {
        // Set expiration to 1ms to create an expired token
        ReflectionTestUtils.setField(jwtService, "expiration", -1000L);
        String token = jwtService.generateToken("testuser", "USER");
        
        // Wait a bit to ensure token is expired
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Reset expiration for other tests
        ReflectionTestUtils.setField(jwtService, "expiration", EXPIRATION);
        
        Boolean isValid = jwtService.validateToken(token);

        assertFalse(isValid);
    }

    @Test
    void testGetClaimFromToken_Success() {
        String token = jwtService.generateToken("testuser", "USER");
        Claims claims = jwtService.getClaimFromToken(token, claims1 -> claims1);

        assertNotNull(claims);
        assertEquals("testuser", claims.getSubject());
        assertEquals("USER", claims.get("role", String.class));
    }

    @Test
    void testTokenContainsCorrectClaims() {
        String username = "testuser";
        String role = "ADMIN";
        String token = jwtService.generateToken(username, role);

        String extractedUsername = jwtService.getUsernameFromToken(token);
        String extractedRole = jwtService.getRoleFromToken(token);
        Date expiration = jwtService.getExpirationDateFromToken(token);

        assertEquals(username, extractedUsername);
        assertEquals(role, extractedRole);
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void testDifferentUsersGenerateDifferentTokens() {
        String token1 = jwtService.generateToken("user1", "USER");
        String token2 = jwtService.generateToken("user2", "USER");

        assertNotEquals(token1, token2);
        
        assertEquals("user1", jwtService.getUsernameFromToken(token1));
        assertEquals("user2", jwtService.getUsernameFromToken(token2));
    }
}

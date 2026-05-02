package com.courier.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory session service.
 * In the original console app the "session" was the active Scanner loop.
 * Here we issue a UUID token on login and map it to the username.
 */
@Service
public class SessionService {

    // token → username
    private final Map<String, String> tokenToUsername = new ConcurrentHashMap<>();
    // token → role
    private final Map<String, String> tokenToRole     = new ConcurrentHashMap<>();

    /** Creates a new session token for the given user and role. */
    public String createSession(String username, String role) {
        String token = UUID.randomUUID().toString();
        tokenToUsername.put(token, username);
        tokenToRole.put(token, role);
        return token;
    }

    /** Returns the username for a token, or null if not found. */
    public String getUsernameForToken(String token) {
        if (token == null) return null;
        return tokenToUsername.get(token);
    }

    /** Returns the role for a token, or null if not found. */
    public String getRoleForToken(String token) {
        if (token == null) return null;
        return tokenToRole.get(token);
    }

    /** Validates that the token exists and belongs to the given role. */
    public boolean isAuthorized(String token, String requiredRole) {
        String role = getRoleForToken(token);
        return requiredRole.equals(role);
    }

    /** Removes the session (logout). */
    public void invalidateSession(String token) {
        tokenToUsername.remove(token);
        tokenToRole.remove(token);
    }
}

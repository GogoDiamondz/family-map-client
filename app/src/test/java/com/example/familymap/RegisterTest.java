package com.example.familymap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static java.util.UUID.randomUUID;

import org.junit.Before;
import org.junit.Test;

import requests.RegisterRequest;
import results.RegisterResult;

public class RegisterTest {
    private ServerProxy server;

    @Before
    public void setUp() {
        String serverHost = "localhost";
        String serverPort = "8080";
        server = new ServerProxy(serverHost, serverPort);
    }

    @Test
    public void registerSuccess() {
        String username = randomUUID().toString();
        RegisterRequest request = new RegisterRequest(username, "password", "user@test.com", "Mr", "Test", "m");
        RegisterResult result = server.register(request);

        assertTrue(result.isSuccess());
        assertEquals(username, result.getUsername());
        assertNotNull(result.getUsername());
        assertNotNull(result.getPersonID());
        assertNotNull(result.getAuthtoken());
    }

    /**
     * Tries to register a user that already exists.
     */
    @Test
    public void registerFail() {
        RegisterRequest request = new RegisterRequest("sheila", "parker", "user@test.com", "Sheila", "Parker", "f");
        RegisterResult result = server.register(request);

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().toLowerCase().contains("error"));
        assertNull(result.getUsername());
        assertNull(result.getPersonID());
        assertNull(result.getAuthtoken());
    }
}

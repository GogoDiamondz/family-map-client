package com.example.familymap;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import requests.LoginRequest;
import results.LoginResult;

public class LoginTest {
    private ServerProxy server;

    @Before
    public void setUp() {
        String serverHost = "localhost";
        String serverPort = "8080";
        server = new ServerProxy(serverHost, serverPort);
    }

    @Test
    public void loginPass() {
        LoginRequest request = new LoginRequest("sheila", "parker");
        LoginResult result = server.login(request);

        assertTrue(result.isSuccess());
        assertEquals("sheila", result.getUsername());
    }

    /**
     * Invalid credentials
     */
    @Test
    public void loginFail() {
        LoginRequest request = new LoginRequest("sheila", "wrong_password");
        LoginResult result = server.login(request);

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().toLowerCase().contains("error"));
        assertNull(result.getUsername());
        assertNull(result.getPersonID());
        assertNull(result.getAuthtoken());
    }
}

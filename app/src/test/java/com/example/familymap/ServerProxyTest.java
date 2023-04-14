package com.example.familymap;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import static java.util.UUID.randomUUID;

import models.Event;
import models.Person;
import requests.LoginRequest;
import requests.RegisterRequest;
import results.EventsResult;
import results.LoginResult;
import results.PersonsResult;
import results.RegisterResult;

/**
 * Pass off data must be loaded into the database for these tests to pass.
 */
public class ServerProxyTest {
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

    @Test
    public void personsPass() {
        String authtoken = server.login(new LoginRequest("sheila", "parker")).getAuthtoken();
        PersonsResult result = server.persons(authtoken);

        assertTrue(result.isSuccess());
        Person sheila = new Person("Sheila_Parker", "sheila", "Sheila",
                "Parker", "f", "Blaine_McGary", "Betty_White", "Davis_Hyer");
        assertTrue(result.getData().contains(sheila));
    }

    /**
     * Invalid authtoken
     */
    @Test
    public void personsFail() {
        PersonsResult result = server.persons("");
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().toLowerCase().contains("error"));
        assertNull(result.getData());
    }

    @Test
    public void eventsPass() {
        String authtoken = server.login(new LoginRequest("sheila", "parker")).getAuthtoken();
        EventsResult result = server.events(authtoken);

        assertTrue(result.isSuccess());
        Event sheilaBirth = new Event("Sheila_Birth", "sheila", "Sheila_Parker",
                (float) -36.1833, (float) 144.9667, "Australia", "Melbourne", "birth", 1970);
        assertTrue(result.getData().contains(sheilaBirth));
    }

    @Test
    public void eventsFail() {
        EventsResult result = server.events("");
        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().toLowerCase().contains("error"));
        assertNull(result.getData());
    }
}

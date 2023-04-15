package com.example.familymap;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import models.Event;
import requests.LoginRequest;
import results.EventsResult;

public class EventsTest {
    private ServerProxy server;

    @Before
    public void setUp() {
        String serverHost = "localhost";
        String serverPort = "8080";
        server = new ServerProxy(serverHost, serverPort);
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

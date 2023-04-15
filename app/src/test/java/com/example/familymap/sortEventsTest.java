package com.example.familymap;

import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;

import models.Event;
import requests.LoginRequest;

public class sortEventsTest {
    private ServerProxy server;
    private DataCache data;

    @Before
    public void setUp() {
        data = DataCache.getInstance();

        String serverHost = "localhost";
        String serverPort = "8080";
        server = new ServerProxy(serverHost, serverPort);
    }

    @Test
    public void sortEventsPass() {
        String authtoken = server.login(new LoginRequest("sheila", "parker")).getAuthtoken();
        data.setPersons(server.persons(authtoken).getData());
        data.setEvents(server.events(authtoken).getData());
        ArrayList<Event> events = data.getPersonEvents("Sheila_Parker");
        data.sortEvents(events);

        for (int i = 1; i < events.size(); ++i) {
            assertTrue(events.get(i).getYear() >= events.get(i - 1).getYear());
        }
    }

    /**
     * Negative test case. Sorts empty list.
     */
    @Test
    public void sortEventsEmpty() {
        ArrayList<Event> noEvents = new ArrayList<>();
        data.sortEvents(noEvents);
        assertTrue(noEvents.isEmpty());
    }

    /**
     * Negative test case. Attempts to sort null.
     */
    @Test
    public void sortEventsNull() {
        data.sortEvents(null);
    }
}

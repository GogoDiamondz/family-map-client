package com.example.familymap;

import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;

import requests.LoginRequest;

public class SearchTest {
    private DataCache data;

    @Before
    public void setUp() {
        data = DataCache.getInstance();

        String serverHost = "localhost";
        String serverPort = "8080";
        ServerProxy server = new ServerProxy(serverHost, serverPort);

        String authtoken = server.login(new LoginRequest("sheila", "parker")).getAuthtoken();

        data.setPersons(server.persons(authtoken).getData());
        data.setUserPersonID("Sheila_Parker");
        data.setEvents(server.events(authtoken).getData());
    }

    @Test
    public void searchPass() {
        ArrayList<SearchActivity.SearchResult> results = data.search("j");
        String name1 = results.get(0).getName();
        String name2 = results.get(1).getName();
        assertTrue((name1.equalsIgnoreCase("frank jones") && name2.equalsIgnoreCase("mrs jones")) ||
                (name1.equalsIgnoreCase("mrs jones") && name2.equalsIgnoreCase("frank jones")));
        assertTrue(results.get(2).getEventDetails().toLowerCase().contains("japan"));
        assertTrue(results.get(3).getEventDetails().toLowerCase().contains("java"));
    }

    /**
     * Searches an empty string
     */
    @Test
    public void searchEmpty() {
        assertTrue(data.search("").isEmpty());
    }
}

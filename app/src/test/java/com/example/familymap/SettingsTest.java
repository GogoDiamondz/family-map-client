package com.example.familymap;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;

import models.Event;
import models.Person;
import requests.LoginRequest;

public class SettingsTest {
    private DataCache data;
    private Settings settings;
    private ArrayList<Event> events;
    private ArrayList<Event> eventsToDisplay;

    @Before
    public void setUp() {
        data = DataCache.getInstance();
        eventsToDisplay = new ArrayList<>();
        settings = data.getSettings();

        String serverHost = "localhost";
        String serverPort = "8080";
        ServerProxy server = new ServerProxy(serverHost, serverPort);

        String authtoken = server.login(new LoginRequest("sheila", "parker")).getAuthtoken();

        data.setPersons(server.persons(authtoken).getData());
        data.setUserPersonID("Sheila_Parker");
        events = server.events(authtoken).getData();
        data.setEvents(events);
    }

    @Test
    public void filterNone() {
        eventsToDisplay = data.getEventsToDisplay();
        System.out.println(settings.isFemaleEvents());
        System.out.println(settings.isMaleEvents());
        System.out.println(settings.isMaternalAncestors());
        System.out.println(settings.isPaternalAncestors());
        for (Event e : events) {
            assertTrue(eventsToDisplay.contains(e));
        }
    }

    @Test
    public void filterPaternalAncestors() {
        settings.setPaternalAncestors(false);
        eventsToDisplay = data.getEventsToDisplay();
        for (String personID : data.getPaternalAncestors()) {
            for (Event e : data.getPersonEvents(personID)) {
                assertFalse(eventsToDisplay.contains(e));
            }
        }
    }

    @Test
    public void filterMaternalAncestors() {
        settings.setMaternalAncestors(false);
        eventsToDisplay = data.getEventsToDisplay();
        for (String personID : data.getMaternalAncestors()) {
            for (Event e : data.getPersonEvents(personID)) {
                assertFalse(eventsToDisplay.contains(e));
            }
        }
    }

    @Test
    public void filterMale() {
        settings.setMaleEvents(false);
        eventsToDisplay = data.getEventsToDisplay();
        for (Person p : data.getPersons()) {
            if (p.getGender().equalsIgnoreCase("m")) {
                for (Event e : data.getPersonEvents(p.getPersonID())) {
                    assertFalse(eventsToDisplay.contains(e));
                }
            }
        }
    }

    @Test
    public void filterFemale() {
        settings.setFemaleEvents(false);
        eventsToDisplay = data.getEventsToDisplay();
        for (Person p : data.getPersons()) {
            if (p.getGender().equalsIgnoreCase("f")) {
                for (Event e : data.getPersonEvents(p.getPersonID())) {
                    assertFalse(eventsToDisplay.contains(e));
                }
            }
        }
    }

    /**
     * Negative test case
     */
    @Test
    public void filterAll() {
        settings.setMaleEvents(false);
        settings.setFemaleEvents(false);
        settings.setMaternalAncestors(false);
        settings.setPaternalAncestors(false);

        eventsToDisplay = data.getEventsToDisplay();
        assertTrue(eventsToDisplay.isEmpty());
    }

    @After
    public void resetSettings() {
        settings.setMaleEvents(true);
        settings.setFemaleEvents(true);
        settings.setMaternalAncestors(true);
        settings.setPaternalAncestors(true);
    }
}

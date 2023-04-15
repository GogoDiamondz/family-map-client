package com.example.familymap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.util.Pair;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;

import models.Person;
import requests.LoginRequest;

public class FamilyRelationshipsTest {
    private DataCache data;
    private ArrayList<Pair<Person, String>> family;

    @Before
    public void setUp() {
        data = DataCache.getInstance();
        family = new ArrayList<>();

        String serverHost = "localhost";
        String serverPort = "8080";
        ServerProxy server = new ServerProxy(serverHost, serverPort);

        LoginRequest request = new LoginRequest("sheila", "parker");
        String authtoken = server.login(request).getAuthtoken();
        data.setPersons(server.persons(authtoken).getData());
    }

    @Test
    public void familyRelationshipsPass() {
        Person person = data.getPersonById(data.getUserPersonID());
        family = data.getFamily(person);

        for (Pair<Person, String> pair : family) {
            switch (pair.second.toLowerCase()) {
                case "mother":
                    assertEquals(person.getMotherID(), pair.first.getPersonID());
                case "father":
                    assertEquals(person.getFatherID(), pair.first.getPersonID());
                case "spouse":
                    assertEquals(person.getSpouseID(), pair.first.getPersonID());
                case "child":
                    if (person.getGender().equalsIgnoreCase("m")) {
                        assertEquals(person.getPersonID(), pair.first.getFatherID());
                    }
                    else if (person.getGender().equalsIgnoreCase("f")) {
                        assertEquals(person.getPersonID(), pair.first.getMotherID());
                    }
            }
        }
    }

    /**
     * Passes null to get family instead of a valid person
     */
    @Test
    public void familyRelationshipsFail() {
        family = data.getFamily(null);
        assertTrue(family.isEmpty());
    }
}

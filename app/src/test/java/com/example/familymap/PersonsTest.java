package com.example.familymap;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import models.Person;
import requests.LoginRequest;
import results.PersonsResult;

public class PersonsTest {
    private ServerProxy server;

    @Before
    public void setUp() {
        String serverHost = "localhost";
        String serverPort = "8080";
        server = new ServerProxy(serverHost, serverPort);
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
}

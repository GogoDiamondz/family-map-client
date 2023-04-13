package com.example.familymap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import models.Event;
import models.Person;

public class DataCache {

    private static DataCache instance;

    private static String userPersonID;

    private static ArrayList<Person> persons;

    private static ArrayList<String> personsToDisplay;

    private static ArrayList<Event> events;

    private static ArrayList<Event> eventsToDisplay;

    /**
     * Contains events for each person
     * key = personID
     */
    private static Map<String, ArrayList<Event>> personEvents;

    private static Set<String> paternalAncestors;

    private static Set<String> maternalAncestors;

    private static Settings settings;


    public void setUserPersonID(String userPersonID) {
        DataCache.userPersonID = userPersonID;
    }

    public String getUserPersonID() {
        return userPersonID;
    }

    public void setPersons(ArrayList<Person> persons) {
        DataCache.persons = persons;
    }

    public void setEvents(ArrayList<Event> events) {
        DataCache.events = events;
        setPaternalAncestors();
        setMaternalAncestors();
        setPersonEvents();
    }

    private void setPersonEvents() {
        for (Person person : persons) {
            String personID = person.getPersonID();
            ArrayList<Event> eventList = new ArrayList<>();
            for (Event event : events) {
                if (event.getPersonID().equals(personID)) {
                    eventList.add(event);
                }
            }
            personEvents.put(personID, eventList);
        }
    }

    private void setPaternalAncestors() {
        paternalAncestors = new HashSet<>();
        String fatherPersonID = getPersonById(userPersonID).getFatherID();
        setAncestorsHelper(fatherPersonID, paternalAncestors);
    }

    private void setMaternalAncestors() {
        maternalAncestors = new HashSet<>();
        String motherPersonID = getPersonById(userPersonID).getMotherID();
        setAncestorsHelper(motherPersonID, maternalAncestors);
    }

    private void setAncestorsHelper(String personID, Set<String> ancestors) {
        ancestors.add(personID);
        Person person = getPersonById(personID);
        String fatherID = person.getFatherID();
        if (fatherID != null) {
            setAncestorsHelper(fatherID, ancestors);
            setAncestorsHelper(person.getMotherID(), ancestors);
        }
    }

    public Set<String> getPaternalAncestors() {
        return paternalAncestors;
    }

    public Set<String> getMaternalAncestors() {
        return maternalAncestors;
    }

    /**
     * @param personID
     * @return person
     */
    public Person getPersonById(String personID) {
        for (Person person : persons) {
            if (person.getPersonID().equals(personID)) {
                return person;
            }
        }
        return null;
    }

    /**
     * @param eventID
     * @return event
     */
    public Event getEventById(String eventID) {
        for (Event event : events) {
            if (event.getEventID().equals(eventID)) {
                return event;
            }
        }
        return null;
    }

    /**
     * Returns all events associated with a particular person
     * @param personID
     * @return list of events
     */
    public ArrayList<Event> getPersonEvents(String personID) {
        return personEvents.get(personID);
    }

    public Settings getSettings() {
        return settings;
    }

    public ArrayList<String> getPersonsToDisplay() {
        return personsToDisplay;
    }

    public void setPersonsToDisplay(ArrayList<String> personIDs) {
        personsToDisplay = personIDs;
    }

    public void setEventsToDisplay(ArrayList<Event> events) {
        eventsToDisplay = events;
    }

    public ArrayList<Event> getEventsToDisplay() {
        return eventsToDisplay;
    }

    /**
     * Initializes instance if instance is null. Returns instance.
     * @return data cache
     */
    public static DataCache getInstance() {
        if (instance == null) {
            instance = new DataCache();
            userPersonID = null;
            persons = new ArrayList<>();
            events = new ArrayList<>();
            eventsToDisplay = new ArrayList<>();
            personEvents = new HashMap<>();
            paternalAncestors = new HashSet<>();
            maternalAncestors = new HashSet<>();
            settings = new Settings();
        }
        return instance;
    }

    public void clear() {
        userPersonID = null;
        persons = new ArrayList<>();
        events = new ArrayList<>();
        eventsToDisplay = new ArrayList<>();
        personEvents = new HashMap<>();
        paternalAncestors = new HashSet<>();
        maternalAncestors = new HashSet<>();
        settings = new Settings();
    }

    DataCache() {
    }
}

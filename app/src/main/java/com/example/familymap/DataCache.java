package com.example.familymap;

import android.util.ArraySet;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import models.Event;
import models.Person;
import models.User;

public class DataCache {

    private static DataCache instance;

    private static String userPersonID;

    private static ArrayList<Person> persons;

    private static ArrayList<Event> events;

    /**
     * Contains events for each person
     * key = personID
     */
    private static Map<String, List<Event>> personEvents;

    private static Set<String> paternalAncestors;

    private static Set<String> maternalAncestors;

    private static Settings settings;


    public void setUserPersonID(String userPersonID) {
        DataCache.userPersonID = userPersonID;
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
        //todo
        return null;
    }

    /**
     * Returns all events associated with a particular person
     * @param personID
     * @return list of events
     */
    public List<Event> getPersonEvents(String personID) {
        return personEvents.get(personID);
    }

    public Settings getSettings() {
        return settings;
    }

    /**
     * Initializes instance if instance is null. Returns instance.
     * @return data cache
     */
    public static DataCache getInstance() {
        if (instance == null) {
            instance = new DataCache();
            persons = new ArrayList<>();
            personEvents = new HashMap<>();
            paternalAncestors = new HashSet<>();
            maternalAncestors = new HashSet<>();
            settings = new Settings();
        }
        return instance;
    }

    DataCache() {
    }
}

package com.example.familymap;

import android.os.Build;
import android.util.Pair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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

    public ArrayList<Event> getEvents() {
        return events;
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
        if (personID != null) {
            ancestors.add(personID);
            Person person = getPersonById(personID);
            String fatherID = person.getFatherID();
            String motherID = person.getMotherID();

            setAncestorsHelper(fatherID, ancestors);
            setAncestorsHelper(motherID, ancestors);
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

    public ArrayList<Event> getEventsToDisplay() {
        // filter persons from settings
        ArrayList<String> personIDs = new ArrayList<>();

        // add user and spouse (if spouse exists)
        String userPersonID = getUserPersonID();
        personIDs.add(userPersonID);
        String spouseID = getPersonById(userPersonID).getSpouseID();
        if (spouseID != null) {
            personIDs.add(spouseID);
        }

        // add paternal ancestors
        if (getSettings().isPaternalAncestors()) {
            personIDs.addAll(getPaternalAncestors());
        }
        // add maternal ancestors
        if (getSettings().isMaternalAncestors()) {
            personIDs.addAll(getMaternalAncestors());
        }

        // exclude males if requested
        if (!getSettings().isMaleEvents()) {
            ArrayList<String> males = new ArrayList<>();
            for (String personID : personIDs) {
                if (getPersonById(personID).getGender().equals("m")) {
                    males.add(personID);
                }
            }
            personIDs.removeAll(males);
        }

        // exclude female events if requested
        if (!getSettings().isFemaleEvents()) {
            ArrayList<String> females = new ArrayList<>();
            for (String personID : personIDs) {
                if (getPersonById(personID).getGender().equals("f")) {
                    females.add(personID);
                }
            }
            personIDs.removeAll(females);
        }

        // collect events
        ArrayList<Event> events = new ArrayList<>();
        for (String personID : personIDs) {
            events.addAll(getPersonEvents(personID));
        }

        return events;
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

    public ArrayList<Person> getPersons() {
        return persons;
    }

    public ArrayList<Pair<Person, String>> getFamily(Person person) {
        if (person == null) {
            return new ArrayList<>();
        }
        ArrayList<Pair<Person, String>> family = new ArrayList<>();
        // check for mother
        String motherID = person.getMotherID();
        if (motherID != null) {
            family.add(new Pair<>(getPersonById(motherID), "Mother"));
        }
        // check for father
        String fatherID = person.getFatherID();
        if (fatherID != null) {
            family.add(new Pair<>(getPersonById(fatherID), "Father"));
        }
        // check for spouse
        String spouseID = person.getSpouseID();
        if (spouseID != null) {
            family.add(new Pair<>(getPersonById(spouseID), "Spouse"));
        }
        // check for children
        for (Person p : getPersons()) {
            String pMotherID = p.getMotherID();
            String pFatherID = p.getFatherID();
            if ((pMotherID != null && pMotherID.equals(person.getPersonID())) ||
                    (pFatherID != null && pFatherID.equals(person.getPersonID()))) {
                family.add(new Pair<>(p, "Child"));
            }
        }
        return family;
    }

    public void sortEvents(ArrayList<Event> events) {
        if (events != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                Collections.sort(events, Comparator.comparingInt(Event::getYear));
            }
        }
    }

    public ArrayList<SearchActivity.SearchResult> search(String newText) {
        if (newText.isEmpty()) {
            return new ArrayList<>();
        }

        eventsToDisplay = getEventsToDisplay();

        ArrayList<SearchActivity.SearchResult> searchResults = new ArrayList<>();

        for (Person person : getPersons()) {
            if (containsIgnoreCase(person.getFirstName(), newText) ||
                    containsIgnoreCase(person.getLastName(), newText)) {
                SearchActivity.SearchResult result = new SearchActivity.SearchResult();
                result.setType("person");
                result.setPersonID(person.getPersonID());
                result.setName(person.getFirstName() + " " + person.getLastName());
                result.setGender(person.getGender());
                searchResults.add(result);
            }
        }

        for (Event event : eventsToDisplay) {
            if (containsIgnoreCase(event.getCountry(), newText) ||
                    containsIgnoreCase(event.getCity(), newText) ||
                    containsIgnoreCase(event.getEventType(), newText) ||
                    containsIgnoreCase(event.getYear().toString(), newText)) {
                SearchActivity.SearchResult result = new SearchActivity.SearchResult();
                result.setType("event");
                result.setEventID(event.getEventID());
                result.setEventDetails(
                        event.getEventType() +
                                ": " +
                                event.getCity() +
                                ", " +
                                event.getCountry() +
                                " (" +
                                event.getYear() +
                                ")"
                );
                Person person = getPersonById(event.getPersonID());
                result.setName(person.getFirstName() + " " + person.getLastName());
                searchResults.add(result);
            }
        }

        return searchResults;
    }

    private boolean containsIgnoreCase(String input, String text) {
        if (input == null || text == null) {
            return false;
        }
        return input.toLowerCase().contains(text.toLowerCase());
    }
}

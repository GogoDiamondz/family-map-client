package com.example.familymap;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.Pair;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.ExpandableListView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Objects;

import models.Event;
import models.Person;

public class PersonActivity extends AppCompatActivity {

    private static final String LOG_TAG = "PersonActivity";
    private Person person;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_person);

        Toolbar toolbar = findViewById(R.id.person_toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle(null);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // get person from intent
        DataCache data = new DataCache();
        person = data.getPersonById(getIntent().getExtras().getString("personID"));

        // assign descriptive fields
        TextView firstNameTextView = findViewById(R.id.firstNameTextView);
        firstNameTextView.setText(person.getFirstName());

        TextView lastNameTextView = findViewById(R.id.lastNameTextView);
        lastNameTextView.setText(person.getLastName());

        TextView genderTextView = findViewById(R.id.genderTextView);
        String genderAbbrev = person.getGender();
        if (genderAbbrev.equalsIgnoreCase("m")) {
            genderTextView.setText("Male");
        }
        else if (genderAbbrev.equalsIgnoreCase("f")) {
            genderTextView.setText("Female");
        }

        // initialize ExpandableListView
        ExpandableListView expandableListView = findViewById(R.id.expandableListView);

        // add life event items
        ArrayList<Event> allLifeEvents = data.getPersonEvents(person.getPersonID());
        ArrayList<Event> lifeEvents = new ArrayList<>();
        ArrayList<Event> eventsToDisplay = data.getEventsToDisplay();
        for (Event event : allLifeEvents) {
            if (eventsToDisplay.contains(event)) {
                lifeEvents.add(event);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Collections.sort(lifeEvents, Comparator.comparingInt(Event::getYear));
        }

        // add family items
        ArrayList<Pair<Person, String>> family = new ArrayList<>();
        ArrayList<String> personsToDisplay = data.getPersonsToDisplay();
        // check for mother
        String motherID = person.getMotherID();
        if (motherID != null && personsToDisplay.contains(motherID)) {
            family.add(new Pair<>(data.getPersonById(motherID), "Mother"));
        }
        // check for father
        String fatherID = person.getFatherID();
        if (fatherID != null && personsToDisplay.contains(fatherID)) {
            family.add(new Pair<>(data.getPersonById(fatherID), "Father"));
        }
        // check for spouse
        String spouseID = person.getSpouseID();
        if (spouseID != null && personsToDisplay.contains(spouseID)) {
            family.add(new Pair<>(data.getPersonById(spouseID), "Spouse"));
        }
        // check for children
        for (String personID : personsToDisplay) {
            Person p = data.getPersonById(personID);
            String pMotherID = p.getMotherID();
            String pFatherID = p.getFatherID();
            if ((pMotherID != null && pMotherID.equals(person.getPersonID())) ||
                    (pFatherID != null && pFatherID.equals(person.getPersonID()))) {
                family.add(new Pair<>(p, "Child"));
            }
        }

        // set adapter for ExpandableListView
        expandableListView.setAdapter(new ExpandableListAdapter(lifeEvents, family));
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menu) {
        if (menu.getItemId() == android.R.id.home) {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra("fragmentToLoad", "map");
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(menu);
    }

    private class ExpandableListAdapter extends BaseExpandableListAdapter {

        private static final int LIFE_EVENTS_GROUP_POSITION = 0;
        private static final int FAMILY_GROUP_POSITION = 1;
        private final ArrayList<Event> lifeEvents;
        /**
         * Key: Person (family member)
         * Value: String (relationship to person)
         */
        private final ArrayList<Pair<Person, String>> family;

        ExpandableListAdapter(ArrayList<Event> lifeEvents, ArrayList<Pair<Person, String>> family) {
            this.lifeEvents = lifeEvents;
            this.family = family;
        }

        @Override
        public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
            View itemView;

            switch(groupPosition) {
                case LIFE_EVENTS_GROUP_POSITION:
                    itemView = getLayoutInflater().inflate(R.layout.life_events_item, parent, false);
                    initializeLifeEventsView(itemView, childPosition);
                    break;
                case FAMILY_GROUP_POSITION:
                    itemView = getLayoutInflater().inflate(R.layout.family_item, parent, false);
                    initializeFamilyView(itemView, childPosition);
                    break;
                default:
                    throw new IllegalArgumentException("Unrecognized group position: " + groupPosition);
            }

            return itemView;
        }

        private void initializeLifeEventsView(View lifeEventsItemView, final int childPosition) {
            // set event details text
            TextView eventTextView = lifeEventsItemView.findViewById(R.id.eventTextView);
            Event event = lifeEvents.get(childPosition);
            String eventDetails = event.getEventType() +
                    ": " +
                    event.getCity() +
                    ", " +
                    event.getCountry() +
                    " (" +
                    event.getYear() +
                    ")";
            eventTextView.setText(eventDetails);

            // set person name text
            TextView nameTextView = lifeEventsItemView.findViewById(R.id.lifeEventsNameTextView);
            String fullName = person.getFirstName() + " " + person.getLastName();
            nameTextView.setText(fullName);

            lifeEventsItemView.setOnClickListener(v -> {
                // start the Event Activity
                Log.println(Log.INFO, LOG_TAG, "Event Activity");
                Intent intent = new Intent(PersonActivity.this, EventActivity.class);
                intent.putExtra("eventID", event.getEventID());
                startActivity(intent);
            });
        }

        private void initializeFamilyView(View familyItemView, int childPosition) {
            // set name text
            TextView nameTextView = familyItemView.findViewById(R.id.familyNameTextView);
            Pair<Person, String> childItem = family.get(childPosition);
            Person p = childItem.first;
            String fullName = p.getFirstName() + " " + p.getLastName();
            nameTextView.setText(fullName);

            // set relationship text
            TextView relationshipTextView = familyItemView.findViewById(R.id.relationshipTextView);
            relationshipTextView.setText(childItem.second);

            // set gender icon
            ImageView iconImageView = familyItemView.findViewById(R.id.familyGenderIcon);
            String gender = p.getGender();
            if (gender.equalsIgnoreCase("m")) {
                iconImageView.setImageResource(R.drawable.ic_male);
            }
            else if (gender.equalsIgnoreCase("f")) {
                iconImageView.setImageResource(R.drawable.ic_female);
            }

            familyItemView.setOnClickListener(v -> {
                // start the Person Activity
                Log.println(Log.INFO, LOG_TAG, "Person Activity");
                Intent intent = new Intent(PersonActivity.this, PersonActivity.class);
                intent.putExtra("personID", p.getPersonID());
                startActivity(intent);
            });
        }

        @Override
        public boolean isChildSelectable(int groupPosition, int childPosition) {
            return true;
        }

        @Override
        public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
            if(convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.list_item_group, parent, false);
            }

            TextView titleView = convertView.findViewById(R.id.listTitle);

            switch (groupPosition) {
                case LIFE_EVENTS_GROUP_POSITION:
                    titleView.setText(R.string.lifeEventsTitle);
                    break;
                case FAMILY_GROUP_POSITION:
                    titleView.setText(R.string.familyTitle);
                    break;
                default:
                    throw new IllegalArgumentException("Unrecognized group position: " + groupPosition);
            }

            return convertView;
        }

        @Override
        public int getGroupCount() {
            return 2;
        }

        @Override
        public int getChildrenCount(int groupPosition) {
            switch (groupPosition) {
                case LIFE_EVENTS_GROUP_POSITION:
                    return lifeEvents.size();
                case FAMILY_GROUP_POSITION:
                    return family.size();
                default:
                    throw new IllegalArgumentException("Unrecognized group position: " + groupPosition);
            }
        }

        @Override
        public Object getGroup(int groupPosition) {
            // not used
            return null;
        }

        @Override
        public Object getChild(int groupPosition, int childPosition) {
            // Not used
            return null;
        }

        @Override
        public long getGroupId(int groupPosition) {
            return groupPosition;
        }

        @Override
        public long getChildId(int groupPosition, int childPosition) {
            return childPosition;
        }

        @Override
        public boolean hasStableIds() {
            return false;
        }
    }
}

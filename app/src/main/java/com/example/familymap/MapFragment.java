package com.example.familymap;

import static android.util.Log.INFO;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.preference.PreferenceManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import models.Event;
import models.Person;


public class MapFragment extends SupportMapFragment  implements OnMapReadyCallback, GoogleMap.OnMapLoadedCallback {

    private static final String LOG_TAG = "MapFragment";
    private boolean shouldClearMap;
    private ImageView icon;
    private HashMap<Event, Marker> markers;
    private String eventID; // only used for EventActivity

    private static final Float[] colors = {BitmapDescriptorFactory.HUE_GREEN,
            BitmapDescriptorFactory.HUE_BLUE, BitmapDescriptorFactory.HUE_RED,
            BitmapDescriptorFactory.HUE_YELLOW, BitmapDescriptorFactory.HUE_ORANGE,
            BitmapDescriptorFactory.HUE_VIOLET, BitmapDescriptorFactory.HUE_AZURE,
            BitmapDescriptorFactory.HUE_CYAN, BitmapDescriptorFactory.HUE_ROSE,
            BitmapDescriptorFactory.HUE_MAGENTA};

    private final Map<String, Float> colorMap = new HashMap<>();
    private int colorsIndex = 0;
    private GoogleMap map;
    private ArrayList<Polyline> polylines = new ArrayList<Polyline>();
    private static final int familyTreeLinesColor = Color.BLUE;
    private static final int spouseLinesColor = Color.RED;
    private static final int lifeStoryLinesColor = Color.MAGENTA;
    private boolean isPersonClickable = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.println(INFO, LOG_TAG, "Map Fragment created");
        setHasOptionsMenu(true);
        getMapAsync(this);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater layoutInflater, ViewGroup container, Bundle savedInstanceState) {
        // get eventID if exists
        eventID = null;
        Bundle args = getArguments();
        if (args != null) {
            eventID = args.getString("eventID");
        }

        super.onCreateView(layoutInflater, container, savedInstanceState);
        setHasOptionsMenu(true);
        View view = layoutInflater.inflate(R.layout.fragment_map, container, false);
        icon = view.findViewById(R.id.icon);

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // find the person layout
        LinearLayout personLayout = view.findViewById(R.id.personLayout);

        // set click listener for the person layout
        personLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPersonClickable) {
                    TextView markerTextName = getView().findViewById(R.id.markerTextName);
                    String personID = (String) markerTextName.getTag();
                    Intent intent = new Intent(getActivity(), PersonActivity.class);
                    intent.putExtra("personID", personID);
                    startActivity(intent);
                }
            }
        });

        return view;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        if (eventID == null) {
            inflater.inflate(R.menu.menu_search, menu);
            inflater.inflate(R.menu.menu_settings, menu);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menu) {
        switch(menu.getItemId()) {
            case R.id.settingsMenuItem:
                Log.println(INFO, LOG_TAG, "Settings");

                Intent intent = new Intent(getActivity(), SettingsActivity.class);
                startActivity(intent);
                return true;
            case R.id.searchMenuItem:
                // Handle the search menu item
                Intent searchIntent = new Intent(getActivity(), SearchActivity.class);
                startActivity(searchIntent);
                return true;
            default:
                return super.onOptionsItemSelected(menu);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        map = googleMap;
        map.setOnMapLoadedCallback(this);

        if (shouldClearMap) {
            map.clear();
            shouldClearMap = false;
        }

        drawMap(googleMap);

        // automatically click the marker with the associated eventID, if it exists
        if (eventID != null) {
            for (Map.Entry<Event, Marker> entry : markers.entrySet()) {
                Event event = entry.getKey();
                Marker marker = entry.getValue();
                if (event.getEventID().equals(eventID)) {
                    clickMarker(marker, googleMap);
                    break;
                }
            }
        }
    }

    private boolean clickMarker(Marker marker, GoogleMap googleMap) {
        Event event = (Event) marker.getTag(); // get the event associated with the clicked marker
        if (event != null) {
            // clear lines
            for (Polyline line : polylines) {
                line.remove();
            }
            polylines = new ArrayList<>();

            // make bottom panel clickable
            isPersonClickable = true;

            // change text visibility
            TextView mapTextView = getView().findViewById(R.id.mapTextView);
            TextView markerTextName = getView().findViewById(R.id.markerTextName);
            TextView markerTextEvent = getView().findViewById(R.id.markerTextEvent);
            mapTextView.setVisibility(View.GONE);
            markerTextName.setVisibility(View.VISIBLE);
            markerTextEvent.setVisibility(View.VISIBLE);

            // get person associated with the event
            DataCache data = new DataCache();
            Person person = data.getPersonById(event.getPersonID());

            // set personID and texts
            String fullName = person.getFirstName() + " " + person.getLastName();
            markerTextName.setText(fullName);
            markerTextName.setTag(person.getPersonID());
            String eventDetails = event.getEventType() +
                    ": " +
                    event.getCity() +
                    ", " +
                    event.getCountry() +
                    " (" +
                    event.getYear() +
                    ")";
            markerTextEvent.setText(eventDetails);

            // set the gender icon
            if (person.getGender().equals("m")) {
                icon.setImageResource(R.drawable.ic_male);
            }
            else if (person.getGender().equals("f")){
                icon.setImageResource(R.drawable.ic_female);
            }

            // draw lines
            drawLines(googleMap, marker);

            // move camera
            LatLng location = new LatLng(event.getLatitude(), event.getLongitude());
            map.animateCamera(CameraUpdateFactory.newLatLng(location));
            Log.println(INFO, LOG_TAG, "Camera moved to " + location.latitude + ", " + location.longitude
                    + ". This is " + fullName + "'s event.");

            return true;
        }
        return false;
    }

    private void drawMap(GoogleMap googleMap) {
        // filter persons from settings
        DataCache data = DataCache.getInstance();
        ArrayList<String> personIDs = new ArrayList<>();

        // add user and spouse (if spouse exists)
        String userPersonID = data.getUserPersonID();
        personIDs.add(userPersonID);
        String spouseID = data.getPersonById(userPersonID).getSpouseID();
        if (spouseID != null) {
            personIDs.add(spouseID);
        }

        // add paternal ancestors
        if (data.getSettings().isPaternalAncestors()) {
            personIDs.addAll(data.getPaternalAncestors());
        }
        // add maternal ancestors
        if (data.getSettings().isMaternalAncestors()) {
            personIDs.addAll(data.getMaternalAncestors());
        }

        // exclude males if requested
        if (!data.getSettings().isMaleEvents()) {
            ArrayList<String> males = new ArrayList<>();
            for (String personID : personIDs) {
                if (data.getPersonById(personID).getGender().equals("m")) {
                    males.add(personID);
                }
            }
            personIDs.removeAll(males);
        }

        // exclude female events if requested
        if (!data.getSettings().isFemaleEvents()) {
            ArrayList<String> females = new ArrayList<>();
            for (String personID : personIDs) {
                if (data.getPersonById(personID).getGender().equals("f")) {
                    females.add(personID);
                }
            }
            personIDs.removeAll(females);
        }

        // save persons to display
        data.setPersonsToDisplay(personIDs);

        // collect events
        ArrayList<Event> events = new ArrayList<>();
        for (String personID : personIDs) {
            events.addAll(data.getPersonEvents(personID));
        }

        // save events to display
        data.setEventsToDisplay(events);

        // place markers
        markers = new HashMap<>();
        for (Event event : events) {
            LatLng location = new LatLng(event.getLatitude(), event.getLongitude());
            float color = getEventColor(event.getEventType());
            MarkerOptions markerOptions = new MarkerOptions()
                    .position(location)
                    .icon(BitmapDescriptorFactory.defaultMarker(color));
            Marker marker = googleMap.addMarker(markerOptions);
            marker.setTag(event); // associate the event with the marker
            markers.put(event, marker);
            googleMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
                @Override
                public boolean onMarkerClick(Marker marker) {
                    return clickMarker(marker, googleMap);
                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (getActivity() != null) {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
            boolean isSettingsChanged = prefs.getBoolean("IS_SETTINGS_CHANGED", false);

            if (isSettingsChanged && map != null) {
                Log.println(INFO, LOG_TAG, "Settings were changed");

                // clear map
                map.clear();

                // reset text
                TextView mapTextView = getView().findViewById(R.id.mapTextView);
                TextView markerTextName = getView().findViewById(R.id.markerTextName);
                TextView markerTextEvent = getView().findViewById(R.id.markerTextEvent);
                mapTextView.setVisibility(View.VISIBLE);
                markerTextName.setVisibility(View.GONE);
                markerTextEvent.setVisibility(View.GONE);

                // reset icon
                icon.setImageResource(R.drawable.ic_marker);

                // make bottom panel not clickable
                isPersonClickable = false;

                // redraw map
                drawMap(map);
            }
        }
    }

    private float getEventColor(String eventType) {
        String lowerCaseEventType = eventType.toLowerCase();
        if (!colorMap.containsKey(lowerCaseEventType)) {
            colorMap.put(lowerCaseEventType, colors[colorsIndex]);
            ++colorsIndex;
            if (colorsIndex == 10) colorsIndex = 0;
        }
        return colorMap.get(lowerCaseEventType);
    }

    @Override
    public void onMapLoaded() {
    }

    public void setShouldClearMap(boolean shouldClearMap) {
        this.shouldClearMap = shouldClearMap;
    }

    private void drawLines(GoogleMap googleMap, Marker currentMarker) {

        // get current event and person
        DataCache data = new DataCache();
        Event currentEvent = (Event) currentMarker.getTag();
        Person currentPerson = data.getPersonById(currentEvent.getPersonID());

        // check family tree lines setting
        Settings settings = data.getSettings();
        if (settings.isFamilyTreeLines()) {
            // draw family tree lines
            drawFamilyTreeLines(currentPerson, 25f, currentMarker, googleMap);
        }

        // check spouse lines setting
        if (settings.isSpouseLines()) {
            // draw spouse line
            if (currentPerson.getSpouseID() != null) {
                ArrayList<Event> spouseEvents = data.getPersonEvents(currentPerson.getSpouseID());
                if (!spouseEvents.isEmpty()) {
                    Marker spouseMarker = markers.get(getEarliestEvent(spouseEvents));
                    if (spouseMarker != null) {
                        Polyline polyline = googleMap.addPolyline(new PolylineOptions()
                                .add(currentMarker.getPosition(), spouseMarker.getPosition())
                                .color(spouseLinesColor)
                                .width(5f));
                        polylines.add(polyline);
                    }
                }
            }
        }

        // check life story lines setting
        if (settings.isLifeStoryLines()) {
            // draw life story lines
            drawLifeStoryLines(currentPerson, googleMap);
        }

    }

    private void drawLifeStoryLines(Person currentPerson, GoogleMap googleMap) {
        DataCache data = new DataCache();
        ArrayList<Event> personEvents = data.getPersonEvents(currentPerson.getPersonID());
        Collections.sort(personEvents, new Comparator<Event>() {
            @Override public int compare(Event e1, Event e2) {
                return e1.getYear()- e2.getYear();
            }
        });

        // log events in order
        StringBuilder personEventsBuilder = new StringBuilder();
        for (Event event : personEvents) {
            personEventsBuilder.append(event.getEventType() + " (" + event.getYear() + ") ");
        }
        personEventsBuilder.deleteCharAt(personEventsBuilder.length() - 1);
        Log.println(INFO, LOG_TAG, "Events in " + currentPerson.getFirstName() + "'s life in " +
                "chronological order: " + personEventsBuilder.toString());

        // draw lines
        Iterator<Event> iter = personEvents.iterator();
        Marker currentMarker = null;
        while (iter.hasNext()) {
            if (currentMarker == null) {
                currentMarker = markers.get(iter.next());
            } else {
                Marker nextMarker = markers.get(iter.next());
                if (nextMarker != null) {
                    Polyline polyline = googleMap.addPolyline(new PolylineOptions()
                            .add(currentMarker.getPosition(), nextMarker.getPosition())
                            .color(lifeStoryLinesColor)
                            .width(5f));
                    polylines.add(polyline);
                }
                currentMarker = nextMarker;
            }
        }
    }

    private void drawFamilyTreeLines(Person currentPerson, float width, Marker currentMarker, GoogleMap googleMap) {
        DataCache data = new DataCache();

        // draw mother line
        if (currentPerson.getMotherID() != null) {
            ArrayList<Event> motherEvents = data.getPersonEvents(currentPerson.getMotherID());
            if (!motherEvents.isEmpty()) {
                Marker motherMarker = markers.get(getEarliestEvent(motherEvents));
                if (motherMarker != null) {
                    Polyline polyline = googleMap.addPolyline(new PolylineOptions()
                            .add(currentMarker.getPosition(), motherMarker.getPosition())
                            .color(familyTreeLinesColor)
                            .width(width));
                    polylines.add(polyline);
                    drawFamilyTreeLines(data.getPersonById(currentPerson.getMotherID()), (float) (width * 0.5),
                            motherMarker, googleMap);
                }
            }
        }

        // draw father line
        if (currentPerson.getFatherID() != null) {
            ArrayList<Event> fatherEvents = data.getPersonEvents(currentPerson.getFatherID());
            if (!fatherEvents.isEmpty()) {
                Marker fatherMarker = markers.get(getEarliestEvent(fatherEvents));
                if (fatherMarker != null) {
                    Polyline polyline = googleMap.addPolyline(new PolylineOptions()
                            .add(currentMarker.getPosition(), fatherMarker.getPosition())
                            .color(familyTreeLinesColor)
                            .width(width));
                    polylines.add(polyline);
                    drawFamilyTreeLines(data.getPersonById(currentPerson.getFatherID()), (float) (width * 0.75),
                            fatherMarker, googleMap);
                }
            }
        }
    }

    public Event getEarliestEvent(ArrayList<Event> events) {
        int earliestYear = events.get(0).getYear();
        for (Event event : events) {
            if (event.getYear() < earliestYear) {
                earliestYear = event.getYear();
            }
        }
        for (Event event : events) {
            if (event.getYear() == earliestYear) {
                if (event.getYear() == earliestYear) {
                    return event;
                }
            }
        }
        return null;
    }
}

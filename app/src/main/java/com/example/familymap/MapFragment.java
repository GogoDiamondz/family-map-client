package com.example.familymap;

import static android.util.Log.INFO;

import android.content.Intent;
import android.content.SharedPreferences;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import models.Event;
import models.Person;


public class MapFragment extends SupportMapFragment  implements OnMapReadyCallback, GoogleMap.OnMapLoadedCallback {

    private static final String LOG_TAG = "MapFragment";
    private boolean shouldClearMap;
    private ImageView icon;

    private static final Float[] colors = {BitmapDescriptorFactory.HUE_GREEN,
            BitmapDescriptorFactory.HUE_BLUE, BitmapDescriptorFactory.HUE_RED,
            BitmapDescriptorFactory.HUE_YELLOW, BitmapDescriptorFactory.HUE_ORANGE,
            BitmapDescriptorFactory.HUE_VIOLET, BitmapDescriptorFactory.HUE_AZURE,
            BitmapDescriptorFactory.HUE_CYAN, BitmapDescriptorFactory.HUE_ROSE,
            BitmapDescriptorFactory.HUE_MAGENTA};

    private final Map<String, Float> colorMap = new HashMap<>();
    private int colorsIndex = 0;
    private GoogleMap map;
    private Marker selectedMarker;
    private Polyline polyline;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        getMapAsync(this);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater layoutInflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreateView(layoutInflater, container, savedInstanceState);
        setHasOptionsMenu(true);
        View view = layoutInflater.inflate(R.layout.fragment_map, container, false);
        icon = view.findViewById(R.id.icon);

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        return view;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.menu_search, menu);
        inflater.inflate(R.menu.menu_settings, menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menu) {
        switch(menu.getItemId()) {
            case R.id.settingsMenuItem:
                //todo delete toast
                getActivity().runOnUiThread(() -> Toast.makeText(getActivity(),
                        R.string.settings,
                        Toast.LENGTH_LONG).show());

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
    }

    private void drawMap(GoogleMap googleMap) {
        // filter persons from settings
        DataCache data = DataCache.getInstance();
        ArrayList<String> personIDs = new ArrayList<>();
        if (data.getSettings().isPaternalAncestors()) {
            personIDs.addAll(data.getPaternalAncestors());
        }
        if (data.getSettings().isMaternalAncestors()) {
            personIDs.addAll(data.getMaternalAncestors());
        }

        // include males if requested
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

        // collect events
        ArrayList<Event> events = new ArrayList<>();
        for (String personID : personIDs) {
            events.addAll(data.getPersonEvents(personID));
        }

        // place markers
        for (Event event : events) {
            LatLng location = new LatLng(event.getLatitude(), event.getLongitude());
            float color = getEventColor(event.getEventType());
            MarkerOptions markerOptions = new MarkerOptions()
                    .position(location)
                    .icon(BitmapDescriptorFactory.defaultMarker(color));
            Marker marker = googleMap.addMarker(markerOptions);
            marker.setTag(event); // associate the event with the marker
            googleMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
                @Override
                public boolean onMarkerClick(Marker marker) {
                    Event event = (Event) marker.getTag(); // get the event associated with the clicked marker
                    if (event != null) {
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

                        // set texts
                        String fullName = person.getFirstName() + " " + person.getLastName();
                        markerTextName.setText(fullName);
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

                        // move camera
                        map.animateCamera(CameraUpdateFactory.newLatLng(location));
                        Log.println(INFO, LOG_TAG, "Camera moved");

                        // draw lines
                        LatLng location = marker.getPosition(); // get the location of the clicked marker
                        Log.println(INFO, LOG_TAG, "Location of marker clicked: " + location.latitude + ", " + location.longitude);


                        return true;
                    }
                    return false;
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

                // redraw map
                drawMap(map);
            }
        }
    }

    private float getEventColor(String eventType) {
        if (!colorMap.containsKey(eventType)) {
            colorMap.put(eventType, colors[colorsIndex]);
            ++colorsIndex;
            if (colorsIndex == 10) colorsIndex = 0;
        }
        return colorMap.get(eventType);
    }

    @Override
    public void onMapLoaded() {
    }

    public void setShouldClearMap(boolean shouldClearMap) {
        this.shouldClearMap = shouldClearMap;
    }
}

package com.example.familymap;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Objects;

import models.Event;
import models.Person;

public class SearchActivity extends AppCompatActivity implements SearchView.OnQueryTextListener {

    private static final String LOG_TAG = "SearchActivity";
    private SearchResultsAdapter searchResultsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.search_toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle(null);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Find the SearchView and set the searchable configuration
        SearchView searchView = findViewById(R.id.search_view);
        searchView.setOnQueryTextListener(this);

        // Initialize RecyclerView
        RecyclerView recyclerView = findViewById(R.id.recyclerView);

        // Attach a layout manager to the RecyclerView
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        // Create and set the adapter on the RecyclerView
        searchResultsAdapter = new SearchResultsAdapter();
        recyclerView.setAdapter(searchResultsAdapter);
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        // Handle search query submit
        Log.println(Log.INFO, LOG_TAG, "Query submitted: " + query);
        return true;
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

    @Override
    public boolean onQueryTextChange(String newText) {
        // Handle search query text change
        // You can perform search operation here and update the search results
        // based on the newText input from the user

        // Example:
        ArrayList<SearchResult> newSearchResultsList = search(newText); // Perform search operation
        searchResultsAdapter.setData(newSearchResultsList); // Update the search results in the adapter
        return true;
    }

    private ArrayList<SearchResult> search(String newText) {
        if (newText.isEmpty()) {
            return new ArrayList<>();
        }

        DataCache data = new DataCache();
        ArrayList<String> personsToDisplay = data.getPersonsToDisplay();
        ArrayList<Event> eventsToDisplay = data.getEventsToDisplay();

        ArrayList<SearchResult> searchResults = new ArrayList<>();

        for (String personID : personsToDisplay) {
            Person person = data.getPersonById(personID);
            if (containsIgnoreCase(person.getFirstName(), newText) ||
                    containsIgnoreCase(person.getLastName(), newText)) {
                SearchResult result = new SearchResult();
                result.setType("person");
                result.setPersonID(personID);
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
                SearchResult result = new SearchResult();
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
                Person person = data.getPersonById(event.getPersonID());
                result.setName(person.getFirstName() + " " + person.getLastName());
                searchResults.add(result);
            }
        }

        Log.println(Log.INFO, LOG_TAG, searchResults.size() + " search results");

        return searchResults;
    }

    private boolean containsIgnoreCase(String input, String text) {
        if (input == null || text == null) {
            return false;
        }
        return input.toLowerCase().contains(text.toLowerCase());
    }


    public class SearchResultsAdapter extends RecyclerView.Adapter<SearchResultsAdapter.SearchResultViewHolder> {
        private static final int VIEW_TYPE_PERSON = 1;
        private static final int VIEW_TYPE_EVENT = 2;
        private ArrayList<SearchResult> searchResultsList;

        public SearchResultsAdapter() {
            this.searchResultsList = new ArrayList<>();
        }

        class SearchResultViewHolder extends RecyclerView.ViewHolder {
            private final ImageView imageView;
            private final TextView topText;
            private final TextView bottomText;

            SearchResultViewHolder(View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.resultImage);
                topText = itemView.findViewById(R.id.topText);
                bottomText = itemView.findViewById(R.id.bottomText);
            }
        }


        @NonNull
        @Override
        public SearchResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            // Inflate the item layout file and create a ViewHolder
            LayoutInflater inflater = LayoutInflater.from(parent.getContext());
            View itemView;

            if (viewType == VIEW_TYPE_PERSON || viewType == VIEW_TYPE_EVENT) {
                itemView = inflater.inflate(R.layout.search_item, parent, false);
            }
            else {
                throw new IllegalArgumentException("Invalid view type");
            }

            return new SearchResultViewHolder(itemView);
        }


        @Override
        public void onBindViewHolder(@NonNull SearchResultViewHolder holder, int position) {
            SearchResult result = searchResultsList.get(position);
            if (getItemViewType(position) == VIEW_TYPE_PERSON) {
                // Bind data for 'person' view type
                if (result.getGender().equalsIgnoreCase("m")) {
                    holder.imageView.setImageResource(R.drawable.ic_male);
                } else if (result.getGender().equalsIgnoreCase("f")) {
                    holder.imageView.setImageResource(R.drawable.ic_female);
                }
                holder.topText.setText(result.getName());
                holder.bottomText.setVisibility(View.GONE);

                // Set click listener on the view holder
                holder.itemView.setOnClickListener(v -> {
                    Log.i(LOG_TAG, "Item clicked: " + result.getName());
                    Intent intent = new Intent(SearchActivity.this, PersonActivity.class);
                    intent.putExtra("personID", result.getPersonID());
                    startActivity(intent);
                });
            } else if (getItemViewType(position) == VIEW_TYPE_EVENT) {
                // Bind data for 'event' view type
                holder.imageView.setImageResource(R.drawable.ic_marker);
                holder.topText.setText(result.getEventDetails());
                holder.bottomText.setText(result.getName());

                // Set click listener on the view holder
                holder.itemView.setOnClickListener(v -> {
                    Log.i(LOG_TAG, "Item clicked: " + result.getName());
                    Intent intent = new Intent(SearchActivity.this, EventActivity.class);
                    intent.putExtra("eventID", result.getEventID());
                    startActivity(intent);
                });
            }
        }


        @Override
        public int getItemViewType(int position) {
            SearchResult result = searchResultsList.get(position);
            // Determine the view type based on the result type (person or event)
            if (result.getType().equals("person")) {
                return VIEW_TYPE_PERSON;
            } else if (result.getType().equals("event")) {
                return VIEW_TYPE_EVENT;
            } else {
                throw new IllegalArgumentException("Invalid search result type");
            }
        }

        @Override
        public int getItemCount() {
            return searchResultsList.size();
        }

        @SuppressLint("NotifyDataSetChanged")
        public void setData(ArrayList<SearchResult> searchResultsList) {
            this.searchResultsList = searchResultsList;
            notifyDataSetChanged();
        }
    }

    public static class SearchResult {
        private String type;
        private String name;

        // for persons only
        private String personID;
        private String gender;

        // for events only
        private String eventID;
        private String eventDetails;


        public SearchResult() {
            name = null;
            gender = null;
            eventDetails = null;
        }

        public String getPersonID() {
            return personID;
        }

        public void setPersonID(String personID) {
            this.personID = personID;
        }

        public String getEventID() {
            return eventID;
        }

        public void setEventID(String eventID) {
            this.eventID = eventID;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getType() {
            return type;
        }

        public String getGender() {
            return gender;
        }

        public void setGender(String gender) {
            this.gender = gender;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEventDetails() {
            return eventDetails;
        }

        public void setEventDetails(String eventDetails) {
            this.eventDetails = eventDetails;
        }
    }
}

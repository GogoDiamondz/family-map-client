package com.example.familymap;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.preference.PreferenceManager;

import java.util.Objects;

public class SettingsActivity extends AppCompatActivity {

    private static final String LOG_TAG = "SettingsActivity";
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch switchLifeStoryLines;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch switchFamilyTreeLines;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch switchSpouseLines;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch switchFathersSide;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch switchMothersSide;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch switchMaleEvents;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch switchFemaleEvents;
    private final boolean[] initialSwitchStates = new boolean[7];


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.settings_toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle(null);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        switchLifeStoryLines = findViewById(R.id.switch_life_story_lines);
        switchFamilyTreeLines = findViewById(R.id.switch_family_tree_lines);
        switchSpouseLines = findViewById(R.id.switch_spouse_lines);
        switchFathersSide = findViewById(R.id.switch_fathers_side);
        switchMothersSide = findViewById(R.id.switch_mothers_side);
        switchMaleEvents = findViewById(R.id.switch_male_events);
        switchFemaleEvents = findViewById(R.id.switch_female_events);

        DataCache data = new DataCache();
        Settings settings = data.getSettings();
        switchLifeStoryLines.setChecked(settings.isLifeStoryLines());
        switchFamilyTreeLines.setChecked(settings.isFamilyTreeLines());
        switchSpouseLines.setChecked(settings.isSpouseLines());
        switchFathersSide.setChecked(settings.isPaternalAncestors());
        switchMothersSide.setChecked(settings.isMaternalAncestors());
        switchMaleEvents.setChecked(settings.isMaleEvents());
        switchFemaleEvents.setChecked(settings.isFemaleEvents());

        switchLifeStoryLines.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Log.println(Log.INFO, LOG_TAG, "life story lines switch flipped");
            settings.setLifeStoryLines(isChecked);
        });

        switchFamilyTreeLines.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Log.println(Log.INFO, LOG_TAG, "family tree lines switch flipped");
            settings.setFamilyTreeLines(isChecked);
        });

        switchSpouseLines.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Log.println(Log.INFO, LOG_TAG, "spouse lines switch flipped");
            settings.setSpouseLines(isChecked);
        });

        switchFathersSide.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Log.println(Log.INFO, LOG_TAG, "fathers side switch flipped");
            settings.setPaternalAncestors(isChecked);
        });

        switchMothersSide.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Log.println(Log.INFO, LOG_TAG, "mothers side switch flipped");
            settings.setMaternalAncestors(isChecked);
        });

        switchMaleEvents.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Log.println(Log.INFO, LOG_TAG, "male events switch flipped");
            settings.setMaleEvents(isChecked);
        });

        switchFemaleEvents.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Log.println(Log.INFO, LOG_TAG, "female events switch flipped");
            settings.setFemaleEvents(isChecked);
        });


        TextView logoutText = findViewById(R.id.logout_text);
        logoutText.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
            intent.putExtra("fragmentToLoad", "login");

            // clear data cache
            DataCache data1 = new DataCache();
            data1.clear();

            // clear activity stack cache and return to MainActivity
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        initialSwitchStates[0] = switchLifeStoryLines.isChecked();
        initialSwitchStates[1] = switchFamilyTreeLines.isChecked();
        initialSwitchStates[2] = switchSpouseLines.isChecked();
        initialSwitchStates[3] = switchFathersSide.isChecked();
        initialSwitchStates[4] = switchMothersSide.isChecked();
        initialSwitchStates[5] = switchMaleEvents.isChecked();
        initialSwitchStates[6] = switchFemaleEvents.isChecked();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menu) {
        if (menu.getItemId() == android.R.id.home) {
            boolean anySwitchChanged = switchLifeStoryLines.isChecked() != initialSwitchStates[0];
            if (switchFamilyTreeLines.isChecked() != initialSwitchStates[1]) {
                anySwitchChanged = true;
            }
            if (switchSpouseLines.isChecked() != initialSwitchStates[2]) {
                anySwitchChanged = true;
            }
            if (switchFathersSide.isChecked() != initialSwitchStates[3]) {
                anySwitchChanged = true;
            }
            if (switchMothersSide.isChecked() != initialSwitchStates[4]) {
                anySwitchChanged = true;
            }
            if (switchMaleEvents.isChecked() != initialSwitchStates[5]) {
                anySwitchChanged = true;
            }
            if (switchFemaleEvents.isChecked() != initialSwitchStates[6]) {
                anySwitchChanged = true;
            }

            boolean settingsChanged = anySwitchChanged;

            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("IS_SETTINGS_CHANGED", settingsChanged);
            editor.apply();

            Intent intent = new Intent();
            intent.putExtra("IS_SETTINGS_CHANGED", settingsChanged);
            setResult(RESULT_OK, intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(menu);
    }
}

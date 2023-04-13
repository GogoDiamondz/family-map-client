package com.example.familymap;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.preference.PreferenceManager;

public class SettingsActivity extends AppCompatActivity {

    private static final String LOG_TAG = "SettingsActivity";
    private Switch switchLifeStoryLines;
    private Switch switchFamilyTreeLines;
    private Switch switchSpouseLines;
    private Switch switchFathersSide;
    private Switch switchMothersSide;
    private Switch switchMaleEvents;
    private Switch switchFemaleEvents;
    private boolean settingsChanged = false;
    private boolean[] initialSwitchStates = new boolean[7];


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.settings_toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(null);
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

        switchLifeStoryLines.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.println(Log.INFO, LOG_TAG, "life story lines switch flipped");
                settings.setLifeStoryLines(isChecked);
            }
        });

        switchFamilyTreeLines.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.println(Log.INFO, LOG_TAG, "family tree lines switch flipped");
                settings.setFamilyTreeLines(isChecked);
            }
        });

        switchSpouseLines.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.println(Log.INFO, LOG_TAG, "spouse lines switch flipped");
                settings.setSpouseLines(isChecked);
            }
        });

        switchFathersSide.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.println(Log.INFO, LOG_TAG, "fathers side switch flipped");
                settings.setPaternalAncestors(isChecked);
            }
        });

        switchMothersSide.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.println(Log.INFO, LOG_TAG, "mothers side switch flipped");
                settings.setMaternalAncestors(isChecked);
            }
        });

        switchMaleEvents.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.println(Log.INFO, LOG_TAG, "male events switch flipped");
                settings.setMaleEvents(isChecked);
            }
        });

        switchFemaleEvents.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.println(Log.INFO, LOG_TAG, "female events switch flipped");
                settings.setFemaleEvents(isChecked);
            }
        });


        TextView logoutText = findViewById(R.id.logout_text);
        logoutText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                intent.putExtra("fragmentToLoad", "login");

                // clear data cache
                DataCache data = new DataCache();
                data.clear();

                // clear activity stack cache and return to MainActivity
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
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
        switch (menu.getItemId()) {
            case android.R.id.home:
                boolean anySwitchChanged = false;
                if (switchLifeStoryLines.isChecked() != initialSwitchStates[0]) {
                    anySwitchChanged = true;
                }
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

                settingsChanged = anySwitchChanged;

                SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("IS_SETTINGS_CHANGED", settingsChanged);
                editor.apply();

                Intent intent = new Intent();
                intent.putExtra("IS_SETTINGS_CHANGED", settingsChanged);
                setResult(RESULT_OK, intent);
                finish();
                return true;
            default:
                return super.onOptionsItemSelected(menu);
        }
    }
}

package com.example.familymap;

public class Settings {
    private static boolean lifeStoryLines;
    private static boolean familyTreeLines;
    private static boolean spouseLines;
    private static boolean paternalAncestors; // father's side
    private static boolean maternalAncestors; // mother's side
    private static boolean maleEvents;
    private static boolean femaleEvents;

    public Settings() {
        lifeStoryLines = true;
        familyTreeLines = true;
        spouseLines = true;
        paternalAncestors = true;
        maternalAncestors = true;
        maleEvents = true;
        femaleEvents = true;
    }

    public boolean isLifeStoryLines() {
        return lifeStoryLines;
    }

    public void setLifeStoryLines(boolean lifeStoryLines) {
        Settings.lifeStoryLines = lifeStoryLines;
    }

    public boolean isFamilyTreeLines() {
        return familyTreeLines;
    }

    public void setFamilyTreeLines(boolean familyTreeLines) {
        Settings.familyTreeLines = familyTreeLines;
    }

    public boolean isSpouseLines() {
        return spouseLines;
    }

    public void setSpouseLines(boolean spouseLines) {
        Settings.spouseLines = spouseLines;
    }

    public boolean isPaternalAncestors() {
        return paternalAncestors;
    }

    public void setPaternalAncestors(boolean paternalAncestors) {
        Settings.paternalAncestors = paternalAncestors;
    }

    public boolean isMaternalAncestors() {
        return maternalAncestors;
    }

    public void setMaternalAncestors(boolean maternalAncestors) {
        Settings.maternalAncestors = maternalAncestors;
    }

    public boolean isMaleEvents() {
        return maleEvents;
    }

    public void setMaleEvents(boolean maleEvents) {
        Settings.maleEvents = maleEvents;
    }

    public boolean isFemaleEvents() {
        return femaleEvents;
    }

    public void setFemaleEvents(boolean femaleEvents) {
        Settings.femaleEvents = femaleEvents;
    }
}

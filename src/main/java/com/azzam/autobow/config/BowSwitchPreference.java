package com.azzam.autobow.config;

public enum BowSwitchPreference {
    ANY("Any Bow"),
    PREFER_MENDING("Prefer Mending"),
    PREFER_INFINITY("Prefer Infinity"),
    ONLY_MENDING("Only Mending"),
    ONLY_INFINITY("Only Infinity");

    private final String displayName;

    BowSwitchPreference(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

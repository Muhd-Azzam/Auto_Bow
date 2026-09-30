package com.azzam.autobow.config;

public enum BowSwitchPreference {
    ANY("Any Bow") {
        @Override
        public int getScore(boolean mending, boolean infinity) {
            return 1;
        }
    },
    PREFER_MENDING("Prefer Mending") {
        @Override
        public int getScore(boolean mending, boolean infinity) {
            return mending ? 10 : (infinity ? 3 : 2);
        }
    },
    PREFER_INFINITY("Prefer Infinity") {
        @Override
        public int getScore(boolean mending, boolean infinity) {
            return infinity ? 10 : (mending ? 3 : 2);
        }
    },
    ONLY_MENDING("Only Mending") {
        @Override
        public int getScore(boolean mending, boolean infinity) {
            return mending ? 10 : -1;
        }
    },
    ONLY_INFINITY("Only Infinity") {
        @Override
        public int getScore(boolean mending, boolean infinity) {
            return infinity ? 10 : -1;
        }
    };

    private final String displayName;

    BowSwitchPreference(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public abstract int getScore(boolean mending, boolean infinity);
}

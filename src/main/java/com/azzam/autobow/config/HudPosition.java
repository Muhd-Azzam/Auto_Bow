package com.azzam.autobow.config;

public enum HudPosition {
    TOP_LEFT("Top-Left"),
    TOP_RIGHT("Top-Right"),
    BOTTOM_LEFT("Bottom-Left"),
    BOTTOM_RIGHT("Bottom-Right"),
    CUSTOM("Custom / Drag");

    private final String displayName;

    HudPosition(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int[] getCoordinates(int screenWidth, int screenHeight, int hudWidth, int hudHeight, int customX, int customY) {
        if (this == TOP_RIGHT) {
            return new int[]{screenWidth - hudWidth - 12, 10};
        } else if (this == BOTTOM_LEFT) {
            return new int[]{10, screenHeight - hudHeight - 12};
        } else if (this == BOTTOM_RIGHT) {
            return new int[]{screenWidth - hudWidth - 12, screenHeight - hudHeight - 12};
        } else if (this == CUSTOM) {
            int x = Math.max(0, Math.min(screenWidth - hudWidth - 6, customX));
            int y = Math.max(0, Math.min(screenHeight - hudHeight - 6, customY));
            return new int[]{x, y};
        } else {
            return new int[]{10, 10};
        }
    }
}

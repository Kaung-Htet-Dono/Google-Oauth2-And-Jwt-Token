package test.oauth2.google.GoogleOauthe2.util;

public enum AppType {

    PASSENGER(1),
    DRIVER(2);

    private final int value;

    AppType(int value) {
        this.value = value;
    }
    public int getValue() {
        return value;
    }

    public static AppType fromValue(int value) {
        for (AppType appType : AppType.values()) {
            if (appType.getValue() == value) {
                return appType;
            }
        }
        throw new IllegalArgumentException("Invalid AppType: " + value);
    }
}

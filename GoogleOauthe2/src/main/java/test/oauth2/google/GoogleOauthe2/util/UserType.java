package test.oauth2.google.GoogleOauthe2.util;

public enum UserType {

    PASSENGER(1),
    DRIVER(2);

    private final int value;

    UserType(int value) {
        this.value = value;
    }
    public int getValue() {
        return value;
    }

    public static UserType fromValue(int value) {
        for (UserType userType : UserType.values()) {
            if (userType.getValue() == value) {
                return userType;
            }
        }
        throw new IllegalArgumentException("Invalid UserType: " + value);
    }
}

package ras.domain;

public class Passenger {

    private final String passengerId;
    private final String fullName;
    private final String phone;
    private final String preferredLanguage;
    private final String accessibilityNeeds;

    public Passenger(String passengerId, String fullName, String phone, String preferredLanguage, String accessibilityNeeds) {
        this.passengerId = passengerId;
        this.fullName = fullName;
        this.phone = phone;
        this.preferredLanguage = preferredLanguage == null ? "Arabic" : preferredLanguage;
        this.accessibilityNeeds = accessibilityNeeds;
    }

    public String getPreferredLanguage() { return preferredLanguage; }

    public String getAccessibilityNeeds() { return accessibilityNeeds; }

    public Boolean hasAccessibilityNeed() {
        return accessibilityNeeds != null && !accessibilityNeeds.isBlank();
    }

    public String getPassengerId() { return passengerId; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
}

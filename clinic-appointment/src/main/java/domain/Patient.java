package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Patient {

    private final String id;
    private final String firstName;
    private final String lastName;
    private final String phoneNumber;
    private final String ramqNumber;
    private final List<Referral> referrals = new ArrayList<>();

    public Patient(String firstName, String lastName, String phoneNumber, String ramqNumber) {
        this.id = UUID.randomUUID().toString();
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.ramqNumber = ramqNumber;
    }

    public Patient(String id, String firstName, String lastName, String phoneNumber, String ramqNumber) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.ramqNumber = ramqNumber;
    }

    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getRamqNumber() {
        return ramqNumber;
    }

    public void addReferral(Referral referral) {
        referrals.add(referral);
    }

    public Referral getReferral(String referralId) {
        return referrals.stream()
                .filter(r -> r.getId().equals(referralId))
                .findFirst()
                .orElse(null);
    }
}
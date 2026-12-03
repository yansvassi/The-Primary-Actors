package service;

public class SpecialtyNotOfferedException extends RuntimeException {

    public SpecialtyNotOfferedException(String specialtyName) {
        super("Specialty not offered at the clinic: " + specialtyName);
    }
}

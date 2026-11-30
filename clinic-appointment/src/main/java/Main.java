import db.Database;
import mapper.*;
import service.*;

/**
 * Entry point of the clinic app. Run from clinic-appointment/:  mvn clean compile exec:java
 * Only setup and wiring lives here; the console UI does the rest.
 * (The automated checks live in SmokeTest.)
 */
public class Main {

    public static void main(String[] args) throws Exception {
        Database.useFile("clinic.db");   // the real data, never deleted
        Database.initSchema();           // creates the tables on first run, does nothing after

        // One mapper object per entity, shared everywhere (Identity Map rule)
        MedicalSpecialtyMapper specialties = new MedicalSpecialtyMapper();
        HealthcareProfessionalMapper professionals = new HealthcareProfessionalMapper(specialties);
        PatientMapper patients = new PatientMapper();
        AvailabilityMapper availabilities = new AvailabilityMapper(professionals);
        ReferralMapper referrals = new ReferralMapper(patients, professionals, specialties);
        AppointmentMapper appointments = new AppointmentMapper(professionals, patients, referrals);

        AvailabilityService availabilityService = new AvailabilityService(availabilities);
        BookingService bookingService = new BookingService(availabilities, appointments, patients, referrals);

        // First run only: fill the empty database from the CSV
        if (availabilities.findAll().isEmpty()) {
            AvailabilitiesCSV.importCSV("availabilities.csv", professionals).forEach(availabilities::save);
            System.out.println("First run: loaded availabilities from availabilities.csv");
        }
        System.out.println("Clinic app ready: " + availabilities.findAll().size() + " availabilities in clinic.db");

        // TODO (console UI): start it here, e.g.
        // new ConsoleUI(bookingService, availabilityService, ...).start();
    }
}

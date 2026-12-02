import db.Database;
import domain.Appointment;
import domain.Availability;
import domain.HealthcareProfessional;
import domain.MedicalSpecialty;
import domain.Patient;
import domain.RecurrenceFrequency;
import domain.ReferralType;
import gateway.iCal4JGateway;
import mapper.*;
import service.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Entry point of the clinic app. Run from clinic-appointment/:  mvn clean compile exec:java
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
        ExportService exportService = new ExportService(appointments, new iCal4JGateway());

        // First run only: fill the empty database from the CSV
        if (availabilities.findAll().isEmpty()) {
            AvailabilitiesCSV.importCSV("availabilities.csv", professionals).forEach(availabilities::save);
            System.out.println("First run: loaded availabilities from availabilities.csv");
        }
        System.out.println("Clinic app ready: " + availabilities.findAll().size() + " availabilities in clinic.db");

        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Search availability");
            System.out.println("2. Make availability");
            System.out.println("3. Book an appointment");
            System.out.println("4. Export availabilities to CSV");
            System.out.println("5. Export appointments to CSV");
            System.out.println("6. Show all availabilities");
            System.out.println("7. Show all appointments");
            System.out.println("8. Export appointments to iCal (.ics)");
            System.out.println("9. Close an appointment");
            System.out.println("10. Cancel an appointment");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> searchAvailability(scanner, availabilityService, specialties);
                case "2" -> makeAvailability(scanner, availabilityService, professionals);
                case "3" -> bookAppointment(scanner, availabilityService, bookingService, patients, specialties);
                case "4" -> exportAvailabilities(scanner, availabilities);
                case "5" -> exportAppointments(scanner, appointments);
                case "6" -> printAvailabilities(availabilities.findAll());
                case "7" -> printAppointments(appointments.findAll());
                case "8" -> exportToICal(scanner, exportService, professionals, patients);
                case "9" -> closeAppointment(scanner, appointments);
                case "10" -> cancelAppointment(scanner, appointments);
                case "0" -> running = false;
                default -> System.out.println("Not a valid option.");
            }
        }
        scanner.close();
    }

    private static void searchAvailability(Scanner scanner, AvailabilityService availabilityService,
            MedicalSpecialtyMapper specialties) {
        printSpecialties(specialties);
        System.out.print("Specialty (blank for any): ");
        String specialty = scanner.nextLine().trim();
        System.out.print("From date, YYYY-MM-DD (blank for none): ");
        String fromInput = scanner.nextLine().trim();
        System.out.print("To date, YYYY-MM-DD (blank for none): ");
        String toInput = scanner.nextLine().trim();

        LocalDate fromDate = fromInput.isEmpty() ? null : LocalDate.parse(fromInput);
        LocalDate toDate = toInput.isEmpty() ? null : LocalDate.parse(toInput);

        List<Availability> results = availabilityService.searchAvailability(
                null, specialty.isEmpty() ? null : specialty, fromDate, toDate);

        printAvailabilities(results);
    }

    private static void printAvailabilities(List<Availability> results) {
        if (results.isEmpty()) {
            System.out.println("No matching availability found.");
            return;
        }
        System.out.println("Found " + results.size() + " matching " + (results.size() == 1 ? "availability" : "availabilities") + ":");
        for (int i = 0; i < results.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + formatAvailability(results.get(i)));
        }
    }

    private static String formatAvailability(Availability a) {
        return a.getProfessional().getTitle() + " " + a.getProfessional().getName()
                + " — " + a.getProfessional().getSpecialty().getName()
                + " — " + a.getDate() + ", " + a.getStartTime() + "-" + a.getEndTime();
    }

    private static void makeAvailability(Scanner scanner, AvailabilityService availabilityService,
            HealthcareProfessionalMapper professionals) {
        System.out.print("Professional's full name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Specialty: ");
        String specialtyName = scanner.nextLine().trim();

        HealthcareProfessional professional = professionals.findByNameAndSpecialty(name, specialtyName).orElse(null);
        if (professional == null) {
            System.out.print("No such professional on file. Title (e.g. Dr): ");
            String title = scanner.nextLine().trim();
            professional = professionals.save(new HealthcareProfessional(name, title, new MedicalSpecialty(specialtyName)));
        }

        System.out.print("Start date, YYYY-MM-DD: ");
        LocalDate startDate = LocalDate.parse(scanner.nextLine().trim());
        System.out.print("End date, YYYY-MM-DD: ");
        LocalDate endDate = LocalDate.parse(scanner.nextLine().trim());

        System.out.print("Recurrence, WEEKLY or MONTHLY: ");
        RecurrenceFrequency frequency = RecurrenceFrequency.valueOf(scanner.nextLine().trim().toUpperCase());

        Set<DayOfWeek> daysOfWeek = null;
        Integer dayOfMonth = null;
        if (frequency == RecurrenceFrequency.WEEKLY) {
            System.out.print("Days of week, comma-separated (e.g. MONDAY,WEDNESDAY): ");
            daysOfWeek = Arrays.stream(scanner.nextLine().trim().toUpperCase().split(","))
                    .map(DayOfWeek::valueOf)
                    .collect(Collectors.toSet());
        } else {
            System.out.print("Day of month, 1-31: ");
            dayOfMonth = Integer.parseInt(scanner.nextLine().trim());
        }

        System.out.print("Start time, HH:MM: ");
        LocalTime startTime = LocalTime.parse(scanner.nextLine().trim());
        System.out.print("End time, HH:MM: ");
        LocalTime endTime = LocalTime.parse(scanner.nextLine().trim());

        List<Availability> created = availabilityService.makeAvailability(
                professional, startDate, endDate, frequency, daysOfWeek, dayOfMonth, startTime, endTime);
        System.out.println("Created " + created.size() + " availability slot(s).");
    }

    private static void bookAppointment(Scanner scanner, AvailabilityService availabilityService,
            BookingService bookingService, PatientMapper patients, MedicalSpecialtyMapper specialties) {
        printSpecialties(specialties);
        System.out.print("Specialty (blank for any): ");
        String specialty = scanner.nextLine().trim();

        List<Availability> results = availabilityService.searchAvailability(
                null, specialty.isEmpty() ? null : specialty, null, null);
        if (results.isEmpty()) {
            System.out.println("No matching availability found.");
            return;
        }
        printAvailabilities(results);
        Availability selected = null;
        for (int attempt = 1; attempt <= 3 && selected == null; attempt++) {
            System.out.print("Pick a slot number (0 to cancel): ");
            try {
                int slotChoice = Integer.parseInt(scanner.nextLine().trim());
                if (slotChoice == 0) {
                    return;
                }
                if (slotChoice >= 1 && slotChoice <= results.size()) {
                    selected = results.get(slotChoice - 1);
                } else {
                    System.out.println("That's not one of the listed slots.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
        if (selected == null) {
            System.out.println("Too many invalid attempts, cancelling.");
            return;
        }

        System.out.print("Patient RAMQ number, e.g. ABCD000000000 (blank if none): ");
        String ramq = scanner.nextLine().trim();
        Patient patient = ramq.isEmpty() ? null : patients.findByRamq(ramq).orElse(null);

        if (patient != null) {
            System.out.println("Found existing patient: " + patient.getFirstName() + " " + patient.getLastName());
        } else {
            System.out.print("First name: ");
            String firstName = scanner.nextLine().trim();
            System.out.print("Last name: ");
            String lastName = scanner.nextLine().trim();
            System.out.print("Phone number: ");
            String phone = scanner.nextLine().trim();
            patient = new Patient(firstName, lastName, phone, ramq.isEmpty() ? null : ramq);
        }

        try {
            Appointment appointment = bookingService.bookAppointment(patient, selected.getId());
            System.out.println("Booked: " + appointment);
        } catch (SlotUnavailableException | DuplicateAppointmentException e) {
            System.out.println("Could not book: " + e.getMessage());
        }
    }

    private static void printAppointments(List<Appointment> appointmentsList) {
        if (appointmentsList.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        System.out.println("Found " + appointmentsList.size() + " " + (appointmentsList.size() == 1 ? "appointment" : "appointments") + ":");
        for (int i = 0; i < appointmentsList.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + formatAppointment(appointmentsList.get(i)));
        }
    }

    private static String formatAppointment(Appointment a) {
        String notes = a.getAdditionalNotes() == null || a.getAdditionalNotes().isEmpty()
                ? "" : " — notes: " + a.getAdditionalNotes();
        return a.getProfessional().getTitle() + " " + a.getProfessional().getName()
                + " — " + a.getProfessional().getSpecialty().getName()
                + " — " + a.getDate() + ", " + a.getStartTime() + "-" + a.getEndTime()
                + " — patient: " + a.getPatient().getFirstName() + " " + a.getPatient().getLastName()
                + " — status: " + a.getStatus()
                + notes
                + " — id: " + a.getId();
    }

    private static void printSpecialties(MedicalSpecialtyMapper specialties) {
        System.out.println("Available specialties: "
                + specialties.findAll().stream().map(MedicalSpecialty::getName).collect(Collectors.joining(", ")));
    }

    private static void exportAvailabilities(Scanner scanner, AvailabilityMapper availabilities) throws Exception {
        System.out.print("Export to file (e.g. availabilities-export.csv): ");
        String filePath = scanner.nextLine().trim();
        AvailabilitiesCSV.exportCSV(filePath, availabilities.findAll());
        System.out.println("Exported to " + filePath);
    }

    private static void exportAppointments(Scanner scanner, AppointmentMapper appointments) throws Exception {
        System.out.print("Export to file (e.g. appointments-export.csv): ");
        String filePath = scanner.nextLine().trim();
        AppointmentsCSV.exportCSV(filePath, appointments.findAll());
        System.out.println("Exported to " + filePath);
    }

    private static void exportToICal(Scanner scanner, ExportService exportService,
            HealthcareProfessionalMapper professionals, PatientMapper patients) {
        System.out.println("Export by: 1. Professional  2. Patient  3. Referral type");
        System.out.print("Choose an option: ");
        String choice = scanner.nextLine().trim();

        System.out.print("Start date, YYYY-MM-DD (blank for today): ");
        String startInput = scanner.nextLine().trim();
        LocalDate startDate = startInput.isEmpty() ? null : LocalDate.parse(startInput);

        System.out.print("Export to file, no extension (e.g. export): ");
        String filePath = scanner.nextLine().trim();

        String result;
        switch (choice) {
            case "1" -> {
                System.out.print("Professional's full name: ");
                String name = scanner.nextLine().trim();
                System.out.print("Specialty: ");
                String specialtyName = scanner.nextLine().trim();
                HealthcareProfessional professional = professionals.findByNameAndSpecialty(name, specialtyName).orElse(null);
                if (professional == null) {
                    System.out.println("No such professional on file.");
                    return;
                }
                result = exportService.exportProfessionalCalendar(professional.getId(), startDate, filePath);
            }
            case "2" -> {
                System.out.print("Patient RAMQ number, e.g. ABCD000000000: ");
                String ramq = scanner.nextLine().trim();
                Patient patient = patients.findByRamq(ramq).orElse(null);
                if (patient == null) {
                    System.out.println("No such patient on file.");
                    return;
                }
                result = exportService.exportPatientCalendar(patient.getId(), startDate, filePath);
            }
            case "3" -> {
                System.out.print("Referral type, NONE or SPECIALIST: ");
                ReferralType referralType = ReferralType.valueOf(scanner.nextLine().trim().toUpperCase());
                result = exportService.exportReferralTypeCalendar(referralType, startDate, filePath);
            }
            default -> {
                System.out.println("Not a valid option.");
                return;
            }
        }
        System.out.println(result);
    }

    private static void closeAppointment(Scanner scanner, AppointmentMapper appointments) {
        System.out.print("Appointment id: ");
        String appointmentId = scanner.nextLine().trim();
        System.out.print("Additional notes: ");
        String notes = scanner.nextLine().trim();

        Appointment appointment = appointments.findById(appointmentId).orElse(null);
        if (appointment == null) {
            System.out.println("Could not close: no appointment with id " + appointmentId);
            return;
        }
        try {
            appointment.complete(notes);
            appointments.save(appointment);
            System.out.println("Closed: " + appointment);
        } catch (IllegalStateException e) {
            System.out.println("Could not close: " + e.getMessage());
        }
    }

    private static void cancelAppointment(Scanner scanner, AppointmentMapper appointments) {
        System.out.print("Appointment id: ");
        String appointmentId = scanner.nextLine().trim();

        Appointment appointment = appointments.findById(appointmentId).orElse(null);
        if (appointment == null) {
            System.out.println("Could not cancel: no appointment with id " + appointmentId);
            return;
        }
        try {
            appointment.cancel();
            appointments.save(appointment);
            System.out.println("Cancelled: " + appointment);
        } catch (IllegalStateException e) {
            System.out.println("Could not cancel: " + e.getMessage());
        }
    }
}

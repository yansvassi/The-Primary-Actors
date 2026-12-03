import db.Database;
import domain.Appointment;
import domain.AppointmentStatus;
import domain.Availability;
import domain.HealthcareProfessional;
import domain.MedicalSpecialty;
import domain.Patient;
import domain.RecurrenceFrequency;
import domain.Referral;
import domain.ReferralType;
import gateway.iCal4JGateway;
import mapper.*;
import service.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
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
        ReferralService referralService = new ReferralService(referrals, patients, specialties);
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
            System.out.println("11. Issue a referral");
            System.out.println("12. Register patient arrival");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> searchAvailability(scanner, availabilityService, specialties);
                    case "2" -> makeAvailability(scanner, availabilityService, professionals);
                    case "3" -> bookAppointment(scanner, availabilityService, bookingService, patients, specialties, referrals);
                    case "4" -> exportAvailabilities(scanner, availabilities);
                    case "5" -> exportAppointments(scanner, appointments);
                    case "6" -> printAvailabilities(availabilities.findAll());
                    case "7" -> printAppointments(appointments.findAll());
                    case "8" -> exportToICal(scanner, exportService, professionals, patients);
                    case "9" -> closeAppointment(scanner, appointments);
                    case "10" -> cancelAppointment(scanner, appointments, bookingService);
                    case "11" -> issueReferral(scanner, referralService, patients, professionals, specialties);
                    case "12" -> registerArrival(scanner, bookingService, patients);
                    case "0" -> running = false;
                    default -> System.out.println("Not a valid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void searchAvailability(Scanner scanner, AvailabilityService availabilityService,
            MedicalSpecialtyMapper specialties) {
        printSpecialties(specialties);
        System.out.print("Specialty (blank for any): ");
        String specialty = scanner.nextLine().trim();
        LocalDate fromDate = readDate(scanner, "From date, YYYY-MM-DD (blank for none): ", true);
        LocalDate toDate = readDate(scanner, "To date, YYYY-MM-DD (blank for none): ", true);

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

        LocalDate startDate = readDate(scanner, "Start date, YYYY-MM-DD: ", false);
        LocalDate endDate = readDate(scanner, "End date, YYYY-MM-DD: ", false);

        RecurrenceFrequency frequency = readEnum(scanner, "Recurrence, WEEKLY or MONTHLY: ", RecurrenceFrequency.class);

        Set<DayOfWeek> daysOfWeek = null;
        Integer dayOfMonth = null;
        if (frequency == RecurrenceFrequency.WEEKLY) {
            daysOfWeek = readDaysOfWeek(scanner, "Days of week, comma-separated (e.g. MONDAY,WEDNESDAY): ");
        } else {
            dayOfMonth = readInt(scanner, "Day of month, 1-31: ", 1, 31);
        }

        LocalTime startTime = readTime(scanner, "Start time, HH:MM: ");
        LocalTime endTime = readTime(scanner, "End time, HH:MM: ");
        if (!endTime.isAfter(startTime)) {
            System.out.println("End time must be after start time.");
            return;
        }

        List<Availability> created = availabilityService.makeAvailability(
                professional, startDate, endDate, frequency, daysOfWeek, dayOfMonth, startTime, endTime);
        System.out.println("Created " + created.size() + " availability slot(s).");
    }

    private static void bookAppointment(Scanner scanner, AvailabilityService availabilityService,
            BookingService bookingService, PatientMapper patients, MedicalSpecialtyMapper specialties,
            ReferralMapper referrals) {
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

        System.out.print("Referral id (blank if none): ");
        String referralId = scanner.nextLine().trim();
        Referral referral = null;
        if (!referralId.isEmpty()) {
            referral = referrals.findById(referralId).orElse(null);
            if (referral == null) {
                System.out.println("No such referral on file.");
                return;
            }
            if (!referral.getPatient().getId().equals(patient.getId())) {
                System.out.println("That referral belongs to another patient.");
                return;
            }
        }

        try {
            Appointment appointment = bookingService.bookAppointment(patient, selected.getId(), referral);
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

        LocalDate startDate = readDate(scanner, "Start date, YYYY-MM-DD (blank for today): ", true);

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
                ReferralType referralType = readEnum(scanner, "Referral type, NONE or SPECIALIST: ", ReferralType.class);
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

    private static void cancelAppointment(Scanner scanner, AppointmentMapper appointments, BookingService bookingService) {
        System.out.print("Appointment id: ");
        String appointmentId = scanner.nextLine().trim();

        Appointment appointment = appointments.findById(appointmentId).orElse(null);
        if (appointment == null) {
            System.out.println("Could not cancel: no appointment with id " + appointmentId);
            return;
        }
        try {
            bookingService.cancelAppointment(appointment);
            System.out.println("Cancelled: " + appointment);
        } catch (IllegalStateException e) {
            System.out.println("Could not cancel: " + e.getMessage());
        }
    }

    private static void issueReferral(Scanner scanner, ReferralService referralService, PatientMapper patients,
            HealthcareProfessionalMapper professionals, MedicalSpecialtyMapper specialties) {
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

        System.out.print("Referring professional's full name: ");
        String referringName = scanner.nextLine().trim();
        System.out.print("Referring professional's specialty: ");
        String referringSpecialty = scanner.nextLine().trim();
        HealthcareProfessional referringProfessional = professionals.findByNameAndSpecialty(referringName, referringSpecialty).orElse(null);
        if (referringProfessional == null) {
            System.out.println("No such professional on file.");
            return;
        }

        printSpecialties(specialties);
        System.out.print("Requested specialty: ");
        String requestedSpecialty = scanner.nextLine().trim();
        System.out.print("Priority (blank for none): ");
        String priority = scanner.nextLine().trim();

        try {
            Referral referral = referralService.issueReferral(patient, referringProfessional,
                    requestedSpecialty, priority.isEmpty() ? null : priority);
            System.out.println("Issued referral " + referral.getId() + " for "
                    + patient.getFirstName() + " " + patient.getLastName());
        } catch (SpecialtyNotOfferedException e) {
            System.out.println("Could not issue referral: " + e.getMessage());
        }
    }

    private static void registerArrival(Scanner scanner, BookingService bookingService, PatientMapper patients) {
        System.out.print("Patient RAMQ number, e.g. ABCD000000000: ");
        String ramq = scanner.nextLine().trim();
        Patient patient = patients.findByRamq(ramq).orElse(null);
        if (patient == null) {
            System.out.println("No such patient on file.");
            return;
        }

        List<Appointment> todays = bookingService.getTodaysAppointments(patient.getId()).stream()
                .filter(a -> a.getStatus() == AppointmentStatus.BOOKED)
                .collect(Collectors.toList());
        if (todays.isEmpty()) {
            System.out.println("No booked appointments today for " + patient.getFirstName() + " " + patient.getLastName() + ".");
            return;
        }
        printAppointments(todays);

        Appointment selected = null;
        for (int attempt = 1; attempt <= 3 && selected == null; attempt++) {
            System.out.print("Pick an appointment number (0 to cancel): ");
            try {
                int choice = Integer.parseInt(scanner.nextLine().trim());
                if (choice == 0) {
                    return;
                }
                if (choice >= 1 && choice <= todays.size()) {
                    selected = todays.get(choice - 1);
                } else {
                    System.out.println("That's not one of the listed appointments.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
        if (selected == null) {
            System.out.println("Too many invalid attempts, cancelling.");
            return;
        }

        try {
            Appointment appointment = bookingService.registerArrival(selected.getId());
            System.out.println("Marked arrived: " + appointment);
        } catch (IllegalStateException e) {
            System.out.println("Could not register arrival: " + e.getMessage());
        }
    }

    private static LocalDate readDate(Scanner scanner, String prompt, boolean allowBlank) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                if (allowBlank) {
                    return null;
                }
                System.out.println("A date is required.");
                continue;
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Not a valid date, use YYYY-MM-DD.");
            }
        }
    }

    private static LocalTime readTime(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return LocalTime.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Not a valid time, use HH:MM.");
            }
        }
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.println("Enter a number between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private static <E extends Enum<E>> E readEnum(Scanner scanner, String prompt, Class<E> enumClass) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return Enum.valueOf(enumClass, input);
            } catch (IllegalArgumentException e) {
                System.out.println("Not a valid option, choices are: " + Arrays.toString(enumClass.getEnumConstants()));
            }
        }
    }

    private static Set<DayOfWeek> readDaysOfWeek(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            try {
                return Arrays.stream(input.split(","))
                        .map(String::trim)
                        .map(DayOfWeek::valueOf)
                        .collect(Collectors.toSet());
            } catch (IllegalArgumentException e) {
                System.out.println("Not a valid day of week, use names like MONDAY,WEDNESDAY.");
            }
        }
    }
}

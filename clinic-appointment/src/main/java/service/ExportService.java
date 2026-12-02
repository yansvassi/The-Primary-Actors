package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import domain.Appointment;
import domain.ReferralType;
import gateway.CalendarEvent;
import gateway.CalendarGateway;
import mapper.AppointmentMapper;

/**
 * Service that handles exporting appointments to a calendar.
 * Uses the AppointmentMapper to retrieve appointments and the
 * calls the CalendarGateway to export the appointments to a .ics file.
 */
public class ExportService {
    private final AppointmentMapper appointmentMapper;      /* Mapper to retrieve appointments */
    private final CalendarGateway calendarGateway;          /* Gateway to export calendar files */

    /**
     * Constructor for the ExportService.
     * 
     * @param appointmentMapper Retrives appointments from the database.
     * @param calendarGateway   Exports appointments to an .ics file
     */
    public ExportService(AppointmentMapper appointmentMapper, CalendarGateway calendarGateway) {
        this.appointmentMapper = appointmentMapper;
        this.calendarGateway = calendarGateway;
    }

    /**
     * Export the appointments of a healthcare professional to a calendar file.
     * 
     * @param professionalId Id of the healthcare professional
     * @param startDate      start date of when the appointments to export
     * @param filePath       file to export to
     */
    public String exportProfessionalCalendar(String professionalId, LocalDate startDate, String filepath) {
        // If no start date is given then use the current date
        LocalDate fromDate = startDate != null ? startDate : LocalDate.now();

        List<CalendarEvent> events = new ArrayList<>();

        for (Appointment apt : appointmentMapper.findByProfessional(professionalId, fromDate)) {
            // Skip cancelled appointments
            if(apt.isCancelled()) {
                continue;
            }
            events.add(new CalendarEvent("Appointment", apt.getDate(), apt.getStartTime(), apt.getEndTime()));

        }

        return calendarGateway.export(events, filepath);
    }

    /**
     * Export the appointments of a patient to a calendar file.
     * 
     * @param patiendId Id of the patient
     * @param startDate start date of when the appointments to export
     * @param filePath  file to export to
     */
    public String exportPatientCalendar(String patientId, LocalDate startDate, String filepath) {
        // If no start date is given then use the current date
        LocalDate fromDate = startDate != null ? startDate : LocalDate.now();

        List<CalendarEvent> events = new ArrayList<>();

        for (Appointment apt : appointmentMapper.findByPatient(patientId, fromDate)) {
            // Skip cancelled appointments
            if(apt.isCancelled()) {
                continue;
            }

            events.add(new CalendarEvent("Appointment with " + apt.getProfessional().getName(),
                    apt.getDate(), apt.getStartTime(), apt.getEndTime()));
        }
        return calendarGateway.export(events, filepath);
    }

    /**
     * Export the appointments of a referral type to a calendar file.
     * 
     * @param referralType Type of the referral
     * @param startDate    start date of when the appointments to export
     * @param filePath     file to export to
    */
    public String exportReferralTypeCalendar(ReferralType referralType, LocalDate startDate, String filepath) {
        // If no start date is given, then use the current date
        LocalDate fromDate = startDate != null ? startDate : LocalDate.now();

        List<CalendarEvent> events = new ArrayList<>();

        for (Appointment apt : appointmentMapper.findByReferralType(referralType, fromDate)) {
            // Skip cancelled appointments
            if(apt.isCancelled()) {
                continue;
            }

            events.add(new CalendarEvent("Appointment with " +
                    apt.getProfessional().getName(),
                    apt.getDate(), apt.getStartTime(), apt.getEndTime()));
        }
        return calendarGateway.export(events, filepath);
    }
}

package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import domain.Appointment;
import gateway.CalendarEvent;
import gateway.CalendarGateway;
import mapper.AppointmentMapper;

public class ExportService {
    private final AppointmentMapper appointmentMapper;
    private final CalendarGateway calendarGateway;

    public ExportService(AppointmentMapper appointmentMapper, CalendarGateway calendarGateway) {
        this.appointmentMapper = appointmentMapper;
        this.calendarGateway = calendarGateway;
    }


    public String exportProfessionalCalendar(String professionalId, LocalDate startDate, String filepath) {
        // If no start date is given then use the current date
        LocalDate fromDate = startDate != null ? startDate : LocalDate.now();

        List<CalendarEvent> events = new ArrayList<>();

        for(Appointment apt: appointmentMapper.findByProfessional(professionalId, fromDate)){
            events.add(new CalendarEvent("Appointment", apt.getDate(), apt.getStartTime(), apt.getEndTime()));

        }

        return calendarGateway.export(events, filepath);
    }

    public String exportPatientCalendar(String patiendId, LocalDate startDate, String filepath) {
        // If no start date is given then use the current date
        LocalDate fromDate = startDate != null ? startDate: LocalDate.now();

        List<CalendarEvent> events = new ArrayList<>();

        for(Appointment apt: appointmentMapper.findByPatient(patiendId, fromDate)) {
            events.add(new CalendarEvent("Appointment with " + apt.getProfessional().getName(),
                apt.getDate(), apt.getStartTime(), apt.getEndTime()));
        }
        return calendarGateway.export(events, filepath);
    }

    //Uncomment the code once the method is implemented
    // public String exportReferralTypeCalendar(String referralType, LocalDate startDate, String filepath) {
    //     LocalDate fromDate = startDate != null ? startDate: LocalDate.now();

    //     List<CalendarEvent> events = new ArrayList<>();

        
    //     for(Appointment apt: appointmentMapper.findByReferralType(referralType, fromDate)) {
    //         events.add(new CalendarEvent("Appointment with " + apt.getProfessional().getName(), 
    //             apt.getDate(), apt.getStartTime(), apt.getEndTime()));
    //     }
    //     return calendarGateway.export(events, filepath);
    // }

}

package service;

import domain.Availability;
import domain.AvailabilityStatus;
import domain.HealthcareProfessional;
import domain.RecurrenceFrequency;
import mapper.AvailabilityMapper;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AvailabilityService {

    private final AvailabilityMapper availabilityMapper;

    public AvailabilityService(AvailabilityMapper availabilityMapper) {
        this.availabilityMapper = availabilityMapper;
    }

    /**
     * Creates one availability for every date between startDate and endDate (inclusive) that matches the pattern.
     * WEEKLY uses daysOfWeek and ignores dayOfMonth; MONTHLY uses dayOfMonth and ignores daysOfWeek.
     * Does not check for overlap with existing availabilities.
     */
    public List<Availability> makeAvailability(HealthcareProfessional professional, LocalDate startDate, LocalDate endDate,
            RecurrenceFrequency frequency, Set<DayOfWeek> daysOfWeek, Integer dayOfMonth,
            LocalTime startTime, LocalTime endTime) {

        List<Availability> created = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            boolean matchesPattern = frequency == RecurrenceFrequency.WEEKLY
                    ? daysOfWeek.contains(date.getDayOfWeek())
                    : date.getDayOfMonth() == dayOfMonth;
            if (matchesPattern) {
                Availability availability = new Availability(professional, date, startTime, endTime);
                availabilityMapper.save(availability);
                created.add(availability);
            }
        }
        return created;
    }

    /** Returns only AVAILABLE slots. A null filter means "any". */
    public List<Availability> searchAvailability(String professionalId, String specialtyName, LocalDate fromDate, LocalDate toDate) {
        return availabilityMapper.findAll().stream()
                .filter(a -> a.getStatus() == AvailabilityStatus.AVAILABLE)
                .filter(a -> professionalId == null || a.getProfessional().getId().equals(professionalId))
                .filter(a -> specialtyName == null || a.getProfessional().getSpecialty().getName().equalsIgnoreCase(specialtyName))
                .filter(a -> fromDate == null || !a.getDate().isBefore(fromDate))
                .filter(a -> toDate == null || !a.getDate().isAfter(toDate))
                .toList();
    }
}

package gateway;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.ProdId;
import net.fortuna.ical4j.model.property.immutable.ImmutableCalScale;
import net.fortuna.ical4j.model.property.immutable.ImmutableVersion;
import net.fortuna.ical4j.util.RandomUidGenerator;

/**
 * Uses the iCal4J library to create a calendar and export it to a .ics file.
 */
public class iCal4JGateway implements CalendarGateway {

    /**
     * Export appointments to a calendar file
     * 
     * @param events   List of calendar events to export
     * @param filePath name of the file path to export to
     * @return file path of the exported calendar file
     */
    @Override
    public String export(List<CalendarEvent> events, String filePath) {
        // Doesn't create a calendar if there are no events to export
        if(events.isEmpty()) {
            return "No appointments to export. No calendar was created";
        }
        // Create an empty iCalendar object
        Calendar calendar = new Calendar();
        calendar.add(new ProdId("-//Clinic Appointment Tracking//EN"));
        calendar.add(ImmutableVersion.VERSION_2_0);
        calendar.add(ImmutableCalScale.GREGORIAN);

        // Create unique ids for the events
        RandomUidGenerator uidGenerator = new RandomUidGenerator();

        // Create events and add them to the calendar
        for (CalendarEvent event : events) {
            VEvent vEvent = new VEvent(
                    toInstant(event.getDate(), event.getStartTime()),
                    toInstant(event.getDate(), event.getEndTime()),
                    event.getTitle());
            vEvent.add(uidGenerator.generateUid());
            calendar.add(vEvent);
        }

        try {
            // Write the calendar to a .ics file
            FileOutputStream out = new FileOutputStream(filePath + ".ics");
            new CalendarOutputter().output(calendar, out);
            out.close();
        } catch (IOException e) {
            return "Error exporting calendar: " + e.getMessage() + ". Please try again.";
        } catch (Exception e) {
            return "Error exporting calendar: " + e.getMessage() + ". Please try again.";
        }

        return "Calendar exported to " + filePath + ".ics";
    }

    /**
     * Helper method to convert LocalDate and LocalTime to an Instant
     * This is used for a Calendar object
     * 
     * @param date LocalDate of the event
     * @param time LocalTime of the event
     * @return Instant of the event
     */
    private static Instant toInstant(LocalDate date, LocalTime time) {
        return date.atTime(time).atZone(ZoneId.systemDefault()).toInstant();
    }

}

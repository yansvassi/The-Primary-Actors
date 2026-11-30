package gateway;

import java.io.FileOutputStream;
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

public class iCal4JGateway implements CalendarGateway {

    @Override
    public String export(List<CalendarEvent> events, String filePath) {
        // Create an empty iCalendar object
        Calendar calendar = new Calendar();
        calendar.add(new ProdId("-//Clinic Appointment Tracking//EN"));
        calendar.add(ImmutableVersion.VERSION_2_0);
        calendar.add(ImmutableCalScale.GREGORIAN);

        // Create unique ids for the events
        RandomUidGenerator uidGenerator = new RandomUidGenerator();

        // Create events and add them to the calendar
        for(CalendarEvent event: events) {
            VEvent vEvent = new VEvent(
                toInstant(event.getDate(), event.getStartTime()),
                toInstant(event.getDate(), event.getEndTime()),
                event.getTitle()
            );
            vEvent.add(uidGenerator.generateUid());
            calendar.add(vEvent);
        }

        try {
            // Write the calendar to a file
            FileOutputStream out = new FileOutputStream(filePath);
            new CalendarOutputter().output(calendar, out);
        } catch (Exception e) {
            throw new RuntimeException("Error exporting calendar");
        }

        return filePath;
    }

    private static Instant toInstant(LocalDate date, LocalTime time) {
        return date.atTime(time).atZone(ZoneId.systemDefault()).toInstant();
    }
    
}

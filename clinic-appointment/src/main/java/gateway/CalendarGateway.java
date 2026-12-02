package gateway;

import java.util.List;

/**
 * Gateway interface to export appointments to a calendar file
 * Implemented by iCal4JGateway that will export to a .ics file.
 */
public interface CalendarGateway {

    /**
     * Export appointments to a calendar file
     */
    String export(List<CalendarEvent> events, String filePath);

}

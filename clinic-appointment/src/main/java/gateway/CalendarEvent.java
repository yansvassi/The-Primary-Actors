package gateway;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Calendar event object of an appointment that will be exported to a calendar file.
 */
public class CalendarEvent {
    private String title;               /* Title of the event */
    private LocalDate date;             /* Date of the event */
    private LocalTime startTime;        /* Start time of the event */
    private LocalTime endTime;          /* End time of the event */


    /**
     * Constructor for the CalendarEvent
     */
    public CalendarEvent(String title, LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.title = title;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    /**
     * Getter of the title
     * @return title of the event
     */
    public String getTitle() {
        return title;
    }

    /**
     * Getter of the date
     * @return date of the event
     */
    public LocalDate getDate() {
        return date;
    }


    /**
     * Getter of the start time
     * @return start time of the event
     */
    public LocalTime getStartTime() {
        return startTime;
    }


    /**
     * Getter of the end time
     * @return end time of the event
     */
    public LocalTime getEndTime() {
        return endTime;
    }
}

package gateway;

import java.time.LocalDate;
import java.time.LocalTime;

public class CalendarEvent {
    private String title;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    public CalendarEvent(String title, LocalDate date, LocalTime startTime, LocalTime endTime) {
        this.title = title;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }
}

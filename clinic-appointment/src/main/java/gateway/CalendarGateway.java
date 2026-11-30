package gateway;

import java.util.List;

public interface CalendarGateway {

    String export(List<CalendarEvent> events, String filePath);
    
}

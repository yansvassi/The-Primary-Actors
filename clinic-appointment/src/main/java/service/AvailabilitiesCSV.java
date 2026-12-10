package service;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import domain.Availability;
import domain.HealthcareProfessional;
import domain.MedicalSpecialty;
import mapper.HealthcareProfessionalMapper;

/**
 * Reads and writes availabilities as CSV, one per line, no header:
 * professional name, title, specialty, date (YYYY-MM-DD), start time (H:mm), end time (H:mm)
 */
public class AvailabilitiesCSV {

    public static List<Availability> importCSV(String filePath, HealthcareProfessionalMapper professionalMapper) throws IOException, DateTimeParseException {
        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        List<Availability> availabilities = new ArrayList<Availability>();
        String line;

        while((line = reader.readLine()) != null){
            if(line.trim().isEmpty()) {
                continue;
            }
            String[] values = line.split(",");
            String name = values[0].trim();
            String title = values[1].trim();
            MedicalSpecialty specialty = new MedicalSpecialty(values[2].trim());

            LocalDate date = LocalDate.parse(values[3].trim());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("H:mm");
            LocalTime startTime = LocalTime.parse(values[4].trim(), formatter);
            LocalTime endTime = LocalTime.parse(values[5].trim(), formatter);

            // Creates a new professional and adds to the repository if not already present
            HealthcareProfessional professional = professionalMapper
                    .findByNameAndSpecialty(name, specialty.getName())
                    .orElseGet(() -> professionalMapper.save(new HealthcareProfessional(name, title, specialty)));
            
            Availability availability = new Availability(professional, date, startTime, endTime);
            availabilities.add(availability);
        }

        reader.close();
        return availabilities;
    }

    

    // The filePath should include the .csv extension when passing as a parameter
    public static void exportCSV(String filePath, List<Availability> availabilities) throws IOException {
        FileWriter writer = new FileWriter(filePath);

        for(Availability availability: availabilities) {
            writer.write(availability + "\n");
        }
        writer.close();
    }
    
}

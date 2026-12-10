# SOEN 342 – Team "The-Primary-Actors"

Fall 2026 · Concordia University

## Team

| Name | Student ID | Role |
|------|-----------|------|
| Yana Vassilyev | 40270779 |  Team Leader  |
| Mia Matsumoto-Depatie | 40314818 | |
| Paulina Aguayo Dupin | 40299470 ||

## Demo video

[Watch the demo video](https://drive.google.com/file/d/1WdDIkAu9HeBWtEEO8lp_lrosY8Fk0TNp/view?usp=sharing)

## Project

Clinic appointment system, final version (Iteration IV). Console app with:

- searching and making availability
- booking (with or without a referral), cancelling, and closing appointments with notes
- issuing referrals and registering patient arrival
- CSV export of availabilities and appointments, and iCal (.ics) export of appointments

Data is saved in a SQLite database (`clinic.db`), so it is kept between runs.

## Running the app

Requires JDK 17 or newer. Maven does not need to be installed: the repository includes the Maven wrapper.

```bash
cd clinic-appointment
sh mvnw compile exec:java         # Windows: mvnw.cmd compile exec:java
```

If Maven is installed, `mvn compile exec:java` works too.

Run from `clinic-appointment/` so the relative paths to `availabilities.csv`, `clinic.db` and the export files resolve. On the first run the database is created and filled from `availabilities.csv`. Delete `clinic.db` to start over.

To run the automated checks:

```bash
sh mvnw compile exec:java -Dexec.mainClass=SmokeTest     # Windows: mvnw.cmd ...
```

The checks run against their own throwaway database (`clinic-test.db`), so they do not change the data in `clinic.db`.

Source code is in `clinic-appointment/src/main/java/`; the database schema is in `clinic-appointment/src/main/resources/schema.sql`.

## Using the app

The app shows a numbered menu:

| Option | What it does | Use case |
|---|---|---|
| 1 | Search availability | UC11 Search Availability |
| 2 | Make availability | UC5 Make Availability |
| 3 | Book an appointment (with or without a referral) | UC1 Book Appointment |
| 4 | Export availabilities to CSV | UC7 Export Availabilities |
| 5 | Export appointments to CSV | – |
| 6 | Show all availabilities | – |
| 7 | Show all appointments | – |
| 8 | Export appointments to iCal (.ics) | UC12 Export Appointments to Calendar |
| 9 | Close an appointment with additional notes | UC3 Conduct Consultation |
| 10 | Cancel an appointment | Cancel Appointment |
| 11 | Issue a referral | UC4 Issue Referral |
| 12 | Register patient arrival | UC2 Register Patient Arrival |

On the first run only availabilities are loaded. A patient is created the first time you book an appointment for them, and a referral when you issue one. A typical session is: search availability (1), book (3), register arrival (12), close the appointment with notes (9), then export to iCal (8).

Exported files are written to `clinic-appointment/`. For the CSV exports, type the full file name (e.g. `appointments-export.csv`). For the iCal export, type the name without an extension; `.ics` is added.

## Project structure

Source code in `clinic-appointment/src/main/java/`:

- `Main.java`: console user interface (presentation layer)
- `service/`: use-case controllers (`BookingService`, `AvailabilityService`, `ReferralService`, `ExportService`) and CSV import/export
- `domain/`: domain classes (`Appointment`, `Availability`, `Referral`, `Patient`, `HealthcareProfessional`, ...)
- `mapper/`: one Data Mapper per persisted class, each with an Identity Map; the only classes that use SQL
- `gateway/`: Gateway between the domain and the iCal4j library (`CalendarGateway`, `iCal4JGateway`)
- `db/`: SQLite connection and schema setup

## Known limitations

- The waiting-list use cases (UC8 Request Waiting-List Placement, UC9 Offer Freed Slot, UC10 Manage Waiting List) are part of the design artifacts but are not implemented in the app.
- Availabilities are imported from `availabilities.csv` on the first run only; there is no menu option to import a CSV file.

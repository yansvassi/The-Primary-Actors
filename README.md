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

Clinic appointment system, Iteration III. Console app with:

- searching and making availability
- booking (with or without a referral), cancelling, and closing appointments with notes
- issuing referrals and registering patient arrival
- CSV export of availabilities and appointments, and iCal (.ics) export of appointments

Data is saved in a SQLite database (`clinic.db`), so it is kept between runs.

## Running the prototype

Requires JDK 17 or newer and Maven.

```bash
cd clinic-appointment
mvn compile exec:java
```

Run from `clinic-appointment/` so the relative paths to `availabilities.csv`, `clinic.db` and the export files resolve. On the first run the database is created and filled from `availabilities.csv`. Delete `clinic.db` to start over.

To run the automated checks:

```bash
mvn compile exec:java -Dexec.mainClass=SmokeTest
```

Source code is in `clinic-appointment/src/main/java/`; the database schema is in `clinic-appointment/src/main/resources/schema.sql`.

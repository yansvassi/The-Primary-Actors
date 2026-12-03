# OCL Constraints – Iteration 3

Constraints on the classes of the Iteration 3 UML class diagram, written in the notation of the course slides.

## 1. An appointment ends after it starts

```ocl
context Appointment
inv: self.startTime < self.endTime
```

## 2. Finding a patient's appointments

```ocl
context AppointmentMapper::findByPatient(patientId: String, fromDate: LocalDate): List(Appointment)
post:
  -- every appointment returned belongs to this patient and is on or after fromDate
  result -> forAll(a: Appointment |
       a.patient.id = patientId and a.date >= fromDate)
```

## 3. Marking a time slot as booked

```ocl
context Availability::markBooked(): void
pre:
  -- only a free time slot can be booked
  self.status = AvailabilityStatus::AVAILABLE
post:
  -- the time slot is now booked
  self.status = AvailabilityStatus::BOOKED
```

## 4. Freeing a time slot

```ocl
context Availability::markAvailable(): void
post:
  -- the time slot can be booked again
  self.status = AvailabilityStatus::AVAILABLE
```

## 5. Cancelling an appointment

```ocl
context Appointment::cancel(): void
pre:
  -- a completed appointment cannot be cancelled
  self.status <> AppointmentStatus::COMPLETED
post:
  -- the appointment is cancelled
  self.status = AppointmentStatus::CANCELLED
  -- the date and time of the appointment have not changed
  and self.date = self.date@pre
  and self.startTime = self.startTime@pre
```
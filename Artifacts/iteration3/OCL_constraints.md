# OCL Constraints – Iteration 3

Constraints on the classes of the Iteration 3 UML class diagram.

## 1. An appointment ends after it starts

```ocl
context Appointment
inv: self.startTime < self.endTime
```

## 2. A patient's referrals have unique ids

```ocl
context Patient
inv: self.refferal -> forAll(r1, r2: Refferal |
       r1 <> r2 implies r1.id <> r2.id)
```

## 3. Attaching a referral to an appointment

```ocl
context Appointment::setReferral(r: Refferal): void
pre:
  -- the referral belongs to the patient of this appointment
  self.patient.refferal -> includes(r)
post:
  -- the appointment is authorized by this referral
  self.refferal = r
```

## 4. Marking a time slot as booked

```ocl
context Availability::markBooked(): void
pre:
  -- only a free time slot can be booked
  self.status = AvailabilityStatus::AVAILABLE
post:
  -- the time slot is now booked
  self.status = AvailabilityStatus::BOOKED
```

## 5. Closing an appointment

```ocl
context Appointment::close(notes: String): void
pre:
  -- only a booked appointment can be closed
  self.status = AppointmentStatus::BOOKED
post:
  -- the appointment is completed and keeps the notes
  self.status = AppointmentStatus::COMPLETED
  and self.additionalNotes = notes
  -- the date and time of the appointment have not changed
  and self.date = self.date@pre
  and self.startTime = self.startTime@pre
```
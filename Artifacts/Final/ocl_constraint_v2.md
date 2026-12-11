# OCL Constraints
## 1. An appointment ends after it starts

```ocl
context Appointment
inv: self.startTime < self.endTime
```

## 2. A referral identifies a referring professional

```ocl
context Referral
inv: self.referringProfessional -> notEmpty()
```

## 3. A referral identifies a requested specialty or professional

```ocl
context Referral
inv: self.requestedSpecialty -> notEmpty()
     or self.requestedProfessional -> notEmpty()
```

## 4. A booked appointment falls within the professional's availability

```ocl
context Appointment
inv: self.professional.availability -> exists(av: Availability |
       av.date = self.date
       and av.startTime <= self.startTime
       and self.endTime <= av.endTime)
```

## 5. A professional is not double-booked

Two appointments that touch (e.g. 9:00–9:30 and 9:30–10:00) do not overlap. Cancelled appointments are ignored, so a freed slot can be booked again.

```ocl
context HealthcareProfessional
inv: self.appointment -> select(a: Appointment | a.status <> AppointmentStatus::CANCELLED)
       -> forAll(a1, a2: Appointment |
            (a1 <> a2 and a1.date = a2.date)
            implies (a1.endTime <= a2.startTime or a2.endTime <= a1.startTime))
```

## 6. A resource is not double-booked

No longer applies: resources were removed from the design, so no class in the final class diagram represents a resource or links one to an appointment.
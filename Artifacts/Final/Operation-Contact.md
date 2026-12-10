# Operation Contracts

## UC1: Book Appointment

**Contract CO1: makeNewAppointment**

- Operation: makeNewAppointment (patientId:String)
- Cross References: Use Case: Book Appointment
- Preconditions: The administrative staff member is logged in. A patient with patientId exists.
- Postconditions:
    - An appointment was created associated with a patient
    - Status is set to pending

**Contract CO2: attachReferal**

- Operation: attachReferral (referralId: String)
- Cross References: Use Case: Book Appointment
- Preconditions: An appointment is being booked and service requires referral.
- Postconditions:
    - A booking was associated with a referral

**Contract CO3: requestTimeSlot**

- Operation: requestTimeSlot(professionalId: String, dateTime: DateTime)
- Cross References: Use Case: Book Appointment
- Preconditions: Appointment is being booked. Healthcare professional timeslot is available. The patient has no other appointment at the same time.
- Postconditions:
    - The booking was associated with healthcare professional
    - The booking was associated with Timeslot
    - The booking was associated with dateTime

**Contract CO4: endBooking**

- Operation: endBooking()
- Cross References: Use Case: Book Appointment
- Preconditions: An appointment is being booked and has a patient, a healthcare profession and a timeslot.
- Postconditions:
    - Appointment status is set to “Booked”
    - Timeslot is not available anymore
    - LogEntry is created

**Contract CO5: cancelBooking**

- Operation: cancelBooking()
- Cross References: Use Case: Book Appointment
- Preconditions: An appointment is being booked.
- Postconditions:
    - All associations are deleted
    - Appointment is deleted
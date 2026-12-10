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

## UC2: Register Patient Arrival

**Contract CO6: registerArrival**

- Operation: registerArrival (appointmentId:String)
- Cross References: Use Case: Register Patient Arrival
- Preconditions: The admin member is logged in. An appointment exists at the moment of the arrival.
- Postconditions:
    - Appointment is set to “Arrived” with timestamp
    - LogEntry created
    - Register arrival

## UC3: Conduct Consultation

**Contract CO7: startConsultation**

- Operation: startConsultation (appointmentId:String)
- Cross References: Use Case: Conduct Consultation
- Preconditions: The healthcare profession is logged in. An appointment exists and has the status “Booked” or “Arrived”.
- Postconditions:
    - A consultation was created
    - Consultation startTime is set to current time
    - Consultation associated with appointment
    - Consultation associated to patient’s record
    - LogEntry is created
    - LogEntry is associated with Healthcare Professional

**Contract CO8: recordAdditionalNotes**

- Operation: recordAdditionalNotes(notes: String)
- Cross References: Use Case: Conduct Consultation
- Preconditions: A consultation is in progress.
- Postconditions:
    - Appointment has additionalNotes attribute set

**Contract CO9: requestFollowUp**

- Operation: requestFollowUp (timeFrame: String, reason: String)
- Cross References: Use Case: Conduct Consultation
- Preconditions: A consultation is in progress.
- Postconditions:
    - FollowUpRequest is created
    - FollowUpRequest associated with Consultation

**Contract CO10: endConsultation**

- Operation: endConsultation()
- Cross References: Use Case: Conduct Consultation
- Preconditions: A consultation is in progress and notes have been recorded.
- Postconditions:
    - Consultation endTime is set to current time
    - Appointment is set to “Completed”
    - Log Entry is created
    - LogEntry action set to “Record consultation”
    - LogEntry associated to Healthcare Professional

## UC4: Issue Referral

**Contract CO11: makeNewReferral**

- Operation: makeNewReferral()
- Cross References: Use Case: Issue Referral
- Preconditions: The healthcare professional is logged in. A patient was selected.
- Postconditions:
    - A referral was created associated with a patient
    - Referral associated with the referring Healthcare Professional

**Contract CO12: enterReferralDetails**

- Operation: enterReferralDetails(requestedSpecialty: String, clinicalReason: String, priority: String)
- Cross References: Use Case: Issue Referral
- Preconditions: A referral is being issued. The requested specialty is offered at the clinic.
- Postconditions:
    - Referral associated with the requested specialty
    - Referral clinicalReason and priority attributes set

**Contract CO13: endReferral**

- Operation: endReferral()
- Cross References: Use Case: Issue Referral
- Preconditions: A referral is being issued and has a requested specialty.
- Postconditions:
    - Referral status is set to “Pending”

**Contract CO14: cancelReferral**

- Operation: cancelReferral()
- Cross References: Use Case: Issue Referral
- Preconditions: A referral is being issued.
- Postconditions:
    - All associations are deleted
    - Referral is deleted

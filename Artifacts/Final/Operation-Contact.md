# Operation Contracts

## UC1: Book Appointment

**Contract CO1: makeNewAppointment**

- Operation: makeNewAppointment (patientId:String)
- Cross References: Use Case: Book Appointment
- Preconditions: The administrative staff member is logged in. A patient with patientId exists.
- Postconditions:
    - An appointment was created (instance creation)
    - The appointment was associated with the patient (association formed)

**Contract CO2: attachReferal**

- Operation: attachReferral (referralId: String)
- Cross References: Use Case: Book Appointment
- Preconditions: An appointment is being booked and the appointment's specialty requires a referral.
- Postconditions:
    - A booking was associated with a referral (association formed)

**Contract CO3: requestTimeSlot**

- Operation: requestTimeSlot(professionalId: String, dateTime: DateTime)
- Cross References: Use Case: Book Appointment
- Preconditions: Appointment is being booked. Healthcare professional Availability is available. The patient has no other appointment at the same time.
- Postconditions:
    - The booking was associated with healthcare professional (association formed)
    - The booking was associated with Availability (association formed)
    - The booking date and time were set to dateTime (attribute modification)

**Contract CO4: endBooking**

- Operation: endBooking()
- Cross References: Use Case: Book Appointment
- Preconditions: An appointment is being booked and has a patient, a healthcare profession and an Availability.
- Postconditions:
    - Appointment status became “Booked” (attribute modification)
    - Availability status became “Booked” (attribute modification)

**Contract CO5: cancelBooking**

- Operation: cancelBooking()
- Cross References: Use Case: Book Appointment
- Preconditions: An appointment is being booked.
- Postconditions:
    - All associations are deleted (association broken)
    - Appointment is deleted (instance deletion)

## UC2: Register Patient Arrival

**Contract CO6: registerArrival**

- Operation: registerArrival (appointmentId:String)
- Cross References: Use Case: Register Patient Arrival
- Preconditions: The admin member is logged in. An appointment with appointmentId exists and has status “Booked”.
- Postconditions:
    - Appointment status became “Arrived” (attribute modification)

## UC3: Conduct Consultation

**Contract CO7: recordAdditionalNotes**

- Operation: recordAdditionalNotes(notes: String)
- Cross References: Use Case: Conduct Consultation
- Preconditions: A consultation is in progress.
- Postconditions:
    - Appointment has additionalNotes attribute set (attribute modification)

**Contract CO8: requestFollowUp**

- Operation: requestFollowUp (timeFrame: String, reason: String)
- Cross References: Use Case: Conduct Consultation
- Preconditions: A consultation is in progress.
- Postconditions:
    - FollowUpRequest is created (instance creation)
    - FollowUpRequest associated with Appointment (association formed)

**Contract CO9: endConsultation**

- Operation: endConsultation()
- Cross References: Use Case: Conduct Consultation
- Preconditions: A consultation is in progress and notes have been recorded.
- Postconditions:
    - Appointment status became “Completed” (attribute modification)

## UC4: Issue Referral

**Contract CO10: makeNewReferral**

- Operation: makeNewReferral()
- Cross References: Use Case: Issue Referral
- Preconditions: The healthcare professional is logged in. A patient was selected.
- Postconditions:
    - A referral was created (instance creation)
    - Referral associated with the patient (association formed)
    - Referral associated with the referring Healthcare Professional (association formed)

**Contract CO11: enterReferralDetails**

- Operation: enterReferralDetails(requestedSpecialty: String, clinicalReason: String, priority: String)
- Cross References: Use Case: Issue Referral
- Preconditions: A referral is being issued. The requested specialty is offered at the clinic.
- Postconditions:
    - Referral associated with the requested specialty (association formed)
    - Referral clinicalReason and priority attributes set (attribute modification)

**Contract CO12: endReferral**

- Operation: endReferral()
- Cross References: Use Case: Issue Referral
- Preconditions: A referral is being issued and has a requested specialty.
- Postconditions:
    - Referral status became “Pending” (attribute modification)

**Contract CO13: cancelReferral**

- Operation: cancelReferral()
- Cross References: Use Case: Issue Referral
- Preconditions: A referral is being issued.
- Postconditions:
    - All associations are deleted (association broken)
    - Referral is deleted (instance deletion)

## UC5: Make Availability

**Contract CO14: makeAvailability**

- Operation: makeAvailability(professionalId: String, startDate: LocalDate, endDate: LocalDate, frequency: RecurrenceFrequency, daysOfWeek: Set\<DayOfWeek\>, dayOfMonth: Integer, startTime: LocalTime, endTime: LocalTime)
- Cross References: Use Case: Make Availability
- Preconditions: The administrative staff member is logged in. A healthcare professional with professionalId exists. Start date is before end date and start time is before end time.
- Postconditions:
    - An Availability was created for each date that matches the recurrence (instance creation)
    - Each Availability associated with the healthcare professional (association formed)
    - Each Availability status became “Available” (attribute modification)

## UC6: Import Availabilities

**Contract CO15: importAvailabilities**

- Operation: importAvailabilities(filePath: String)
- Cross References: Use Case: Import Availabilities
- Preconditions: The administrative staff member is logged in. The file exists and is a valid CSV file.
- Postconditions:
    - An Availability was created for each row of the file (instance creation)
    - Each Availability associated with its healthcare professional (association formed)
    - Each Availability status became “Available” (attribute modification)

## UC8: Request Waiting-List Placement

**Contract CO16: addToWaitingList**

- Operation: addToWaitingList(patientId: String, professionalId: String, specialty: String, fromDate: LocalDate, toDate: LocalDate, description: String)
- Cross References: Use Case: Request Waiting-List Placement
- Preconditions: The administrative staff member is logged in. A patient with patientId exists. The patient is not already on the waiting list for this request.
- Postconditions:
    - A WaitListEntry was created (instance creation)
    - WaitListEntry associated with the patient (association formed)
    - WaitListEntry associated with the waiting list (association formed)
    - WaitListEntry associated with the healthcare professional or specialty (association formed)
    - WaitListEntry dateRequested, requestedDateRange, description and priority attributes set (attribute modification)
    - WaitListEntry status became “Waiting” (attribute modification)

## UC9: Offer Freed Slot

**Contract CO17: cancelAppointment**

- Operation: cancelAppointment(appointmentId: String)
- Cross References: Use Case: Offer Freed Slot
- Preconditions: An appointment with appointmentId exists and has the status “Booked”.
- Postconditions:
    - Appointment status became “Cancelled” (attribute modification)
    - Availability of the appointment status became “Available” (attribute modification)

**Contract CO18: offerSlot**

- Operation: offerSlot(entryId: String, availabilityId: String)
- Cross References: Use Case: Offer Freed Slot
- Preconditions: A WaitListEntry with entryId exists and has the status “Waiting”. The Availability with availabilityId has the status “Available”.
- Postconditions:
    - WaitListEntry associated with the offered Availability (association formed)
    - WaitListEntry status became “Offered” (attribute modification)

**Contract CO19: recordOfferResponse**

- Operation: recordOfferResponse(entryId: String, response: OfferResponse)
- Cross References: Use Case: Offer Freed Slot
- Preconditions: A WaitListEntry with entryId exists and has the status “Offered”.
- Postconditions:
    - If accepted:
        - An appointment was created (instance creation)
        - Appointment associated with the patient, the healthcare professional and the Availability (association formed)
        - Appointment status became “Booked” (attribute modification)
        - Availability status became “Booked” (attribute modification)
        - WaitListEntry status became “Booked” (attribute modification)
    - If declined:
        - WaitListEntry status became “Declined” (attribute modification)

**Contract CO20: removeFromWaitingList**

- Operation: removeFromWaitingList(entryId: String)
- Cross References: Use Case: Offer Freed Slot
- Preconditions: A WaitListEntry with entryId exists.
- Postconditions:
    - All associations are deleted (association broken)
    - WaitListEntry is deleted (instance deletion)

## UC10: Manage Waiting List

**Contract CO21: changePriority**

- Operation: changePriority(entryId: String, newPriority: Integer)
- Cross References: Use Case: Manage Waiting List
- Preconditions: A WaitListEntry with entryId exists and newPriority is valid.
- Postconditions:
    - WaitListEntry priority became newPriority (attribute modification)
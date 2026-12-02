CREATE TABLE IF NOT EXISTS medical_specialty (
  id   TEXT PRIMARY KEY,
  name TEXT NOT NULL UNIQUE
);

-- Single Table Inheritance for ClinicStaff
CREATE TABLE IF NOT EXISTS clinic_staff (
  id           TEXT PRIMARY KEY,
  staff_type   TEXT NOT NULL,              -- 'PROFESSIONAL' | 'ADMIN'
  name         TEXT NOT NULL,
  title        TEXT,                       -- professionals only
  specialty_id TEXT REFERENCES medical_specialty(id)
);

CREATE TABLE IF NOT EXISTS patient (
  id          TEXT PRIMARY KEY,
  first_name  TEXT NOT NULL,
  last_name   TEXT NOT NULL,
  phone       TEXT,
  ramq_number TEXT UNIQUE
);

CREATE TABLE IF NOT EXISTS availability (
  id              TEXT PRIMARY KEY,
  professional_id TEXT NOT NULL REFERENCES clinic_staff(id),
  date            TEXT NOT NULL,           -- '2026-11-02'
  start_time      TEXT NOT NULL,           -- '09:00'
  end_time        TEXT NOT NULL,
  status          TEXT NOT NULL,           -- AVAILABLE | BOOKED
  CHECK (start_time < end_time)
);

CREATE TABLE IF NOT EXISTS referral (
  id                        TEXT PRIMARY KEY,
  patient_id                TEXT NOT NULL REFERENCES patient(id),
  referring_professional_id TEXT NOT NULL REFERENCES clinic_staff(id),
  requested_specialty_id    TEXT REFERENCES medical_specialty(id),
  requested_professional_id TEXT REFERENCES clinic_staff(id),
  referral_type             TEXT NOT NULL,
  clinical_reason           TEXT,
  priority                  TEXT,
  status                    TEXT NOT NULL DEFAULT 'PENDING',
  CHECK (requested_specialty_id IS NOT NULL OR requested_professional_id IS NOT NULL)
);

CREATE TABLE IF NOT EXISTS appointment (
  id               TEXT PRIMARY KEY,
  professional_id  TEXT NOT NULL REFERENCES clinic_staff(id),
  patient_id       TEXT NOT NULL REFERENCES patient(id),
  availability_id  TEXT REFERENCES availability(id),
  referral_id      TEXT REFERENCES referral(id),
  date             TEXT NOT NULL,
  start_time       TEXT NOT NULL,
  end_time         TEXT NOT NULL,
  status           TEXT NOT NULL,          -- BOOKED | ARRIVED | CANCELLED | COMPLETED
  additional_notes TEXT,
  CHECK (start_time < end_time)
);

CREATE TABLE IF NOT EXISTS resource (
  id   TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  type TEXT
);

-- Association Table Mapping (many-to-many)
CREATE TABLE IF NOT EXISTS appointment_resource (
  appointment_id TEXT REFERENCES appointment(id),
  resource_id    TEXT REFERENCES resource(id),
  PRIMARY KEY (appointment_id, resource_id)
);
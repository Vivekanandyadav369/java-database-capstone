# Smart Clinic Management System: Database Design

## 1. Introduction

The Smart Clinic Management System needs to manage different types of information, including patients, doctors, appointments, prescriptions, and doctor availability.

For this project, I have chosen a hybrid database approach using MySQL and MongoDB.

- MySQL will store structured data such as patient details, doctor details, appointments, and availability.
- MongoDB will store flexible data such as prescriptions, including medicines, dosage instructions, and doctor notes.

This approach will help organize the data and make it easier to manage relationships between different records.

## 2. MySQL Database Design

MySQL is suitable for storing structured data where relationships between records are important.

I have designed the following five tables for the Smart Clinic Management System.

### 2.1 Table: patients

This table stores the basic information of registered patients.

| Column Name   | Data Type    | Constraints                 |
| ------------- | ------------ | --------------------------- |
| patient_id    | BIGINT       | Primary Key, Auto Increment |
| full_name     | VARCHAR(100) | NOT NULL                    |
| email         | VARCHAR(150) | NOT NULL, UNIQUE            |
| password      | VARCHAR(255) | NOT NULL                    |
| phone         | VARCHAR(15)  | NOT NULL                    |
| date_of_birth | DATE         | NULL                        |
| gender        | VARCHAR(20)  | NULL                        |
| created_at    | TIMESTAMP    | DEFAULT CURRENT_TIMESTAMP   |

**Design Decision:**

Each patient will have a unique ID and email address. Patient records should be retained even if a patient stops using the clinic, because their previous appointment history may be needed later.

### 2.2 Table: doctors

This table stores information about doctors registered in the clinic.

| Column Name         | Data Type    | Constraints                 |
| ------------------- | ------------ | --------------------------- |
| doctor_id           | BIGINT       | Primary Key, Auto Increment |
| full_name           | VARCHAR(100) | NOT NULL                    |
| email               | VARCHAR(150) | NOT NULL, UNIQUE            |
| password            | VARCHAR(255) | NOT NULL                    |
| specialization      | VARCHAR(100) | NOT NULL                    |
| phone               | VARCHAR(15)  | NOT NULL                    |
| availability_status | BOOLEAN      | NOT NULL, DEFAULT TRUE      |
| created_at          | TIMESTAMP    | DEFAULT CURRENT_TIMESTAMP   |

**Design Decision:**

Each doctor will have a unique ID and email address. The availability status will help identify whether a doctor is currently accepting appointments.

### 2.3 Table: appointments

This table stores appointment details and connects patients with doctors.

| Column Name      | Data Type   | Constraints                   |
| ---------------- | ----------- | ----------------------------- |
| appointment_id   | BIGINT      | Primary Key, Auto Increment   |
| patient_id       | BIGINT      | Foreign Key, NOT NULL         |
| doctor_id        | BIGINT      | Foreign Key, NOT NULL         |
| appointment_date | DATE        | NOT NULL                      |
| start_time       | TIME        | NOT NULL                      |
| end_time         | TIME        | NOT NULL                      |
| status           | VARCHAR(20) | NOT NULL, DEFAULT 'SCHEDULED' |
| created_at       | TIMESTAMP   | DEFAULT CURRENT_TIMESTAMP     |

**Foreign Key Relationships:**

- `patient_id` references `patients(patient_id)`.
- `doctor_id` references `doctors(doctor_id)`.

**Design Decision:**

An appointment must belong to an existing patient and doctor. The status field will help track whether an appointment is scheduled, completed, or cancelled.

Past appointments should be retained for future reference. Therefore, deleting a patient or doctor should not automatically delete their appointment history.

The application should also check doctor availability and existing appointments before confirming a new booking. This will help prevent overlapping appointments.

### 2.4 Table: admin

This table stores the login details of clinic administrators.

| Column Name | Data Type    | Constraints                 |
| ----------- | ------------ | --------------------------- |
| admin_id    | BIGINT       | Primary Key, Auto Increment |
| username    | VARCHAR(50)  | NOT NULL, UNIQUE            |
| email       | VARCHAR(150) | NOT NULL, UNIQUE            |
| password    | VARCHAR(255) | NOT NULL                    |
| created_at  | TIMESTAMP    | DEFAULT CURRENT_TIMESTAMP   |

**Design Decision:**

The Admin table will store the details of users who manage the clinic system. A unique username and email will prevent duplicate admin accounts.

### 2.5 Table: doctor_availability

This table stores the working days and available time slots of doctors.

| Column Name     | Data Type | Constraints                 |
| --------------- | --------- | --------------------------- |
| availability_id | BIGINT    | Primary Key, Auto Increment |
| doctor_id       | BIGINT    | Foreign Key, NOT NULL       |
| available_date  | DATE      | NOT NULL                    |
| start_time      | TIME      | NOT NULL                    |
| end_time        | TIME      | NOT NULL                    |
| is_available    | BOOLEAN   | NOT NULL, DEFAULT TRUE      |

**Foreign Key Relationship:**

- `doctor_id` references `doctors(doctor_id)`.

**Design Decision:**

Each doctor can have different working hours and available time slots. Keeping this information in a separate table makes it easier to manage availability without changing the doctor profile.

The application should check this table before allowing patients to book appointments.

## 3. MongoDB Collection Design

MongoDB will be used for information that may have different structures or additional fields.

### 3.1 Collection: prescriptions

I have selected the prescriptions collection because a prescription can contain multiple medicines, different dosage instructions, and additional notes from the doctor.

**Sample JSON Document:**

```json
{
  "_id": "64abc123456789abcdef0001",
  "appointmentId": 501,
  "patientId": 101,
  "doctorId": 201,
  "prescriptionDate": "2026-12-15",
  "diagnosis": "Common Cold",
  "medicines": [
    {
      "name": "Paracetamol",
      "dosage": "500 mg",
      "frequency": "Twice a day",
      "duration": "3 days",
      "instructions": "Take after meals"
    },
    {
      "name": "Cetirizine",
      "dosage": "10 mg",
      "frequency": "Once a day",
      "duration": "3 days",
      "instructions": "Take at night"
    }
  ],
  "doctorNotes": {
    "advice": "Take proper rest and drink enough water.",
    "followUpRequired": true,
    "followUpDate": "2026-12-22"
  },
  "createdAt": "2026-12-15T10:30:00Z"
}
```

**Design Decision:**

- The medicines field is an array because one prescription can contain multiple medicines.
- Each medicine has its own dosage, frequency, duration, and instructions.
- Doctor notes are stored as a nested document.
- Patient, doctor, and appointment IDs are used to connect the prescription with existing MySQL records instead of storing the complete patient or doctor details again.

A prescription will be linked to a specific appointment so that it can be traced back to the consultation.

## 4. Overall Design Decisions

I have chosen MySQL for the main clinic information because patients, doctors, and appointments have clear relationships.

Primary keys will uniquely identify records, while foreign keys will connect related tables. Constraints such as NOT NULL and UNIQUE will help maintain data accuracy.

Doctor availability is stored separately so that working hours and available slots can be managed independently.

I have chosen MongoDB for prescriptions because their structure can vary depending on the number of medicines and additional doctor notes. Nested documents and arrays make it easier to store this information together.

## 5. Conclusion

This database design uses MySQL and MongoDB to manage different types of clinic information.

MySQL will handle structured records and relationships, while MongoDB will store flexible prescription documents.

This design will serve as a foundation for creating Java models using Spring Data JPA and Spring Data MongoDB in the upcoming labs.

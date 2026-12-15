# Smart Clinic: User Stories

## Exercise 1: Admin User Stories

### Issue 1: Admin Login

**Title:** Admin Login

_As an Admin, I want to log in using my username and password so that I can manage the clinic portal._

**Acceptance Criteria:**

1. The Admin should be able to log in with the correct username and password.
2. An error message should appear if the login details are incorrect.
3. After logging in, the Admin should be taken to the dashboard.

**Priority:** High

**Story Points:** 5

**Notes:**

- Only the Admin should have access to admin features.

---

### Issue 2: Admin Logout

**Title:** Admin Logout

_As an Admin, I want to log out of the portal so that no one else can use my account without permission._

**Acceptance Criteria:**

1. The Admin should be able to log out using the logout option.
2. The current session should end after logout.
3. The Admin should be taken back to the login page.

**Priority:** High

**Story Points:** 3

**Notes:**

- The Admin should need to log in again to access the portal.

---

### Issue 3: Add Doctor

**Title:** Add a Doctor

_As an Admin, I want to add doctors to the portal so that they can start using the clinic system._

**Acceptance Criteria:**

1. The Admin should be able to enter a doctor's details.
2. The system should check that the required information is provided.
3. The doctor should be added to the portal after submitting the details.
4. A success message should be displayed.

**Priority:** High

**Story Points:** 5

**Notes:**

- Only the Admin can add doctors.

---

### Issue 4: Delete Doctor Profile

**Title:** Delete a Doctor's Profile

_As an Admin, I want to delete a doctor's profile so that doctors who are no longer working with the clinic can be removed from the portal._

**Acceptance Criteria:**

1. The Admin should be able to select a doctor's profile.
2. The system should ask for confirmation before deleting it.
3. The selected doctor's profile should be removed.
4. The deleted doctor should no longer be able to access the portal.

**Priority:** Medium

**Story Points:** 5

**Notes:**

- The Admin should check existing appointments before deleting a profile.

---

### Issue 5: Monthly Appointment Statistics

**Title:** Get Monthly Appointment Count

_As an Admin, I want to run a stored procedure in MySQL CLI to get the number of appointments each month so that I can keep track of clinic activity._

**Acceptance Criteria:**

1. A stored procedure should be created to count appointments.
2. The procedure should group appointments by month.
3. The Admin should be able to run it through MySQL CLI.
4. The result should show each month along with its appointment count.

**Priority:** Medium

**Story Points:** 5

**Notes:**

- The procedure should use the appointment data stored in MySQL.

---

## Exercise 3: Patient User Stories

### Issue 6: View Doctors

**Title:** View the List of Doctors

_As a Patient, I want to see the list of doctors without logging in so that I can check which doctors are available before registering._

**Acceptance Criteria:**

1. Patients should be able to open the doctor list without logging in.
2. The list should show the doctors' names and specializations.
3. Patients should be able to view basic information about each doctor.

**Priority:** High

**Story Points:** 3

**Notes:**

- Patients do not need an account just to view the doctor list.

---

### Issue 7: Patient Registration

**Title:** Patient Sign Up

_As a Patient, I want to create an account using my email and password so that I can book appointments._

**Acceptance Criteria:**

1. Patients should be able to register using their email and password.
2. The system should check the entered details.
3. The same email should not be used to create multiple accounts.
4. A success message should appear after registration.

**Priority:** High

**Story Points:** 5

**Notes:**

- Every patient should have a unique email address.

---

### Issue 8: Patient Login

**Title:** Patient Login

_As a Patient, I want to log in to the portal so that I can manage my appointments._

**Acceptance Criteria:**

1. Patients should be able to log in using their registered email and password.
2. An error message should appear if the details are incorrect.
3. After successful login, patients should be taken to their dashboard.

**Priority:** High

**Story Points:** 3

**Notes:**

- Patients must register before they can log in.

---

### Issue 9: Patient Logout

**Title:** Patient Logout

_As a Patient, I want to log out of my account so that my account remains safe when I leave the portal._

**Acceptance Criteria:**

1. Patients should be able to log out using the logout option.
2. Their current session should end.
3. They should be taken back to the login page.

**Priority:** High

**Story Points:** 2

**Notes:**

- Patients will need to log in again to access their account.

---

### Issue 10: Book an Appointment

**Title:** Book an Hour-Long Appointment

_As a Patient, I want to book an hour-long appointment with a doctor so that I can discuss my health concerns._

**Acceptance Criteria:**

1. Patients should log in before booking an appointment.
2. They should be able to choose a doctor and appointment date.
3. The system should show the available time slots.
4. Each appointment should be one hour long.
5. The same time slot should not be booked by two patients.
6. A confirmation message should appear after booking.

**Priority:** High

**Story Points:** 8

**Notes:**

- Each appointment should have a duration of 60 minutes.

---

### Issue 11: View Upcoming Appointments

**Title:** View Upcoming Appointments

_As a Patient, I want to see my upcoming appointments so that I know when I need to visit the doctor._

**Acceptance Criteria:**

1. Patients should be able to see their upcoming appointments.
2. The appointment details should include the doctor's name, date, and time.
3. Patients should be able to check the appointment status.
4. Appointments should be shown in date and time order.

**Priority:** High

**Story Points:** 3

**Notes:**

- Patients should only be able to see their own appointments.

---

## Exercise 4: Doctor User Stories

### Issue 12: Doctor Login

**Title:** Doctor Login

_As a Doctor, I want to log in to the portal so that I can manage my appointments._

**Acceptance Criteria:**

1. Doctors should be able to log in using their correct credentials.
2. An error message should appear if the login details are incorrect.
3. After logging in, doctors should be taken to their dashboard.

**Priority:** High

**Story Points:** 3

**Notes:**

- Only registered doctors should be able to log in.

---

### Issue 13: Doctor Logout

**Title:** Doctor Logout

_As a Doctor, I want to log out of the portal so that my account and information remain safe._

**Acceptance Criteria:**

1. Doctors should be able to log out using the logout option.
2. Their current session should end.
3. They should be taken back to the login page.

**Priority:** High

**Story Points:** 2

**Notes:**

- Doctors will need to log in again to access their account.

---

### Issue 14: View Appointment Calendar

**Title:** View Appointment Calendar

_As a Doctor, I want to see my appointment calendar so that I can plan my day and manage my schedule._

**Acceptance Criteria:**

1. Doctors should be able to view their appointments in a calendar.
2. Each appointment should show the patient's name, date, and time.
3. Doctors should be able to check their upcoming appointments.
4. Appointments should be displayed in the correct date and time order.

**Priority:** High

**Story Points:** 5

**Notes:**

- Doctors should only see their own appointments.

---

### Issue 15: Mark Unavailability

**Title:** Mark Unavailable Time Slots

_As a Doctor, I want to mark the dates and times when I am unavailable so that patients do not book appointments during those times._

**Acceptance Criteria:**

1. Doctors should be able to mark dates or time slots as unavailable.
2. They should be able to update their availability when needed.
3. Unavailable time slots should not appear in the patient booking section.
4. Patients should only be able to book available slots.

**Priority:** High

**Story Points:** 5

**Notes:**

- Any changes in availability should be reflected in the booking section.

---

### Issue 16: Update Doctor Profile

**Title:** Update Doctor Profile

_As a Doctor, I want to update my specialization and contact details so that patients can see my latest information._

**Acceptance Criteria:**

1. Doctors should be able to view their profile details.
2. They should be able to update their specialization.
3. They should be able to change their contact information.
4. The updated details should be visible to patients.
5. A success message should appear after saving the changes.

**Priority:** Medium

**Story Points:** 5

**Notes:**

- Doctors should only be able to edit their own profiles.

---

### Issue 17: View Patient Details

**Title:** View Patient Details

_As a Doctor, I want to view the details of patients who have upcoming appointments with me so that I can prepare for their consultations._

**Acceptance Criteria:**

1. Doctors should be able to view the details of their upcoming patients.
2. The system should show the relevant patient information.
3. Doctors should be able to see the appointment date and time.
4. Doctors should only be able to view details of patients who have appointments with them.

**Priority:** High

**Story Points:** 5

**Notes:**

- Patient details should only be accessible to the doctor handling the appointment.

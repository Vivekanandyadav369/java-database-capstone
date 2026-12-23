
import { showBookingOverlay } from "./bookingOverlay.js";
import { deleteDoctor } from "../services/doctorServices.js";
import { getPatientData } from "../services/patientServices.js";

export function createDoctorCard(doctor) {

  const card = document.createElement("div");
  card.classList.add("doctor-card");

  const role = localStorage.getItem("userRole");

  // Doctor information
  const infoDiv = document.createElement("div");
  infoDiv.classList.add("doctor-info");

  const name = document.createElement("h3");
  name.textContent = doctor.name;

  const specialty = document.createElement("p");
  specialty.textContent = `Specialty: ${doctor.specialty}`;

  const email = document.createElement("p");
  email.textContent = `Email: ${doctor.email}`;

  const availability = document.createElement("p");
  availability.textContent = `Available Times: ${doctor.availableTimes?.join(", ") || "Not available"
    }`;

  infoDiv.appendChild(name);
  infoDiv.appendChild(specialty);
  infoDiv.appendChild(email);
  infoDiv.appendChild(availability);

  // Buttons
  const actionsDiv = document.createElement("div");
  actionsDiv.classList.add("card-actions");


  // Admin can delete a doctor
  if (role === "admin") {

    const deleteBtn = document.createElement("button");
    deleteBtn.textContent = "Delete";
    deleteBtn.classList.add("deleteBtn");

    deleteBtn.addEventListener("click", async () => {

      const confirmDelete = confirm(
        `Are you sure you want to delete ${doctor.name}?`
      );

      if (!confirmDelete) return;

      const token = localStorage.getItem("token");

      if (!token) {
        alert("Please login again.");
        localStorage.removeItem("userRole");
        localStorage.removeItem("token");
        window.location.href = "/";
        return;
      }

      try {
        deleteBtn.disabled = true;

        const result = await deleteDoctor(doctor.id, token);

        if (result.success) {
          card.remove();
          alert(result.message || "Doctor deleted successfully.");
        } else {
          alert(result.message || "Unable to delete doctor.");
          deleteBtn.disabled = false;
        }

      } catch (error) {
        console.error(error);
        alert("Something went wrong.");
        deleteBtn.disabled = false;
      }
    });

    actionsDiv.appendChild(deleteBtn);
  }


  // Patient needs to login before booking
  else if (role === "patient") {

    const bookBtn = document.createElement("button");
    bookBtn.textContent = "Book Now";
    bookBtn.classList.add("bookBtn");

    bookBtn.addEventListener("click", () => {
      alert("Please login before booking an appointment.");
    });

    actionsDiv.appendChild(bookBtn);
  }


  // Logged-in patient can book an appointment
  else if (role === "loggedPatient") {

    const bookBtn = document.createElement("button");
    bookBtn.textContent = "Book Now";
    bookBtn.classList.add("bookBtn");

    bookBtn.addEventListener("click", async (e) => {

      const token = localStorage.getItem("token");

      if (!token) {
        alert("Session expired. Please login again.");

        localStorage.removeItem("token");
        localStorage.removeItem("userRole");

        window.location.href = "/";
        return;
      }

      try {
        bookBtn.disabled = true;

        const patientData = await getPatientData(token);

        if (!patientData) {
          alert("Unable to get patient details.");
          return;
        }

        showBookingOverlay(e, doctor, patientData);

      } catch (error) {
        console.error(error);
        alert("Unable to open booking form.");

      } finally {
        bookBtn.disabled = false;
      }
    });

    actionsDiv.appendChild(bookBtn);
  }


  // Add everything to the card
  card.appendChild(infoDiv);
  card.appendChild(actionsDiv);

  return card;
}

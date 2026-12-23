
import { getAllAppointments } from "./services/appointmentRecordService.js";
import { createPatientRow } from "./components/patientRows.js";

// Get today's date
function getTodayDate() {
  const today = new Date();

  const year = today.getFullYear();
  const month = String(today.getMonth() + 1).padStart(2, "0");
  const day = String(today.getDate()).padStart(2, "0");

  return `${year}-${month}-${day}`;
}

const tableBody = document.getElementById("patientTableBody");
const searchBar = document.getElementById("searchBar");
const todayButton = document.getElementById("todayButton");
const datePicker = document.getElementById("datePicker");

let selectedDate = getTodayDate();
let patientName = "null";

const token = localStorage.getItem("token");


// Show a message in the table
function showMessage(message) {
  tableBody.innerHTML = `
        <tr>
            <td colspan="5" class="noPatientRecord">
                ${message}
            </td>
        </tr>
    `;
}


async function loadAppointments() {

  if (!tableBody) return;

  tableBody.innerHTML = "";

  try {
    const result = await getAllAppointments(
      selectedDate,
      patientName,
      token
    );

    const appointments = Array.isArray(result)
      ? result
      : result?.appointments || [];

    if (appointments.length === 0) {
      showMessage(`No appointments found for ${selectedDate}.`);
      return;
    }

    appointments.forEach(appointment => {

      // Extract patient details
      const patient = {
        id: appointment.patient.id,
        name: appointment.patient.name,
        phone: appointment.patient.phone,
        email: appointment.patient.email
      };

      // Extract doctor ID
      const doctorId = appointment.doctor.id;

      // Create patient row
      const row = createPatientRow(
        patient,
        appointment.id,
        doctorId
      );

      tableBody.appendChild(row);
    });

  } catch (error) {
    console.error("Error loading appointments:", error);
    showMessage("Error loading appointments. Try again later.");
  }
}

// Search patients by name
if (searchBar) {
  searchBar.addEventListener("input", () => {

    patientName = searchBar.value.trim() || "null";

    loadAppointments();
  });
}


// Show today's appointments
if (todayButton) {
  todayButton.addEventListener("click", () => {

    selectedDate = getTodayDate();

    if (datePicker) {
      datePicker.value = selectedDate;
    }

    loadAppointments();
  });
}


// Filter appointments by selected date
if (datePicker) {
  datePicker.addEventListener("change", () => {

    selectedDate = datePicker.value || getTodayDate();

    loadAppointments();
  });
}


// Load today's appointments when page opens
document.addEventListener("DOMContentLoaded", () => {

  if (typeof window.renderContent === "function") {
    window.renderContent();
  }

  if (!token) {
    showMessage("Please log in again.");
    return;
  }

  if (datePicker) {
    datePicker.value = selectedDate;
  }

  loadAppointments();
});

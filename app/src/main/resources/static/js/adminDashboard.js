
import { openModal } from "./components/modals.js";
import { createDoctorCard } from "./components/doctorCard.js";
import {
  getDoctors,
  filterDoctors,
  saveDoctor
} from "./services/doctorServices.js";


// Open Add Doctor modal
document.addEventListener("DOMContentLoaded", () => {

  const addDocBtn = document.getElementById("addDocBtn");

  if (addDocBtn) {
    addDocBtn.addEventListener("click", () => {
      openModal("addDoctor");
    });
  }

  // Load doctors when page opens
  loadDoctorCards();

  // Search doctors
  const searchBar = document.getElementById("searchBar");

  if (searchBar) {
    searchBar.addEventListener("input", filterDoctorsOnChange);
  }

  // Filter by availability time
  const filterTime = document.getElementById("filterTime");

  if (filterTime) {
    filterTime.addEventListener("change", filterDoctorsOnChange);
  }

  // Filter by specialty
  const filterSpecialty = document.getElementById("filterSpecialty");

  if (filterSpecialty) {
    filterSpecialty.addEventListener("change", filterDoctorsOnChange);
  }

});


// Get and display all doctors
async function loadDoctorCards() {

  try {
    const doctors = await getDoctors();
    renderDoctorCards(doctors);

  } catch (error) {
    console.error("Error loading doctors:", error);
  }
}


// Display doctor cards
function renderDoctorCards(doctors) {

  const content = document.getElementById("content");

  if (!content) return;

  content.innerHTML = "";

  if (!doctors || doctors.length === 0) {
    content.textContent = "No doctors found with the given filters.";
    return;
  }

  doctors.forEach(doctor => {
    const card = createDoctorCard(doctor);
    content.appendChild(card);
  });
}


// Filter doctors
async function filterDoctorsOnChange() {

  const name = document.getElementById("searchBar").value.trim() || null;
  const time = document.getElementById("filterTime").value || null;
  const specialty = document.getElementById("filterSpecialty").value || null;

  try {
    const result = await filterDoctors(name, time, specialty);

    renderDoctorCards(result.doctors || []);

  } catch (error) {
    console.error("Error filtering doctors:", error);
    alert("Unable to filter doctors. Please try again.");
  }
}


// Add a new doctor
async function adminAddDoctor() {

  const name = document.getElementById("doctorName").value.trim();
  const specialty = document.getElementById("specialization").value;
  const email = document.getElementById("doctorEmail").value.trim();
  const password = document.getElementById("doctorPassword").value;
  const phone = document.getElementById("doctorPhone").value.trim();

  // Get selected availability times
  const availableTimes = Array.from(
    document.querySelectorAll('input[name="availability"]:checked')
  ).map(input => input.value);

  const token = localStorage.getItem("token");

  if (!token) {
    alert("Please login again.");
    localStorage.removeItem("userRole");
    window.location.href = "/";
    return;
  }

  // Check required fields
  if (!name || !specialty || !email || !password || !phone) {
    alert("Please fill all required fields.");
    return;
  }

  const doctor = {
    name,
    specialty,
    email,
    password,
    phone,
    availableTimes
  };

  try {
    const result = await saveDoctor(doctor, token);

    if (result.success) {
      alert(result.message || "Doctor added successfully.");

      document.getElementById("modal").style.display = "none";

      window.location.reload();

    } else {
      alert(result.message || "Unable to add doctor.");
    }

  } catch (error) {
    console.error("Error adding doctor:", error);
    alert("Something went wrong. Please try again.");
  }
}


// Make this function available to modals.js
window.adminAddDoctor = adminAddDoctor;

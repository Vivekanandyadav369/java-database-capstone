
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

    const content = document.getElementById("content");
    if (content) {
      content.textContent = "Unable to load doctors. Please try again.";
    }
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

  // Get doctor details from the form
  const name = document.getElementById("doctorName").value.trim();
  const specialty = document.getElementById("specialization").value;
  const email = document.getElementById("doctorEmail").value.trim();
  const password = document.getElementById("doctorPassword").value;
  const phone = document.getElementById("doctorPhone").value.trim();

  // Get selected availability times
  const availableTimes = Array.from(
    document.querySelectorAll('input[name="availability"]:checked')
  ).map(input => input.value);

  // Get Admin authentication token
  const token = localStorage.getItem("token");

  // Validate Admin token
  if (!token) {
    alert("Please login again.");
    localStorage.removeItem("userRole");
    localStorage.removeItem("token");
    window.location.href = "/";
    return;
  }

  // Validate required fields
  if (!name || !specialty || !email || !password || !phone) {
    alert("Please fill all required fields.");
    return;
  }

  // Validate availability
  if (availableTimes.length === 0) {
    alert("Please select at least one availability time.");
    return;
  }

  // Prepare doctor object
  const doctor = {
    name,
    specialty,
    email,
    password,
    phone,
    availableTimes
  };

  try {
    // Send doctor details to backend
    const result = await saveDoctor(doctor, token);

    if (result.success) {

      alert(result.message || "Doctor added successfully.");

      // Close Add Doctor modal
      document.getElementById("modal").style.display = "none";

      // Refresh doctor list
      await loadDoctorCards();

    } else {
      alert(result.message || "Unable to add doctor.");
    }

  } catch (error) {
    console.error("Error adding doctor:", error);
    alert(`Something went wrong: ${error.message}`);
  }
}


// Make function accessible globally for modals.js
window.adminAddDoctor = adminAddDoctor;
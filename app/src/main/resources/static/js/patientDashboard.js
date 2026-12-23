// patientDashboard.js

import { getDoctors, filterDoctors } from "./services/doctorServices.js";
import { openModal } from "./components/modals.js";
import { createDoctorCard } from "./components/doctorCard.js";
import {
  patientSignup,
  patientLogin
} from "./services/patientServices.js";


// Initialize the patient dashboard
document.addEventListener("DOMContentLoaded", () => {

  loadDoctorCards();

  // Open Signup Modal
  const signupBtn = document.getElementById("patientSignup");

  if (signupBtn) {
    signupBtn.addEventListener("click", () => {
      openModal("patientSignup");
    });
  }

  // Open Login Modal
  const loginBtn = document.getElementById("patientLogin");

  if (loginBtn) {
    loginBtn.addEventListener("click", () => {
      openModal("patientLogin");
    });
  }

  // Search and Filter Events
  document.getElementById("searchBar")
    ?.addEventListener("input", filterDoctorsOnChange);

  document.getElementById("filterTime")
    ?.addEventListener("change", filterDoctorsOnChange);

  document.getElementById("filterSpecialty")
    ?.addEventListener("change", filterDoctorsOnChange);

});


// Load All Doctors
async function loadDoctorCards() {
  const contentDiv = document.getElementById("content");

  try {
    contentDiv.textContent = "Loading doctors...";

    const doctors = await getDoctors();

    renderDoctorCards(doctors);

  } catch (error) {
    console.error("Failed to load doctors:", error);
    contentDiv.textContent = "Unable to load doctors.";
  }
}


// Filter Doctors
async function filterDoctorsOnChange() {

  const searchBar = document.getElementById("searchBar").value.trim();
  const filterTime = document.getElementById("filterTime").value;
  const filterSpecialty = document.getElementById("filterSpecialty").value;

  const name = searchBar || null;
  const time = filterTime || null;
  const specialty = filterSpecialty || null;

  try {
    const response = await filterDoctors(name, time, specialty);

    // Support either an array or an object containing doctors
    const doctors = Array.isArray(response)
      ? response
      : response?.doctors || [];

    renderDoctorCards(doctors);

  } catch (error) {
    console.error("Failed to filter doctors:", error);

    document.getElementById("content").textContent =
      "Unable to filter doctors. Please try again.";
  }
}


// Render Doctor Cards
function renderDoctorCards(doctors) {
  const contentDiv = document.getElementById("content");

  contentDiv.innerHTML = "";

  if (!doctors || doctors.length === 0) {
    contentDiv.textContent = "No doctors found with the given filters.";
    return;
  }

  doctors.forEach(doctor => {
    contentDiv.appendChild(createDoctorCard(doctor));
  });
}


// Patient Signup
window.signupPatient = async function () {

  try {
    const name = document.getElementById("name").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const phone = document.getElementById("phone").value.trim();
    const address = document.getElementById("address").value.trim();

    const data = {
      name,
      email,
      password,
      phone,
      address
    };

    const result = await patientSignup(data);

    if (result.success) {
      alert(result.message);

      document.getElementById("modal").style.display = "none";

      window.location.reload();

    } else {
      alert(result.message);
    }

  } catch (error) {
    console.error("Signup failed:", error);
    alert(`❌ Signup failed: ${error.message}`);
  }
};


// Patient Login
window.loginPatient = async function () {

  try {
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;

    const data = {
      email,
      password
    };

    const response = await patientLogin(data);
    const result = await response.json();

    if (response.ok && result.token) {

      // Store token before redirecting
      localStorage.setItem("token", result.token);

      // Save role and redirect
      window.selectRole("loggedPatient");

    } else {
      alert("❌ Invalid credentials!");
    }

  } catch (error) {
    console.error("Login failed:", error);
    alert(`❌ Failed to login: ${error.message}`);
  }
};
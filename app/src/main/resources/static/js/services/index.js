
import { openModal } from "../components/modals.js";
import { API_BASE_URL } from "../config/config.js";

const ADMIN_API = API_BASE_URL + "/admin";
const DOCTOR_API = API_BASE_URL + "/doctor/login";


// Open login modals
window.onload = function () {

  const adminLogin = document.getElementById("adminLogin")
    || document.getElementById("adminBtn");

  const doctorLogin = document.getElementById("doctorLogin")
    || document.getElementById("doctorBtn");

  const patientBtn = document.getElementById("patientBtn");

  if (adminLogin) {
    adminLogin.addEventListener("click", () => {
      openModal("adminLogin");
    });
  }

  if (doctorLogin) {
    doctorLogin.addEventListener("click", () => {
      openModal("doctorLogin");
    });
  }

  if (patientBtn) {
    patientBtn.addEventListener("click", () => {
      window.selectRole("patient");
    });
  }
};


// Admin login
window.adminLoginHandler = async function () {

  const username = document.getElementById("username").value;
  const password = document.getElementById("password").value;

  const admin = {
    username: username,
    password: password
  };

  try {
    const response = await fetch(ADMIN_API, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(admin)
    });

    const data = await response.json();

    if (response.ok && data.token) {

      localStorage.setItem("token", data.token);
      window.selectRole("admin");

    } else {
      alert(data.message || "Invalid admin credentials.");
    }

  } catch (error) {
    console.error("Admin login error:", error);
    alert("Something went wrong. Please try again.");
  }
};


// Doctor login
window.doctorLoginHandler = async function () {

  const email = document.getElementById("email").value;
  const password = document.getElementById("password").value;

  const doctor = {
    email: email,
    password: password
  };

  try {
    const response = await fetch(DOCTOR_API, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(doctor)
    });

    const data = await response.json();

    if (response.ok && data.token) {

      localStorage.setItem("token", data.token);
      window.selectRole("doctor");

    } else {
      alert(data.message || "Invalid doctor credentials.");
    }

  } catch (error) {
    console.error("Doctor login error:", error);
    alert("Something went wrong. Please try again.");
  }
};

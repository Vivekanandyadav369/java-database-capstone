// render.js

function selectRole(role) {
  setRole(role);

  const token = localStorage.getItem("token");

  if (role === "admin") {
    if (token) {
      window.location.href = `/adminDashboard/${token}`;
    } else {
      alert("Please login as Admin.");
    }
  }

  else if (role === "doctor") {
    if (token) {
      window.location.href = `/doctorDashboard/${token}`;
    } else {
      alert("Please login as Doctor.");
    }
  }

  else if (role === "patient") {
    window.location.href = "/pages/patientDashboard.html";
  }

  else if (role === "loggedPatient") {
    if (token) {
      window.location.href = "/pages/loggedPatientDashboard.html";
    } else {
      window.location.href = "/";
    }
  }
}


function renderContent() {
  const role = getRole();

  if (!role) {
    window.location.href = "/";
    return;
  }
}
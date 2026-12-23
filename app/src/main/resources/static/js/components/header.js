
// Show header based on user role
function renderHeader() {

  const headerDiv = document.getElementById("header");

  if (!headerDiv) return;

  // Homepage
  if (window.location.pathname === "/") {

    localStorage.removeItem("userRole");
    localStorage.removeItem("token");

    headerDiv.innerHTML = `
            <header class="header">
                <div class="logo-section">
                    <img src="/assets/images/logo/logo.png"
                         alt="Hospital CMS Logo"
                         class="logo-img">
                    <span class="logo-title">Hospital CMS</span>
                </div>
            </header>
        `;

    return;
  }

  const role = localStorage.getItem("userRole");
  const token = localStorage.getItem("token");

  // Check login session
  if (
    (role === "admin" || role === "doctor" || role === "loggedPatient")
    && !token
  ) {
    localStorage.removeItem("userRole");
    localStorage.removeItem("token");

    alert("Session expired or invalid login. Please log in again.");
    window.location.href = "/";
    return;
  }

  let headerContent = `
        <header class="header">

            <div class="logo-section">
                <img src="/assets/images/logo/logo.png"
                     alt="Hospital CMS Logo"
                     class="logo-img">
                <span class="logo-title">Hospital CMS</span>
            </div>

            <nav class="header-nav">
    `;

  // Admin header
  if (role === "admin") {
    headerContent += `
            <button type="button" id="addDocBtn" class="adminBtn">
                Add Doctor
            </button>

            <a href="#" id="logoutBtn">Logout</a>
        `;
  }

  // Doctor header
  else if (role === "doctor") {
    headerContent += `
            <button type="button" id="doctorHomeBtn" class="adminBtn">
                Home
            </button>

            <a href="#" id="logoutBtn">Logout</a>
        `;
  }

  // Patient header
  else if (role === "patient") {
    headerContent += `
            <button type="button" id="patientLogin" class="adminBtn">
                Login
            </button>

            <button type="button" id="patientSignup" class="adminBtn">
                Sign Up
            </button>
        `;
  }

  // Logged-in patient header
  else if (role === "loggedPatient") {
    headerContent += `
            <button type="button" id="patientHomeBtn" class="adminBtn">
                Home
            </button>

            <button type="button" id="patientAppointments" class="adminBtn">
                Appointments
            </button>

            <a href="#" id="logoutPatientBtn">Logout</a>
        `;
  }

  headerContent += `
            </nav>
        </header>
    `;

  headerDiv.innerHTML = headerContent;

  attachHeaderButtonListeners();
}


// Add click events to header buttons
function attachHeaderButtonListeners() {

  // Add Doctor
  const addDocBtn = document.getElementById("addDocBtn");

  if (addDocBtn) {
    addDocBtn.addEventListener("click", () => {
      if (window.openModal) {
        window.openModal("addDoctor");
      }
    });
  }

  // Doctor Home
  const doctorHomeBtn = document.getElementById("doctorHomeBtn");

  if (doctorHomeBtn) {
    doctorHomeBtn.addEventListener("click", () => {
      window.selectRole("doctor");
    });
  }

  // Patient Login
  const patientLogin = document.getElementById("patientLogin");

  if (patientLogin) {
    patientLogin.addEventListener("click", () => {
      window.openModal("patientLogin");
    });
  }

  // Patient Signup
  const patientSignup = document.getElementById("patientSignup");

  if (patientSignup) {
    patientSignup.addEventListener("click", () => {
      window.openModal("patientSignup");
    });
  }

  // Patient Home
  const patientHomeBtn = document.getElementById("patientHomeBtn");

  if (patientHomeBtn) {
    patientHomeBtn.addEventListener("click", () => {
      window.location.href = "/pages/loggedPatientDashboard.html";
    });
  }

  // Patient Appointments
  const patientAppointments = document.getElementById("patientAppointments");

  if (patientAppointments) {
    patientAppointments.addEventListener("click", () => {
      window.location.href = "/pages/patientAppointments.html";
    });
  }

  // Logout
  const logoutBtn = document.getElementById("logoutBtn");

  if (logoutBtn) {
    logoutBtn.addEventListener("click", (event) => {
      event.preventDefault();
      logout();
    });
  }

  // Patient Logout
  const logoutPatientBtn = document.getElementById("logoutPatientBtn");

  if (logoutPatientBtn) {
    logoutPatientBtn.addEventListener("click", (event) => {
      event.preventDefault();
      logoutPatient();
    });
  }
}


// Logout admin and doctor
function logout() {

  localStorage.removeItem("token");
  localStorage.removeItem("userRole");

  window.location.href = "/";
}


// Logout patient
function logoutPatient() {

  localStorage.removeItem("token");
  localStorage.setItem("userRole", "patient");

  window.location.href = "/pages/patientDashboard.html";
}


// Make functions available to other files
window.renderHeader = renderHeader;
window.logout = logout;
window.logoutPatient = logoutPatient;

renderHeader();

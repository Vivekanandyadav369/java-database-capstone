
import {
  patientSignup,
  patientLogin
} from "../services/patientServices.js";


// Open modal
export function openModal(type) {

  let modalContent = "";

  if (type === "addDoctor") {

    modalContent = `
            <h2>Add Doctor</h2>

            <input type="text" id="doctorName"
                   placeholder="Doctor Name" class="input-field">

            <select id="specialization"
                    class="input-field select-dropdown">

                <option value="">Specialization</option>
                <option value="Cardiologist">Cardiologist</option>
                <option value="Dermatologist">Dermatologist</option>
                <option value="Neurologist">Neurologist</option>
                <option value="Pediatrician">Pediatrician</option>
                <option value="Orthopedist">Orthopedic</option>
                <option value="Gynecologist">Gynecologist</option>
                <option value="Psychiatrist">Psychiatrist</option>
                <option value="Dentist">Dentist</option>
                <option value="Ophthalmologist">Ophthalmologist</option>
                <option value="ENT">ENT Specialist</option>
                <option value="Urologist">Urologist</option>
                <option value="Oncologist">Oncologist</option>
                <option value="Gastroenterologist">Gastroenterologist</option>
                <option value="General Physician">General Physician</option>

            </select>

            <input type="email" id="doctorEmail"
                   placeholder="Email" class="input-field">

            <input type="password" id="doctorPassword"
                   placeholder="Password" class="input-field">

            <input type="text" id="doctorPhone"
                   placeholder="Mobile No." class="input-field">

            <div class="availability-container">

                <label class="availabilityLabel">
                    Select Availability:
                </label>

                <div class="checkbox-group">
                    <label>
                        <input type="checkbox" name="availability"
                               value="09:00-10:00">
                        9:00 AM - 10:00 AM
                    </label>

                    <label>
                        <input type="checkbox" name="availability"
                               value="10:00-11:00">
                        10:00 AM - 11:00 AM
                    </label>

                    <label>
                        <input type="checkbox" name="availability"
                               value="11:00-12:00">
                        11:00 AM - 12:00 PM
                    </label>

                    <label>
                        <input type="checkbox" name="availability"
                               value="12:00-13:00">
                        12:00 PM - 1:00 PM
                    </label>
                </div>

            </div>

            <button type="button" class="dashboard-btn"
                    id="saveDoctorBtn">
                Save
            </button>
        `;

  } else if (type === "patientLogin") {

    modalContent = `
            <h2>Patient Login</h2>

            <input type="email" id="email"
                   placeholder="Email" class="input-field">

            <input type="password" id="password"
                   placeholder="Password" class="input-field">

            <button type="button" class="dashboard-btn"
                    id="loginBtn">
                Login
            </button>
        `;

  } else if (type === "patientSignup") {

    modalContent = `
            <h2>Patient Signup</h2>

            <input type="text" id="name"
                   placeholder="Name" class="input-field">

            <input type="email" id="email"
                   placeholder="Email" class="input-field">

            <input type="password" id="password"
                   placeholder="Password" class="input-field">

            <input type="text" id="phone"
                   placeholder="Phone" class="input-field">

            <input type="text" id="address"
                   placeholder="Address" class="input-field">

            <button type="button" class="dashboard-btn"
                    id="signupBtn">
                Signup
            </button>
        `;

  } else if (type === "adminLogin") {

    modalContent = `
            <h2>Admin Login</h2>

            <input type="text" id="username"
                   placeholder="Username" class="input-field">

            <input type="password" id="password"
                   placeholder="Password" class="input-field">

            <button type="button" class="dashboard-btn"
                    id="adminLoginBtn">
                Login
            </button>
        `;

  } else if (type === "doctorLogin") {

    modalContent = `
            <h2>Doctor Login</h2>

            <input type="email" id="email"
                   placeholder="Email" class="input-field">

            <input type="password" id="password"
                   placeholder="Password" class="input-field">

            <button type="button" class="dashboard-btn"
                    id="doctorLoginBtn">
                Login
            </button>
        `;

  } else {
    return;
  }


  // Show modal content
  const modal = document.getElementById("modal");
  const modalBody = document.getElementById("modal-body");
  const closeBtn = document.getElementById("closeModal");

  if (!modal || !modalBody) return;

  modalBody.innerHTML = modalContent;

  modal.classList.add("active");
  modal.setAttribute("aria-hidden", "false");


  // Close modal
  if (closeBtn) {
    closeBtn.onclick = closeModal;
  }

  modal.onclick = (event) => {
    if (event.target === modal) {
      closeModal();
    }
  };


  // Add event listeners to buttons
  if (type === "addDoctor") {

    document.getElementById("saveDoctorBtn")
      .addEventListener("click", () => {
        if (window.adminAddDoctor) {
          window.adminAddDoctor();
        }
      });

  } else if (type === "patientLogin") {

    document.getElementById("loginBtn")
      .addEventListener("click", loginPatient);

  } else if (type === "patientSignup") {

    document.getElementById("signupBtn")
      .addEventListener("click", signupPatient);

  } else if (type === "adminLogin") {

    document.getElementById("adminLoginBtn")
      .addEventListener("click", () => {
        if (window.adminLoginHandler) {
          window.adminLoginHandler();
        }
      });

  } else if (type === "doctorLogin") {

    document.getElementById("doctorLoginBtn")
      .addEventListener("click", () => {
        if (window.doctorLoginHandler) {
          window.doctorLoginHandler();
        }
      });
  }
}


// Close modal
function closeModal() {

  const modal = document.getElementById("modal");

  if (modal) {
    modal.classList.remove("active");
    modal.setAttribute("aria-hidden", "true");
  }
}


// Patient login
async function loginPatient() {

  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value;

  if (!email || !password) {
    alert("Please enter email and password.");
    return;
  }

  try {
    const response = await patientLogin({ email, password });
    const data = await response.json();

    if (response.ok && data.token) {

      localStorage.setItem("token", data.token);
      localStorage.setItem("userRole", "loggedPatient");

      window.location.href = "/pages/loggedPatientDashboard.html";

    } else {
      alert(data.message || "Invalid patient credentials.");
    }

  } catch (error) {
    console.error("Patient login error:", error);
    alert("Something went wrong. Please try again.");
  }
}


// Patient signup
async function signupPatient() {

  const name = document.getElementById("name").value.trim();
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value;
  const phone = document.getElementById("phone").value.trim();
  const address = document.getElementById("address").value.trim();

  if (!name || !email || !password || !phone || !address) {
    alert("Please fill all fields.");
    return;
  }

  try {
    const result = await patientSignup({
      name,
      email,
      password,
      phone,
      address
    });

    if (result.success) {
      alert(result.message || "Signup successful. Please login.");
      openModal("patientLogin");
    } else {
      alert(result.message || "Signup failed.");
    }

  } catch (error) {
    console.error("Patient signup error:", error);
    alert("Something went wrong. Please try again.");
  }
}


// Make functions available to other scripts
window.openModal = openModal;
window.closeModal = closeModal;

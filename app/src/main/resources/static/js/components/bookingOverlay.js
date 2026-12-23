import { bookAppointment } from "../services/appointmentRecordService.js";

export function showBookingOverlay(e, doctor, patient) {
  const ripple = document.createElement("div");
  ripple.classList.add("ripple-overlay");
  ripple.style.left = `${e.clientX}px`;
  ripple.style.top = `${e.clientY}px`;
  document.body.appendChild(ripple);

  const modalApp = document.createElement("div");
  modalApp.classList.add("modalApp");

  modalApp.innerHTML = `
        <h2>Book Appointment</h2>
        <input class="input-field" value="${patient.name}" disabled />
        <input class="input-field" value="${doctor.name}" disabled />
        <input class="input-field" value="${doctor.specialty}" disabled />
        <input class="input-field" value="${doctor.email}" disabled />
        <input class="input-field" type="date" id="appointment-date" />
        <select class="input-field" id="appointment-time">
            <option value="">Select time</option>
            ${doctor.availableTimes.map(t => `<option value="${t}">${t}</option>`).join("")}
        </select>
        <button class="confirm-booking">Confirm Booking</button>
    `;

  document.body.appendChild(modalApp);

  const dateInput = modalApp.querySelector("#appointment-date");
  dateInput.min = new Date().toISOString().split("T")[0];

  ripple.classList.add("active");
  modalApp.classList.add("active");

  modalApp.querySelector(".confirm-booking").addEventListener("click", async () => {
    const date = dateInput.value;
    const time = modalApp.querySelector("#appointment-time").value;

    if (!date || !time) {
      alert("Please select date and time.");
      return;
    }

    const token = localStorage.getItem("token");
    const startTime = time.split("-")[0];

    const appointment = {
      doctor: { id: doctor.id },
      patient: { id: patient.id },
      appointmentTime: `${date}T${startTime}:00`,
      status: 0
    };

    try {
      const { success, message } = await bookAppointment(appointment, token);

      if (success) {
        alert("Appointment booked successfully.");
        ripple.remove();
        modalApp.remove();
      } else {
        alert(message || "Unable to book appointment.");
      }
    } catch (error) {
      console.error(error);
      alert("Something went wrong while booking.");
    }
  });
}
import { getDoctors } from "./services/doctorServices.js";
import { createDoctorCard } from "./components/doctorCard.js";

let allDoctors = [];

document.addEventListener("DOMContentLoaded", async () => {

  const searchBar = document.getElementById("searchBar");
  const filterTime = document.getElementById("filterTime");
  const filterSpecialty = document.getElementById("filterSpecialty");

  await loadDoctorCards();

  searchBar.addEventListener("input", filterDoctorsOnChange);
  filterTime.addEventListener("change", filterDoctorsOnChange);
  filterSpecialty.addEventListener("change", filterDoctorsOnChange);
});

async function loadDoctorCards() {
  allDoctors = await getDoctors();
  renderDoctorCards(allDoctors);
}

function filterDoctorsOnChange() {
  const name = document.getElementById("searchBar").value.trim().toLowerCase();
  const time = document.getElementById("filterTime").value;
  const specialty = document.getElementById("filterSpecialty").value.toLowerCase();

  const doctors = allDoctors.map(doctor => {
    const availableTimes = doctor.availableTimes.filter(slot => {
      const hour = parseInt(slot.split("-")[0].split(":")[0]);

      if (time === "AM") return hour < 12;
      if (time === "PM") return hour >= 12;

      return true;
    });

    return { ...doctor, availableTimes };
  }).filter(doctor => {
    const matchesName = doctor.name.toLowerCase().includes(name);

    const matchesSpecialty =
      !specialty || doctor.specialty.toLowerCase() === specialty;

    return matchesName && matchesSpecialty && doctor.availableTimes.length > 0;
  });

  renderDoctorCards(doctors);
}

export function renderDoctorCards(doctors) {
  const contentDiv = document.getElementById("content");

  contentDiv.innerHTML = "";

  if (doctors.length === 0) {
    contentDiv.textContent = "No doctors found.";
    return;
  }

  doctors.forEach(doctor => {
    contentDiv.appendChild(createDoctorCard(doctor));
  });
}
// patientRows.js

export function createPatientRow(patient, appointmentId, doctorId) {

  const tr = document.createElement("tr");

  // Patient ID
  const idCell = document.createElement("td");
  idCell.className = "patient-id";
  idCell.textContent = patient.id ?? "";
  idCell.style.cursor = "pointer";

  // Patient Name
  const nameCell = document.createElement("td");
  nameCell.textContent = patient.name ?? "";

  // Patient Phone
  const phoneCell = document.createElement("td");
  phoneCell.textContent = patient.phone ?? "";

  // Patient Email
  const emailCell = document.createElement("td");
  emailCell.textContent = patient.email ?? "";

  // Prescription Action
  const actionCell = document.createElement("td");

  const prescriptionIcon = document.createElement("img");

  prescriptionIcon.src = "../assets/images/addPrescriptionIcon/addPrescription.png";
  prescriptionIcon.alt = "Add Prescription";
  prescriptionIcon.className = "prescription-btn";
  prescriptionIcon.style.cursor = "pointer";

  // Append cells
  actionCell.appendChild(prescriptionIcon);

  tr.append(
    idCell,
    nameCell,
    phoneCell,
    emailCell,
    actionCell
  );

  // Navigate to Patient Record
  idCell.addEventListener("click", () => {

    const params = new URLSearchParams({
      id: patient.id,
      doctorId: doctorId
    });

    window.location.href = `/pages/patientRecord.html?${params}`;
  });

  // Navigate to Add Prescription
  prescriptionIcon.addEventListener("click", () => {

    const params = new URLSearchParams({
      appointmentId: appointmentId,
      patientName: patient.name
    });

    window.location.href = `/pages/addPrescription.html?${params}`;
  });

  return tr;
}
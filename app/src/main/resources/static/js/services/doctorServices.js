// doctorServices.js

import { API_BASE_URL } from "../config/config.js";

const DOCTOR_API = API_BASE_URL + "/doctor";


// Get all doctors
export async function getDoctors() {
  try {
    const response = await fetch(DOCTOR_API);

    if (!response.ok) {
      throw new Error("Failed to fetch doctors");
    }

    const data = await response.json();

    return data.doctors || [];

  } catch (error) {
    console.error("Error fetching doctors:", error);
    return [];
  }
}


// Delete a doctor
export async function deleteDoctor(id, token) {
  try {
    const response = await fetch(
      `${DOCTOR_API}/${id}/${encodeURIComponent(token)}`,
      {
        method: "DELETE"
      }
    );

    const data = await response.json().catch(() => ({}));

    return {
      success: response.ok,
      message: data.message || "Unable to delete doctor."
    };

  } catch (error) {
    console.error("Error deleting doctor:", error);

    return {
      success: false,
      message: error.message
    };
  }
}


// Save a new doctor
export async function saveDoctor(doctor, token) {
  try {
    const response = await fetch(
      `${DOCTOR_API}/${encodeURIComponent(token)}`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify(doctor)
      }
    );

    const data = await response.json().catch(() => ({}));

    return {
      success: response.ok,
      message: data.message || "Unable to save doctor."
    };

  } catch (error) {
    console.error("Error saving doctor:", error);

    return {
      success: false,
      message: error.message
    };
  }
}


// Filter doctors
export async function filterDoctors(name, time, specialty) {
  try {
    const response = await fetch(
      `${DOCTOR_API}/filter/${encodeURIComponent(name ?? "null")}/${encodeURIComponent(time ?? "null")}/${encodeURIComponent(specialty ?? "null")}`
    );

    if (!response.ok) {
      throw new Error("Failed to filter doctors");
    }

    const data = await response.json();

    return {
      doctors: data.doctors || []
    };

  } catch (error) {
    console.error("Error filtering doctors:", error);

    return {
      doctors: []
    };
  }
}
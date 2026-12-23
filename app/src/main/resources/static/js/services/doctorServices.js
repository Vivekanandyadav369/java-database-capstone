
import { API_BASE_URL } from "../config/config.js";

const DOCTOR_API = API_BASE_URL + "/doctor";


// Get all doctors
export async function getDoctors() {
  try {
    const response = await fetch(DOCTOR_API);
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

    const data = await response.json();

    return {
      success: response.ok,
      message: data.message
    };

  } catch (error) {
    console.error("Error deleting doctor:", error);

    return {
      success: false,
      message: "Something went wrong!"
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

    const data = await response.json();

    return {
      success: response.ok,
      message: data.message
    };

  } catch (error) {
    console.error("Error saving doctor:", error);

    return {
      success: false,
      message: "Something went wrong!"
    };
  }
}


// Filter doctors
export async function filterDoctors(name, time, specialty) {
  try {
    const response = await fetch(
      `${DOCTOR_API}/filter/${encodeURIComponent(name)}/${encodeURIComponent(time)}/${encodeURIComponent(specialty)}`
    );

    if (response.ok) {
      return await response.json();
    }

    console.error("Error filtering doctors:", response.statusText);

    return { doctors: [] };

  } catch (error) {
    console.error("Error filtering doctors:", error);
    alert("Something went wrong!");

    return { doctors: [] };
  }
}

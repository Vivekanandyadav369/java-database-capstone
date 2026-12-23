// patientServices.js

import { API_BASE_URL } from "../config/config.js";

const PATIENT_API = API_BASE_URL + "/patient";


// Patient Signup
export async function patientSignup(data) {
  try {
    const response = await fetch(PATIENT_API, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(data)
    });

    const result = await response.json();

    if (!response.ok) {
      throw new Error(result.message || "Patient registration failed");
    }

    return {
      success: true,
      message: result.message
    };

  } catch (error) {
    console.error("Error :: patientSignup ::", error);

    return {
      success: false,
      message: error.message
    };
  }
}


// Patient Login
export async function patientLogin(data) {
  try {
    return await fetch(`${PATIENT_API}/login`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(data)
    });

  } catch (error) {
    console.error("Error :: patientLogin ::", error);
    throw error;
  }
}


// Fetch Logged-in Patient Details
export async function getPatientData(token) {
  try {
    const response = await fetch(`${PATIENT_API}/${token}`);
    const data = await response.json();

    if (response.ok) {
      return data.patient;
    }

    return null;

  } catch (error) {
    console.error("Error :: getPatientData ::", error);
    return null;
  }
}


// Fetch Patient Appointments
export async function getPatientAppointments(id, token, user) {
  try {
    const response = await fetch(
      `${PATIENT_API}/${id}/${user}/${token}`
    );

    const data = await response.json();

    if (response.ok) {
      return data.appointments;
    }

    return null;

  } catch (error) {
    console.error("Error :: getPatientAppointments ::", error);
    return null;
  }
}


// Filter Patient Appointments
export async function filterAppointments(condition, name, token) {
  try {
    const response = await fetch(
      `${PATIENT_API}/filter/${condition}/${name}/${token}`
    );

    const data = await response.json();

    if (!response.ok) {
      throw new Error(data.message || response.statusText);
    }

    return data;

  } catch (error) {
    console.error("Error :: filterAppointments ::", error);

    return {
      appointments: [],
      message: error.message
    };
  }
}
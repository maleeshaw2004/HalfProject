import api from "../../../lib/api";

// Login user
export const loginUser = async (loginData) => {

    const response = await api.post(
        "/auth/login",
        loginData
    );

    return response.data;
};


// Register user
export const registerUser = async (registerData) => {

    const response = await api.post(
        "/auth/register",
        registerData
    );

    return response.data;
};


// Get available properties
export const getAvailableProperties = async () => {

    const response = await api.get(
        "/public/properties"
    );

    return response.data;
};


// Get units belonging to selected property
export const getPropertyUnits = async (propertyId) => {

    const response = await api.get(
        `/public/properties/${propertyId}/units`
    );

    return response.data;
};


// Register resident
export const registerResident = async (registrationData) => {

    const response = await api.post(
        "/auth/register/resident",
        registrationData
    );

    return response.data;
};
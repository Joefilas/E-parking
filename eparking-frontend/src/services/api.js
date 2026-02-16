import axios from "axios";
//centralized API client file
const API_BASE_URL = "http://localhost:8080"; //8080 is Backend port

const api = axios.create({
    baseURL: API_BASE_URL,
    withCredentials: true,
    headers: {
        "Content-Type": "application/json",
    },
});

api.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 403 || error.response?.status === 401) {
            window.location.href = "/unauthorized";
        }
        return Promise.reject(error);
    }
);

export default api;

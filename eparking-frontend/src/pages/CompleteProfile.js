import React, { useState } from "react";
import api from "../services/api";
import { useNavigate } from "react-router-dom";

const CompleteProfile = () => {
    const [formData, setFormData] = useState({
        phone: "",
        role: "driver",
    });

    const isValidPhoneNumber = (phone) => /^\d{8,15}$/.test(phone); // numbers only, 8-15 digits

    const [error, setError] = useState("");
    const navigate = useNavigate();

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");

        if (!isValidPhoneNumber(formData.phoneNumber)) {
            setError("Phone number must be digits only.");
            return;
        }

        if (!formData.role) {
            setError("Please select a role.");
            return;
        }

        try {
            await api.post("/users/profile", formData);

            // Role-based redirect
            if (formData.role === "DRIVER") {
                navigate("/driver-dashboard");
            } else if (formData.role === "OWNER") {
                navigate("/owner-dashboard");
            } else {
                navigate("/dashboard"); // fallback
            }
        } catch (err) {
            setError(err.response?.data || "Something went wrong. Please try again.");
        }
    };


    return (
        <div className="h-screen flex items-center justify-center bg-gray-100">
            <div className="bg-white p-6 rounded-lg shadow-lg w-96">
                <h2 className="text-2xl font-bold mb-4 text-center">Complete Your Profile</h2>
                {error && <p className="text-red-500 text-sm mb-4">{error}</p>}
                <form onSubmit={handleSubmit}>
                    <label className="block mb-1 font-semibold">Phone Number</label>
                    <input
                        type="tel"
                        name="phoneNumber"
                        placeholder="Phone Number"
                        onChange={handleChange}
                        value={formData.phoneNumber}
                        className="w-full p-2 mb-4 border border-gray-300 rounded"
                        required
                    />

                    <label className="block mb-1 font-semibold">Role</label>
                    <select
                        name="role"
                        onChange={handleChange}
                        value={formData.role}
                        className="w-full p-2 mb-4 border border-gray-300 rounded"
                        required
                    >
                        <option value="">Select Role</option>
                        <option value="DRIVER">Driver</option>
                        <option value="OWNER">Owner</option>
                    </select>

                    <button
                        type="submit"
                        className="w-full bg-blue-600 text-white p-2 rounded hover:bg-blue-700"
                    >
                        Submit
                    </button>
                </form>
            </div>
        </div>
    );
};

export default CompleteProfile;

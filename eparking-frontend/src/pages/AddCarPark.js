import React, { useState, useCallback, useRef } from "react";
import { useNavigate, Navigate } from "react-router-dom";
import { GoogleMap, Marker, Autocomplete, useLoadScript } from "@react-google-maps/api";
import TopNavBar from "../components/TopNavBar";
import axios from "axios";
import useAuth from "../hooks/useAuth";
import {toast} from "react-toastify";
import "react-toastify/dist/ReactToastify.css";

// Google Maps API Key and Libraries
const apiKey = process.env.REACT_APP_GOOGLE_MAPS_API_KEY;
const libraries = ["places"];

const AddCarPark = () => {
    const { isLoaded, loadError } = useLoadScript({ googleMapsApiKey: apiKey, libraries });
    const { user, loading } = useAuth();
    const navigate = useNavigate();

    const [formData, setFormData] = useState({
        name: "",
        addressLine1: "",
        postcode: "",
        area: "",
        totalSlots: "",
        disabledSlots: "",
        latitude: "",
        longitude: "",
        rate: "",
        paypalEmail: ""
    });

    const [mapCentre, setMapCentre] = useState({ lat: 52.6369, lng: -1.1398 });
    const [marker, setMarker] = useState(null);
    const autocompleteRef = useRef(null);

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const handleMapClick = (event) => {
        const lat = event.latLng.lat();
        const lng = event.latLng.lng();
        setFormData({ ...formData, latitude: lat, longitude: lng });
        setMarker({ lat, lng });
    };

    const onPlaceChanged = useCallback(() => {
        if (autocompleteRef.current !== null) {
            const place = autocompleteRef.current.getPlace();
            const location = place.geometry?.location;
            if (location) {
                const lat = location.lat();
                const lng = location.lng();
                setFormData((prev) => ({
                    ...prev,
                    addressLine1: place.formatted_address,
                    latitude: lat,
                    longitude: lng,
                }));
                setMarker({ lat, lng });
                setMapCentre({ lat, lng });
            }
        }
    }, []);

    //Handle authorisation
    if (loading || !isLoaded) return <div>Loading...</div>;
    if (!user || user.role !== "OWNER") return <Navigate to="/unauthorized" />;

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (formData.totalSlots < 0 || formData.disabledSlots < 0) {
            return toast.error("Slot counts cannot be negative.");
        }
        if (formData.disabledSlots > formData.totalSlots) {
            return toast.error("Disabled slots cannot exceed total slots.");
        }
        if (formData.rate < 0) {
            return toast.error("Rate cannot be negative.");
        }
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.paypalEmail)) {
            return toast.error("Please enter a valid PayPal email.");
        }
        if (!formData.name.trim()) {
            return toast.error("Car park name is required.");
        }
        if (!formData.addressLine1.trim()) {
            return toast.error("Address is required.");
        }
        if (!formData.postcode.trim()) {
            return toast.error("Postcode is required.");
        }


        try {
            const response = await axios.post("http://localhost:8080/carparks", formData, {
                withCredentials: true,
            });

            if (response.status === 201) {
                navigate("/owner-dashboard");
                toast.success("Car park added for approval");
            } else {
                console.error("Failed to add car park:", response.data);
                toast.error("Failed to add car park. Please try again.");
            }
        } catch (error) {
            console.error("Error submitting car park data:", error);
            toast.error("Failed to add car park. Please try again.");
        }
    };

    return (
        <div className="min-h-screen bg-gray-100 flex flex-col">
            <TopNavBar
                title="🅿️ eParking - Owner"
                links={[{ label: "Dashboard", path: "/owner-dashboard" }]}
            />

            <div className="w-full px-6 py-6 bg-white">
                <div className="max-w-7xl mx-auto space-y-6">
                    <h2 className="text-2xl font-semibold">Add New Car Park</h2>

                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                        {/* Form Section */}
                        <div className="space-y-4">
                            {[
                                ["Car Park Name", "name"],
                                ["Address Line 1", "addressLine1"],
                                ["Postcode", "postcode"],
                                ["Area", "area"],
                                ["Total Slots", "totalSlots", "number"],
                                ["Disabled Slots", "disabledSlots", "number"],
                                ["Rate per Hour (£)", "rate", "number"],
                                ["PayPal Email", "paypalEmail",   "email"],
                                ["Latitude", "latitude", "text", true],
                                ["Longitude", "longitude", "text", true],
                            ].map(([label, name, type = "text", readOnly = false]) => (
                                <div key={name}>
                                    <label className="block text-sm font-medium text-gray-700">{label}</label>
                                    <input
                                        type={type}
                                        name={name}
                                        value={formData[name]}
                                        onChange={handleChange}
                                        readOnly={readOnly}
                                        className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md"
                                        required={!readOnly}
                                    />
                                </div>
                            ))}
                        </div>

                        {/* Map Section */}
                        <div className="space-y-4">
                            <h3 className="text-lg font-semibold mb-4">Search a Location</h3>

                            <Autocomplete onLoad={(ac) => (autocompleteRef.current = ac)} onPlaceChanged={onPlaceChanged}>
                                <input
                                    type="text"
                                    placeholder="Search address or place"
                                    className="w-full p-2 border border-gray-300 rounded mb-4"
                                />
                            </Autocomplete>

                            <GoogleMap
                                id="map"
                                mapContainerStyle={{ width: "100%", height: "80%" }}
                                center={mapCentre}
                                zoom={14}
                                onClick={handleMapClick}
                            >
                                {marker && <Marker position={marker} />}
                            </GoogleMap>
                        </div>
                    </div>

                    <button
                        type="submit"
                        className="w-full py-2 px-4 bg-blue-600 text-white rounded-md hover:bg-blue-700 mt-6"
                        onClick={handleSubmit}
                    >
                        Submit Car Park
                    </button>
                </div>
            </div>
        </div>
    );
};

export default AddCarPark;

import React, { useState, useEffect } from "react";
import { Navigate } from "react-router-dom";
import TopNavBar from "../components/TopNavBar";
import CarParkCard from "../components/CarParkCard";
import useAuth from "../hooks/useAuth";
import axios from "axios";
import { toast } from "react-toastify";
import { GoogleMap, Marker, useLoadScript } from "@react-google-maps/api";

const apiKey = process.env.REACT_APP_GOOGLE_MAPS_API_KEY;
const libraries = ["places"];

const AdminDashboard = () => {
    const { user, loading } = useAuth();
    const { isLoaded, loadError } = useLoadScript({
        googleMapsApiKey: apiKey,
        libraries,
    });

    const [approvedCarParks, setApprovedCarParks] = useState([]);
    const [selectedCarPark, setSelectedCarPark] = useState(null);
    const [ownersAndDrivers, setOwnersAndDrivers] = useState([]);
    const [searchTerm, setSearchTerm] = useState("");  // For searching owners and drivers

    // Fetching car parks and owners/drivers data
    useEffect(() => {
        const fetchCarParks = async () => {
            try {
                const response = await axios.get("carparks");
                setApprovedCarParks(response.data.filter(park => park.status === "PENDING"));
            } catch (error) {
                toast.error("Error fetching car parks.");
            }
        };

        const fetchOwnersAndDrivers = async () => {
            try {
                const response = await axios.get("/users/with-reports");
                setOwnersAndDrivers(response.data);
            } catch (error) {
                toast.error("Error fetching owners and drivers.");
            }
        };

        fetchCarParks();
        fetchOwnersAndDrivers();
    }, []);

    const handleApprove = async (carParkId) => {
        try {
            const response = await axios.put(`admin/carparks/approve/${carParkId}`);
            toast.success("Car park approved!");
            setApprovedCarParks(approvedCarParks.filter((park) => park.id !== carParkId));
            setSelectedCarPark(null);
        } catch (error) {
            toast.error("Error approving car park.");
        }
    };

    const handleReject = async (carParkId) => {
        try {
            const response = await axios.put(`admin/carparks/reject/${carParkId}`);
            toast.success("Car park rejected!");
            setApprovedCarParks(approvedCarParks.filter((park) => park.id !== carParkId));
            setSelectedCarPark(null);
        } catch (error) {
            toast.error("Error rejecting car park.");
        }
    };

    const handleSearch = (event) => {
        setSearchTerm(event.target.value);
    };

    const filteredOwnersAndDrivers = ownersAndDrivers.filter((user) =>
        user.fullName.toLowerCase().includes(searchTerm.toLowerCase())
    );

    // Early return for loading or unauthorized checks (after hooks)
    if (loading) return <div>Loading...</div>;
    if (!user || user.role !== "ADMIN") return <Navigate to="/unauthorized" />;

    // Handle Google Maps loading state
    if (loadError) return <div>Error loading maps</div>;
    if (!isLoaded) return <div>Loading Maps...</div>;

    return (
        <div className="min-h-screen bg-gray-100 flex flex-col">
            {/* Top Banner */}
            <TopNavBar
                title="🅿️ eParking - Admin"
            />

            {/* Main Content */}
            <div className="flex flex-1">
                {/* Section 1: Car Parks Awaiting Approval */}
                <div className="w-[30%] p-4 bg-white shadow overflow-y-auto">
                    <h2 className="text-lg font-semibold mb-4">Car Parks Awaiting Approval</h2>
                    {approvedCarParks.length === 0 ? (
                        <p className="text-gray-500">No car parks awaiting approval.</p>
                    ) : (
                        approvedCarParks.map((park) => (
                            <CarParkCard
                                key={park.id}
                                name={park.name}
                                addressLine1={park.addressLine1}
                                postcode={park.postcode}
                                area={park.area}
                                status={park.status}
                                onClick={() => setSelectedCarPark(park)}
                            />
                        ))
                    )}
                </div>

                {/* Section 2: Car Park Details */}
                <div className="w-[45%] p-4 bg-white shadow ">
                    <h2 className="text-lg font-semibold mb-4">Car Park Details</h2>
                    {selectedCarPark ? (
                        <div className="space-y-2">
                            <p><strong>Name:</strong> {selectedCarPark.name}</p>
                            <p><strong>Address:</strong> {selectedCarPark.addressLine1}</p>
                            <p><strong>Total Slots:</strong> {selectedCarPark.totalSlots}</p>
                            <p><strong>Disabled Slots:</strong> {selectedCarPark.disabledSlots}</p>
                            <p ><strong>Rate: </strong> £{selectedCarPark.rate}</p>
                            <br />
                        </div>
                    ) : (
                        <p className="text-gray-500">Select a car park to see details.</p>
                    )}


                    {/* Google Map with Marker */}
                    {selectedCarPark && (
                        <GoogleMap
                            center={{ lat: selectedCarPark.latitude,
                                lng: selectedCarPark.longitude }}
                            zoom={14}
                            mapContainerStyle={{ width: "100%", height: "300px" }}
                        >
                            <Marker
                                position={{
                                    lat: selectedCarPark.latitude,
                                    lng: selectedCarPark.longitude }} />
                        </GoogleMap>
                    )}


                    {/* Approve and Reject buttons */}
                    {selectedCarPark && (
                        <div className="mt-4 space-x-4">
                            <button
                                onClick={() => handleApprove(selectedCarPark.id)}
                                className="bg-green-500 text-white p-2 rounded"
                            >
                                Approve
                            </button>
                            <button
                                onClick={() => handleReject(selectedCarPark.id)}
                                className="bg-red-500 text-white p-2 rounded"
                            >
                                Reject
                            </button>
                        </div>
                    )}
                </div>


                {/* Section 3: Owner/Driver Management */}
                <div className="w-[25%] p-4 bg-white shadow rounded-r-md">
                    <h2 className="text-lg font-semibold mb-4">Manage Owners & Drivers</h2>
                    <input
                        type="text"
                        placeholder="Search for Owners or Drivers"
                        value={searchTerm}
                        onChange={handleSearch}
                        className="w-full p-2 border border-gray-300 rounded mb-4"
                    />
                    <div className="space-y-4">
                        {filteredOwnersAndDrivers.map((user) => (
                            <div key={user.id} className="p-3 bg-gray-50 border rounded mb-2">
                                <p className="font-semibold">{user.fullName}</p>
                                <p className="text-sm">{user.email}</p>
                                <p className="text-sm">Reports: {user.reportsCount}</p>
                            </div>
                        ))}
                    </div>
                </div>
            </div>
        </div>
    );
};

export default AdminDashboard;

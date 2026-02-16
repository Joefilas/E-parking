import React, { useEffect, useState } from "react";
import TopNavBar from "../components/TopNavBar";
import {
    GoogleMap,
    useLoadScript,
    Autocomplete,
    Marker,
} from "@react-google-maps/api";
import CarParkCard from "../components/CarParkCard";
import useAuth from "../hooks/useAuth";
import {Navigate} from "react-router-dom";
import { toast } from "react-toastify";
import axios from "axios";
import { PayPalScriptProvider, PayPalButtons } from "@paypal/react-paypal-js";
import "react-datepicker/dist/react-datepicker.css";
import ReservationDateTimePicker from "../components/ReservationDateTimePicker";
import Modal from '../components/Modal';
import AddVehicle from "../components/AddVehicle";

import Carousel from "../components/Carousel"
import ReservationPanel from "../components/panels/ReservationPanel";
import VehiclesPanel from "../components/panels/VehiclesPanel";
import TipsPanel from "../components/panels/TipsPanel";
import RecommendationModal from "../components/RecommendationModal";



const mapsApiKey = process.env.REACT_APP_GOOGLE_MAPS_API_KEY;
const libraries = ["places"];

const paypalClientId = process.env.REACT_APP_PAYPAL_CLIENT_ID;

// Avoid browser automatic utc conversion
function toLocalDateTimeString(dt) {
    const pad = n => String(n).padStart(2, "0");
    const Y = dt.getFullYear();
    const M = pad(dt.getMonth() + 1);
    const D = pad(dt.getDate());
    const h = pad(dt.getHours());
    const m = pad(dt.getMinutes());
    return `${Y}-${M}-${D}T${h}:${m}`;
}


const Dashboard = () => {
    const { user, loading } = useAuth();
    const { isLoaded, loadError } = useLoadScript({
        googleMapsApiKey: mapsApiKey,
        libraries,
    });

    const [mapCentre, setMapCentre] = useState({ lat: 52.6369, lng: -1.1398 }); // Default map view of Leicester city centre
    const [autocomplete, setAutocomplete] = useState(null);
    const [useGps, setUseGps] = useState(false);
    const [userLocation, setUserLocation] = useState(null);

    const [carParks, setCarParks] = useState([]);
    const [filteredCarParks, setFilteredCarParks] = useState([]);
    const [selectedCarPark, setSelectedCarPark] = useState(null);

    const [isReserving, setIsReserving] = useState(false);
    const [isAddVehOpen, setAddVehOpen] = useState(false);

    const [recMode, setRecMode] = useState(null); // Gps Location or Destination Location
    const [hasSearched, setHasSearched] = useState(false);
    const [searchLocation, setSearchLocation] = useState({ lat: null, lng: null });
    const [isRecOpen, setRecOpen] = useState(false);



    // Reservation form state
    const [hours, setHours] = useState(1);
    const [startDateTime, setStartDateTime] = useState(roundToNextQuarter(new Date()));
    const [vehicles, setVehicles] = useState([]);
    const [vehiclesLoading, setVehiclesLoading] = useState(true);
    const [selectedVehicleId, setSelectedVehicleId] = useState("");
    const [reservations, setReservations] = useState([]);
    const [reservationsLoading, setReservationsLoading] = useState(true);

    useEffect(() => {
        if (useGps && userLocation) {
            setMapCentre(userLocation);
        }
    }, [useGps, userLocation]);

    const isFormValid = () =>
        !!selectedCarPark &&
        !!startDateTime &&
        selectedVehicleId !== "" &&
        +hours >= 1 &&
        +hours <= 12;

    // Round up current time to the next 15‑minute mark
    function roundToNextQuarter(dt) {
        const ms = 1000 * 60 * 15;
        return new Date(Math.ceil(dt.getTime() / ms) * ms);
    }

    const fetchCarParks = async () => {
        try {
            const response = await axios.get("carparks/approved");
            setCarParks(response.data);
            setFilteredCarParks(response.data);
        } catch {
            toast.error("Error fetching car parks.");
        }
    };

    const fetchVehicles = async () => {
        try {
            const { data } = await axios.get("/vehicles");
            setVehicles(data);
        } catch (err) {
            console.error(err);
            toast.error("Failed to load your vehicles");
        } finally {
            setVehiclesLoading(false);
        }
    };

    const fetchReservations = async () => {
        try {
            const { data } = await axios.get("/reservations");
            setReservations(data);
        } catch (err) {
            console.error(err);
            toast.error("Failed to load your reservations");
        } finally {
            setReservationsLoading(false);
        }
    };

    useEffect(() => {
        fetchCarParks();
    }, []);

    useEffect(() => {
        fetchVehicles();
    }, []);

    useEffect(() => {
        fetchReservations();
    }, []);

    const handleNewVehicle = (vehicle) => {
        setVehicles((prev) => [...prev, vehicle]);
        setAddVehOpen(false);
    };

    const handleNewReservation = async (newRes) => {
        setReservations(r => [...r, newRes]);
        await fetchReservations();
    };

    const onPlaceChanged = () => {
        if (!autocomplete) return;
        const place = autocomplete.getPlace();
        const searchLat = place.geometry.location.lat();
        const searchLng = place.geometry.location.lng();

        setSearchLocation({ lat:searchLat, lng:searchLng });
        setHasSearched(true);

        // Use GPS for distance or search result
        let originLat, originLng;
        if (useGps && userLocation) {
            // GPS mode
            originLat = userLocation.lat;
            originLng = userLocation.lng;
            setMapCentre(userLocation);
        } else {
            // Search‑based
            originLat = searchLat;
            originLng = searchLng;
            setMapCentre({ lat: searchLat, lng: searchLng });
        }

        const origin = new window.google.maps.LatLng(originLat, originLng);
        calculateDistances(origin);
    };

    const calculateDistances = (origin) => {
        const service = new window.google.maps.DistanceMatrixService();

        const destinations = carParks.map(
            (park) => new window.google.maps.LatLng(park.latitude, park.longitude)
        );


        service.getDistanceMatrix(
            {
                origins: [origin],
                destinations: destinations,
                travelMode: window.google.maps.TravelMode.DRIVING,
            },
            (response, status) => {
                if (status === "OK") {
                    const results = response.rows[0].elements;

                    const nearbyWithDistance = carParks
                        .map((park, index) => {
                            const result = results[index];

                            if (result.status === "OK") {
                                return {
                                    ...park,
                                    distanceText: result.distance.text,
                                    distanceValue: result.distance.value,
                                };
                            }
                            return null;
                        })
                        .filter((park) => park !== null && park.distanceValue <= 10000)

                    nearbyWithDistance.sort((a, b) => a.distanceValue - b.distanceValue);
                    setFilteredCarParks(nearbyWithDistance);
                } else {
                    console.error("DistanceMatrixService failed:", status);
                }
            }
        );
    };

    const panels = [
        <ReservationPanel
            key="res"
            reservations={reservations}
            loading={reservationsLoading}
        />,
        <VehiclesPanel
            key="veh"
            vehicles={vehicles}
            loading={vehiclesLoading}
        />,
        <TipsPanel key="tips" />
    ];

    //Handle authorisation
    if (loading) return <div>Loading...</div>;
    if (!user || user.role !== "DRIVER") return <Navigate to="/unauthorized" />;

    if (loadError) return <div>Error loading maps</div>;
    if (!isLoaded) return <div>Loading Maps...</div>;


    return (
        <div className="min-h-screen bg-gray-100 flex flex-col">
            {/* Top Banner */}
            <TopNavBar
                title="🅿️ eParking"
            />

            {/* Main Content */}
            <div className="flex flex-1">
                {/* Section 1: Search + Car Park List */}
                <div className="w-[35%] p-4 bg-white shadow">
                    <div className="flex items-center justify-between mb-4">
                        <h2 className="text-lg font-semibold">Search a Location</h2>
                        <label className="inline-flex items-center space-x-2 text-sm">
                            <input
                                type="checkbox"
                                checked={useGps}
                                onChange={() => {
                                    if (!useGps) {
                                        navigator.geolocation.getCurrentPosition(
                                            ({ coords }) => {
                                                const loc = { lat: coords.latitude, lng: coords.longitude };
                                                setUserLocation(loc);
                                                setMapCentre(loc);
                                                setUseGps(true);
                                            },
                                            () => {
                                                toast.error("Location permission denied");
                                                setUseGps(false);
                                            }
                                        );
                                    } else {
                                        setUseGps(false);
                                    }
                                }}
                                className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                            />
                            <span>Use my location</span>
                        </label>
                    </div>

                    <Autocomplete
                        onLoad={(ac) => setAutocomplete(ac)}
                        onPlaceChanged={onPlaceChanged}
                    >
                        <input
                            type="text"
                            placeholder="Search address or place"
                            className="w-full p-2 border border-gray-300 rounded mb-4"
                        />
                    </Autocomplete>

                    <div className="space-y-3 max-h-[400px] overflow-y-auto">
                        {filteredCarParks.map((park) => (
                            <div key={park.id} className="relative">
                            <CarParkCard
                                name={park.name}
                                addressLine1={park.addressLine1}
                                postcode={park.postcode}
                                area={park.area}
                                distance={park.distanceText}
                                rate={park.rate}
                                onClick={()=>{ setSelectedCarPark(park);
                                    setIsReserving(false);
                                    setMapCentre({ lat: park.latitude, lng: park.longitude });
                                }}
                                selected={selectedCarPark?.id === park.id}
                            />
                                <button
                                    className="absolute bottom-3 right-4
                                            bg-blue-600 text-white px-2 py-1 rounded
                                            hover:bg-blue-800
                                            focus:outline-none focus:ring-2 focus:ring-blue-400
                                            transition
                                            "
                                    onClick={()=>{ setSelectedCarPark(park); setIsReserving(true); }}
                                >
                                    Reserve
                                </button>
                            </div>
                        ))}

                    </div>
                    <br/>
                    <div className="flex flex-col space-y-2 mb-4">
                        <button
                            onClick={() => { setRecMode('gps'); setRecOpen(true); }}
                            disabled={!userLocation}
                            className="w-full py-2 bg-blue-600 text-white rounded hover:bg-blue-800 disabled:opacity-50"
                        >
                            Find Car Park Near Me
                        </button>
                        <button
                            onClick={() => { setRecMode('dest'); setRecOpen(true); }}
                            disabled={!hasSearched}
                            className="w-full py-2 bg-green-600 text-white rounded hover:bg-green-800 disabled:opacity-50"
                        >
                            Find Car Park Near Destination
                        </button>
                    </div>

                    <PayPalScriptProvider options={{ "client-id": paypalClientId, currency: "GBP" }}>
                    {isRecOpen && (
                        <Modal isOpen={isRecOpen} onClose={() => setRecOpen(false)}>
                            <RecommendationModal
                                mode={recMode}
                                destLat={recMode === 'gps' ? userLocation.lat : searchLocation.lat}
                                destLng={recMode === 'gps' ? userLocation.lng : searchLocation.lng}
                                vehicles={vehicles}
                                onNewReservation={async newRes => {
                                    setReservations(r => [...r, newRes]);
                                    await fetchReservations();
                                }}
                                onCancel={() => setRecOpen(false)}
                            />
                        </Modal>

                    )}
                    </PayPalScriptProvider>

                    {selectedCarPark && (
                        <div className="mt-4 text-sm text-gray-700">
                            Selected: <strong>{selectedCarPark.name}</strong>
                        </div>
                    )}
                </div>

                {/* Section 2: Map or Reservation Form */}
                <div className="w-[45%] p-4 bg-white shadow">
                    {isReserving && selectedCarPark ? (
                        <form className="space-y-4">
                            <h2 className="text-xl font-semibold">
                                Reservation for: {selectedCarPark.name} (£{selectedCarPark.rate}/hr)
                            </h2>

                            <div>
                                <label className="block text-sm">Length of Stay Hours(1–12):</label>
                                <input
                                    type="number"
                                    min="1"
                                    max="12"
                                    value={hours}
                                    onChange={e => {
                                        const val = e.target.value;

                                        // allow empty string so user can backspace
                                        if (val === "") {
                                            setHours("");
                                            return;
                                        }

                                        // strip non‑digits
                                        const num = parseInt(val.replace(/\D/g, ""), 10);
                                        if (isNaN(num)) return;

                                        // clamp
                                        const clamped = Math.min(12, Math.max(1, num));
                                        setHours(clamped.toString());
                                    }}
                                    onBlur={() => {
                                        // if user leaves it blank, reset to minimum
                                        if (hours === "") {
                                            setHours("1");
                                        }
                                    }}
                                    className="w-24 p-2 border rounded"
                                />
                            </div>

                            <div className="mb-4">
                                <label className="block text-sm font-medium mb-1">Start Date & Time:</label>
                                <ReservationDateTimePicker
                                    value={startDateTime}
                                    onChange={setStartDateTime}
                                />
                            </div>


                            <div className="flex items-center space-x-2">
                                <div>
                                    <label className="block text-sm">Vehicle:</label>

                                    {vehiclesLoading ? (
                                        <div className="p-2">Loading vehicles…</div>
                                    ) : (
                                        <select
                                            value={selectedVehicleId}
                                            onChange={e => setSelectedVehicleId(e.target.value)}
                                            className="p-2 border rounded"
                                        >
                                            <option value="">Select vehicle</option>
                                            {vehicles.map(v => (
                                                <option key={v.id} value={v.id}>
                                                    {v.registration} — {v.make} {v.model}
                                                </option>
                                            ))}
                                        </select>
                                    )}
                                    <button
                                        type="button"
                                        className="ml-3 px-3 py-1 border rounded hover:bg-gray-200"
                                        onClick={() => setAddVehOpen(true)}
                                    >
                                        + Add vehicle
                                    </button>
                                </div>

                                <Modal isOpen={isAddVehOpen}  onClose={() => setAddVehOpen(false)}>
                                    <h2 className="text-xl font-semibold mb-4"> Add New Vehicle </h2>
                                    <AddVehicle
                                        onNewVehicle={handleNewVehicle}
                                        onClose={() => setAddVehOpen(false)}
                                    />
                                </Modal>
                            </div>

                            <div>
                                <label className="block text-sm mb-2">Location:</label>
                                <div className="h-48 border rounded overflow-hidden">
                                    <GoogleMap
                                        center={{
                                            lat: selectedCarPark.latitude,
                                            lng: selectedCarPark.longitude
                                        }}
                                        zoom={16}
                                        mapContainerStyle={{ width: "100%", height: "100%" }}
                                    >
                                        <Marker
                                            position={{
                                                lat: selectedCarPark.latitude,
                                                lng: selectedCarPark.longitude
                                            }}
                                        />
                                    </GoogleMap>
                                </div>
                            </div>

                            <PayPalScriptProvider options={{ "client-id": paypalClientId, currency: "GBP" }}>
                                <PayPalButtons
                                    style={{ layout: "vertical" }}
                                    disabled={!isFormValid()}
                                    createOrder={(data, actions) => {
                                        const total = (selectedCarPark.rate * hours).toFixed(2);
                                        return fetch(`/api/paypal/create-order?carParkId=${selectedCarPark.id}&total=${total}`, {
                                            method: "POST"
                                        })
                                            .then(res => res.json())
                                            .then(data => data.orderID);
                                    }}
                                    onApprove={async (data, actions) => {

                                        const res = await fetch(`/api/paypal/capture-order?orderID=${data.orderID}`, { method:"POST" });
                                        const json = await res.json();

                                        if (json.status !== "COMPLETED") {
                                            toast.error("Payment capture failed");
                                            return;
                                        }


                                        // Build reservation payload
                                        const payload = {
                                            carParkId: selectedCarPark.id,
                                            startTime: toLocalDateTimeString(startDateTime),
                                            hours: parseInt(hours, 10),   // convert back to number
                                            vehicleId: selectedVehicleId
                                        };


                                        // Call booking endpoint
                                        try {
                                            const { data: newRes } = await axios.post("/reservations", payload);
                                            // append new reservation so panel updates
                                            setReservations((prev) => [...prev, newRes]);
                                            toast.success("Reservation confirmed!");
                                            // refetch reservations to update ui and hide form
                                            await fetchReservations();
                                            setIsReserving(false);
                                        } catch (err) {
                                            console.error(err);
                                            toast.error(
                                                "Booking failed: " +
                                                (err.response?.data?.message || err.message)
                                            );
                                        }
                                    }}
                                    onError={err => {
                                        console.error(err);
                                        toast.error("Payment failed.");
                                    }}
                                />
                            </PayPalScriptProvider>

                        </form>
                    ) : (
                        <GoogleMap
                            center={mapCentre}
                            zoom={14}
                            mapContainerStyle={{ width: "100%", height: "100%" }}
                        >
                            {selectedCarPark && (

                                <Marker
                                    position={{
                                        lat: selectedCarPark.latitude,
                                        lng: selectedCarPark.longitude,
                                    }}
                                />
                            )}
                        </GoogleMap>
                    )}
                </div>

                {/* Section 3: Carousel Sidebar */}
                <div className="w-[20%] p-4 bg-white shadow flex flex-col">
                    <Carousel panels={panels} />
                </div>
            </div>
        </div>
    );
};

export default Dashboard;

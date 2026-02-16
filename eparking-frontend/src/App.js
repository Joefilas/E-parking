import React from "react";
import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import Login from "./pages/Login";
import CompleteProfile from "./pages/CompleteProfile";
import CompleteProfileAdmin from "./pages/CompleteProfileAdmin";
import Dashboard from "./pages/Dashboard";
import OwnerDashboard from "./pages/OwnerDashboard";
import AddCarPark from "./pages/AddCarPark";
import Unauthorized from "./pages/Unauthorized";
import { ToastContainer } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";
import AdminDashboard from "./pages/AdminDashboard";



function App() {
    return (
        <div className="pt-[50px]">
        <Router>
            <Routes>
                <Route path="/" element={<Login />} />
                <Route path="/complete-profile" element={<CompleteProfile />} />
                <Route path="/complete-profile-admin" element={<CompleteProfileAdmin />} />

                <Route path="/driver-dashboard" element={<Dashboard />} />

                <Route path="/owner-dashboard" element={<OwnerDashboard />} />
                <Route path="/add-car-park" element={<AddCarPark/>} />

                <Route path="/admin-dashboard" element={<AdminDashboard/>} />

                <Route path="/unauthorized" element={<Unauthorized />} />
            </Routes>
        </Router>
            <ToastContainer
                position="top-right"
                autoClose={5000}
                hideProgressBar={true}
                closeOnClick={true}
                pauseOnHover={true}
            />
        </div>
    );
}

export default App;

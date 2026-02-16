import React, { useState } from "react";
import { FaCog } from "react-icons/fa";
import { useNavigate } from "react-router-dom";
import useAuth from "../hooks/useAuth";
import {toast} from "react-toastify"; // 👈 Make sure this path is correct

const TopNavBar = ({ title, links = [] }) => {
    const navigate = useNavigate();
    const [dropdownOpen, setDropdownOpen] = useState(false);
    const { user, loading } = useAuth(); //

    const fullName = user?.fullName || "Guest";

    return (
        <div className="fixed top-0 left-0 w-full bg-white z-10 p-4">
            <div className="flex justify-between items-center">
                <div className="flex items-center gap-6">
                    <h1 className="text-xl font-bold">{title}</h1>
                    {links.map((link) => (
                        <button
                            key={link.label}
                            onClick={() => navigate(link.path)}
                            className={`text-sm px-3 py-1 rounded ${
                                link.primary
                                    ? "bg-blue-600 text-white hover:bg-blue-700 flex items-center"
                                    : "hover:underline"
                            }`}
                        >
                            {link.icon && <link.icon className="mr-2" />}
                            {link.label}
                        </button>
                    ))}
                </div>

                <div className="relative">
                    <button
                        onClick={() => setDropdownOpen(!dropdownOpen)}
                        className="flex items-center space-x-2 hover:bg-gray-100 px-3 py-1 rounded"
                    >
                        <span className="text-sm">
                            Welcome, {loading ? "..." : fullName}
                        </span>
                        <FaCog />
                    </button>

                    {dropdownOpen && (
                        <div className="absolute right-0 mt-2 bg-white border shadow rounded w-48 z-10">
                            <button className="block w-full text-left px-4 py-2 hover:bg-gray-100">
                                Dark Mode
                            </button>
                            <button className="block w-full text-left px-4 py-2 hover:bg-gray-100">
                                Settings
                            </button>
                            <button onClick={async () => {
                                const resp = await fetch("/logout", {
                                    method: "POST",
                                    credentials: "include"
                                });
                                if (resp.ok) {
                                    localStorage.removeItem("token");
                                    navigate("/");
                                    toast.success("Signed out");
                                } else {
                                    console.error("Logout failed:", resp.status);
                                }
                                }}
                                className="block w-full text-left px-4 py-2 hover:bg-gray-100 text-red-500"
                            >
                                Sign Out
                            </button>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};

export default TopNavBar;

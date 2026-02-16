import React, { useState, useEffect } from 'react';
import { FaPlus, FaEdit } from "react-icons/fa";
import { Navigate } from 'react-router-dom';
import TopNavBar from '../components/TopNavBar';
import CarParkCard from '../components/CarParkCard';
import useAuth from "../hooks/useAuth";
import axios from 'axios';
import { toast } from 'react-toastify';
import {
    LineChart,
    Line,
    XAxis,
    YAxis,
    Tooltip,
    ResponsiveContainer,
} from 'recharts';
import { getWeek, getYear, parseISO } from 'date-fns';



const OwnerDashboard = () => {
    const { user, loading } = useAuth();

    // Car parks
    const [approvedCarParks, setApprovedCarParks] = useState([]);
    const [pendingCarParks, setPendingCarParks] = useState([]);
    const [rejectedCarParks, setRejectedCarParks] = useState([]);
    const [selectedCarPark, setSelectedCarPark] = useState(null);

    // Edit mode state
    const [isEditing, setIsEditing] = useState(false);
    const [editForm, setEditForm] = useState({
        totalSlots: selectedCarPark?.totalSlots.toString() || "",
        disabledSlots: selectedCarPark?.disabledSlots.toString() || "",
        rate: selectedCarPark?.rate.toString() || ""
    });

    // Reservations & metrics
    const [reservations, setReservations] = useState([]);
    const [metrics, setMetrics] = useState({
        totalRevenue: 0,
        revenueByWeek: [],
        occupancyTrend: [],
        bookingCounts: { daily: 0, weekly: 0, yearly: 0 },
    });

    // Fetch car parks on mount
    useEffect(() => {
        const fetchCarParks = async () => {
            try {
                const { data } = await axios.get('/carparks/owner');
                setApprovedCarParks(data.filter(p => p.status === 'APPROVED'));
                setPendingCarParks(data.filter(p => p.status === 'PENDING'));
                setRejectedCarParks(data.filter(p => p.status === 'REJECTED'));
            } catch {
                toast.error('Failed to fetch car parks.');
            }
        };
        fetchCarParks();
    }, []);

    // Fetch reservations whenever selection changes
    useEffect(() => {
        if (!selectedCarPark) {
            setReservations([]);
            return;
        }
        // Initialise edit form when selecting
        setEditForm({
            totalSlots: selectedCarPark.totalSlots,
            disabledSlots: selectedCarPark.disabledSlots,
            rate: selectedCarPark.rate,
        });
        const fetchReservations = async () => {
            try {
                const { data } = await axios.get(
                    `/reservations/carpark/${selectedCarPark.id}`
                );
                setReservations(data);
            } catch {
                toast.error('Failed to load reservations');
            }
        };
        fetchReservations();
        setIsEditing(false);
    }, [selectedCarPark]);

    // Compute metrics when reservations or rate change
    useEffect(() => {
        if (!selectedCarPark) return;
        const rate = selectedCarPark.rate;

        // groupBy helper
        const groupBy = (arr, keyFn) =>
            arr.reduce((acc, item) => {
                const key = keyFn(item);
                (acc[key] ||= []).push(item);
                return acc;
            }, {});

        // Revenue by week
        const revItems = reservations.map(r => {
            const start = parseISO(r.startTime);
            const end = parseISO(r.endTime);
            const hours = (end - start) / (1000 * 60 * 60);
            return { week: `${getYear(start)}-W${getWeek(start)}`, rev: hours * rate };
        });
        const revByWeekMap = groupBy(revItems, i => i.week);
        const revenueByWeek = Object.entries(revByWeekMap).map(
            ([week, items]) => ({
                week,
                revenue: items.reduce((sum, i) => sum + i.rev, 0),
            })
        );
        const totalRevenue = revenueByWeek.reduce((sum, w) => sum + w.revenue, 0);

        // Booking counts
        const todayStr = new Date().toISOString().slice(0, 10);
        const bookingsDaily = reservations.filter(r =>
            parseISO(r.startTime).toISOString().slice(0, 10) === todayStr
        ).length;
        const bookingsWeekly = reservations.filter(r =>
            getYear(parseISO(r.startTime)) === getYear(new Date()) &&
            getWeek(parseISO(r.startTime)) === getWeek(new Date())
        ).length;
        const bookingsYearly = reservations.filter(
            r => getYear(parseISO(r.startTime)) === getYear(new Date())
        ).length;

        setMetrics({
            totalRevenue,
            revenueByWeek,
            bookingCounts: {
                daily: bookingsDaily,
                weekly: bookingsWeekly,
                yearly: bookingsYearly,
            },
        });
    }, [reservations, selectedCarPark]);

    // Build edit payload
    const payload = {
        totalSlots: parseInt(editForm.totalSlots, 10),
        disabledSlots: parseInt(editForm.disabledSlots, 10),
        rate: parseFloat(editForm.rate)
    };

    // Handle edit save
    const handleEditSubmit = async e => {
        e.preventDefault();
        try {
            const { data: updated } = await axios.patch(
                `/carparks/${selectedCarPark.id}`, payload);
            setApprovedCarParks(parks =>
                parks.map(p => (p.id === updated.id ? updated : p))
            );
            setSelectedCarPark(updated);
            toast.success('Car park updated!');
            setIsEditing(false);
        } catch {
            toast.error('Update failed');
        }
    };

    if (loading) return <div>Loading...</div>;
    if (!user || user.role !== 'OWNER') return <Navigate to="/unauthorized" />;

    return (
        <div className="min-h-screen bg-gray-100 flex flex-col">
            {/* Top Banner */}
            <TopNavBar
                title="🅿️ eParking - Owner"
                links={[
                    { label: 'Dashboard', path: '/owner-dashboard' },
                    { label: 'Add Car Park', path: '/add-car-park', icon: FaPlus, primary: true },
                ]}
            />

            {/* Main Content */}
            <div className="flex flex-1">
                {/* Section 1: Approved parks */}
                <div className="w-[30%] p-4 bg-white shadow overflow-y-auto">
                    <h2 className="text-lg font-semibold mb-4">Your Car Parks</h2>
                    {approvedCarParks.length === 0 ? (
                        <p className="text-gray-500">You have no approved car parks.</p>
                    ) : (
                        approvedCarParks.map(park => (
                            <CarParkCard
                                key={park.id}
                                {...park}
                                onClick={() => setSelectedCarPark(park)}
                                selected={selectedCarPark?.id === park.id}
                            />
                        ))
                    )}
                </div>

                {/* Section 2: Car Park Details / Editing Form*/}
                <div className="w-[45%] p-4 bg-white shadow overflow-y-auto">
                    <div className="flex justify-between items-center mb-4">
                        <h2 className="text-lg font-semibold">Car Park Details</h2>
                        {selectedCarPark && !isEditing && (
                            <button
                                className="text-blue-600 hover:underline flex items-center"
                                onClick={() => setIsEditing(true)}
                            >
                                <FaEdit className="mr-1" /> Edit Car Park
                            </button>
                        )}
                    </div>
                    {/* Editing form */}
                    {!selectedCarPark ? (
                        <p className="text-gray-500">Select a car park to see details.</p>
                    ) : isEditing ? (
                        <form onSubmit={handleEditSubmit} className="space-y-4">
                            <div>
                                <label className="block">Total Slots:</label>
                                <input
                                    type="number"
                                    value={editForm.totalSlots}
                                    onChange={e => setEditForm(f => ({ ...f, totalSlots: e.target.value }))}
                                    className="mt-1 p-2 border rounded w-full"
                                />
                            </div>
                            <div>
                                <label className="block">Disabled Slots:</label>
                                <input
                                    type="number"
                                    value={editForm.disabledSlots}
                                    onChange={e => setEditForm(f => ({ ...f, disabledSlots: e.target.value }))}
                                    className="mt-1 p-2 border rounded w-full"
                                />
                            </div>
                            <div>
                                <label className="block">Rate (£/hr):</label>
                                <input
                                    type="number"
                                    step="0.01"
                                    value={editForm.rate}
                                    onChange={e => setEditForm(f => ({ ...f, rate: e.target.value }))}
                                    className="mt-1 p-2 border rounded w-full"
                                />
                            </div>
                            <div className="flex gap-2">
                                <button type="submit" className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-800">
                                    Save
                                </button>
                                <button
                                    type="button"
                                    className="px-4 py-2 bg-gray-300 rounded hover:bg-gray-400"
                                    onClick={() => {
                                        setIsEditing(false);
                                        setEditForm({
                                            totalSlots: selectedCarPark.totalSlots,
                                            disabledSlots: selectedCarPark.disabledSlots,
                                            rate: selectedCarPark.rate,
                                        });
                                    }}
                                >
                                    Cancel
                                </button>
                            </div>
                        </form>
                    ) : (
                        <>
                            {/* Car Park Info */}
                            <section className="mb-6 space-y-2">
                                <p><strong>Name:</strong> {selectedCarPark.name}</p>
                                <p><strong>Address:</strong> {selectedCarPark.addressLine1}, {selectedCarPark.postcode}, {selectedCarPark.area}</p>
                                <p><strong>Total Slots:</strong> {selectedCarPark.totalSlots}</p>
                                <p><strong>Disabled Slots:</strong> {selectedCarPark.disabledSlots}</p>
                                <p><strong>Rate:</strong> £{selectedCarPark.rate}/hr</p>
                            </section>

                            {/* Revenue */}
                            <section className="mb-6">
                                <h3 className="font-semibold">Revenue & Earnings</h3>
                                <p>Total revenue (so far): £{metrics.totalRevenue.toFixed(2)}</p>
                                <ResponsiveContainer width="100%" height={150}>
                                    <LineChart data={metrics.revenueByWeek}>
                                        <XAxis dataKey="week" />
                                        <YAxis />
                                        <Tooltip />
                                        <Line type="monotone" dataKey="revenue" stroke="#8884d8" />
                                    </LineChart>
                                </ResponsiveContainer>
                            </section>

                            {/* Booking Summary */}
                            <section className="mb-6">
                                <h3 className="font-semibold">Booking Summary</h3>
                                <ul className="list-disc pl-5">
                                    <li>Total Today: {metrics.bookingCounts.daily}</li>
                                    <li>Total This week: {metrics.bookingCounts.weekly}</li>
                                    <li>Total This year: {metrics.bookingCounts.yearly}</li>
                                </ul>
                            </section>
                        </>
                    )}
                </div>

                {/* Section 3: Pending/Rejected Car Parks*/}
                <div className="w-[25%] p-4 bg-white shadow overflow-y-auto">
                    <h2 className="text-lg font-semibold mb-4">Approval Status</h2>
                    {pendingCarParks.length === 0 ? (
                        <p className="text-gray-500">No car parks pending approval.</p>
                    ) : (
                        pendingCarParks.map(park => (
                            <div key={park.id} className="border p-3 rounded mb-3 border-yellow-300 bg-yellow-50">
                                <p className="font-semibold">{park.name}</p>
                                <p className="text-small">{park.status}</p>
                            </div>
                        ))
                    )}
                    {rejectedCarParks.length === 0 ? (
                        <p className="text-gray-500">No car parks rejected.</p>
                    ) : (
                        rejectedCarParks.map(park => (
                            <div key={park.id} className="border p-3 rounded mb-3 border-red-300 bg-red-50">
                                <p className="font-semibold">{park.name}</p>
                                <p className="text-small">{park.status}</p>
                            </div>
                        ))
                    )}
                </div>
            </div>
        </div>
    );
};

export default OwnerDashboard;

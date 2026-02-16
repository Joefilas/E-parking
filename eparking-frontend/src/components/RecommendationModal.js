// src/components/RecommendationModal.jsx
import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import axios from 'axios';
import { PayPalButtons } from '@paypal/react-paypal-js';

export default function RecommendationModal({
                                                destLat,
                                                destLng,
                                                vehicles,
                                                onNewReservation,
                                                onCancel,
                                                mode,
                                            }) {
    const [hours, setHours] = useState(1);
    const [vehicleId, setVehicleId] = useState('');
    const [status, setStatus] = useState('');
    const [preview, setPreview] = useState(null);
    const [timer, setTimer] = useState(30);
    const [running, setRunning] = useState(false);

    useEffect(() => {
        setHours(1);
        setVehicleId('');
        setStatus('');
        setPreview(null);
        setTimer(30);
        setRunning(false);
    }, [destLat, destLng]);

    useEffect(() => {
        if (!preview) return;
        const id = setInterval(() => {
            setTimer(t => {
                if (t <= 1) {
                    clearInterval(id);
                    toast.info('Timed out');
                    onCancel();
                    return 30;
                }
                return t - 1;
            });
        }, 1000);
        return () => clearInterval(id);
    }, [preview, onCancel]);

    const handleGo = async () => {
        if (!vehicleId) {
            toast.error('Select a vehicle');
            return;
        }
        setRunning(true);
        setStatus('');
        try {
            for (let r of [5000, 10000, 30000]) {
                setStatus(`Finding best car park within ${r / 1000} km…`);
                const { data } = await axios.post(
                    '/carparks/preview-reservation',
                    { destLat, destLng, hours, vehicleId, maxRadius: r }
                );
                setPreview(data);
                return;
            }
            setStatus('No suitable car parks found within 30 km.');
        } catch (err) {
            if (err.response?.status !== 404) {
                toast.error('Error during recommendation');
            }
        } finally {
            setRunning(false);
        }
    };

    const createOrder = (data, actions) => {
        const total = (preview.rate * hours).toFixed(2);
        return fetch(
            `/api/paypal/create-order?carParkId=${preview.carParkId}&total=${total}`,
            { method: 'POST' }
        )
            .then(res => res.json())
            .then(json => json.orderID);
    };

    const onApprove = async (data, actions) => {
        const captureRes = await fetch(
            `/api/paypal/capture-order?orderID=${data.orderID}`,
            { method: 'POST' }
        ).then(r => r.json());

        if (captureRes.status !== 'COMPLETED') {
            toast.error('Payment capture failed');
            return;
        }

        try {
            const { data: newRes } = await axios.post('/reservations', {
                carParkId: preview.carParkId,
                startTime: preview.startTime,
                hours,
                vehicleId,
                disabled: preview.disabledRequired,
            });
            toast.success('Reservation confirmed!');
            onNewReservation(newRes);
            onCancel();
        } catch (err) {
            console.error(err);
            toast.error('Booking failed: ' + (err.response?.data?.message || err));
        }
    };

    return (
        <div className="space-y-4">
            {!preview ? (
                <>
                    <h2 className="text-xl font-semibold">
                        {mode === 'me'
                            ? 'Find Parking Near Me'
                            : 'Find Parking Near Destination'}
                    </h2>

                    <div>
                        <label className="block text-sm">Hours (1–12):</label>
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

                            className="w-full p-2 border rounded"
                        />
                    </div>

                    <div>
                        <label className="block text-sm">Vehicle:</label>
                        <select
                            value={vehicleId}
                            onChange={e => setVehicleId(e.target.value)}
                            className="w-full p-2 border rounded"
                        >
                            <option value="">Select vehicle</option>
                            {vehicles.map(v => (
                                <option key={v.id} value={v.id}>
                                    {v.registration} — {v.make} {v.model}
                                </option>
                            ))}
                        </select>
                    </div>

                    {status && <p className="text-gray-700">{status}</p>}

                    <div className="flex justify-end space-x-2">
                        <button
                            onClick={handleGo}
                            disabled={running}
                            className={`px-4 py-2 rounded text-white ${
                                running ? 'bg-gray-400' : 'bg-blue-600 hover:bg-blue-800'
                            }`}
                        >
                            {running ? 'Searching…' : 'Go'}
                        </button>
                        <button
                            onClick={onCancel}
                            disabled={running}
                            className="px-4 py-2 rounded border hover:bg-gray-100"
                        >
                            Cancel
                        </button>
                    </div>
                </>
            ) : (
                <div className="space-y-3">
                    <h2 className="text-xl font-semibold">{preview.name}</h2>
                    <p className="text-sm">
                        <span className="font-bold">Address:</span> {preview.addressLine1}, {preview.postcode}
                    </p>
                    <p className="text-sm">
                        <span className="font-bold">Start time:</span>{' '}
                        {new Date(preview.startTime).toLocaleString()}
                    </p>
                    <p className="text-sm">
                        <span className="font-bold">End time:</span>{' '}
                        {new Date(preview.endTime).toLocaleString()}
                    </p>
                    <p className="text-sm">
                        <span className="font-bold">Rate:</span> £{preview.rate}/hr
                    </p>
                    {preview.disabledRequired && (
                        <p className="text-sm text-red-600">
                            <span className="font-bold">Disabled spot required:</span> Yes
                        </p>
                    )}
                    <p className="text-sm text-gray-500">
                        <span className="font-bold">Expires in:</span> {timer}s
                    </p>

                    <div className="space-y-2">
                        <PayPalButtons
                            style={{ layout: 'vertical' }}
                            disabled={running}
                            createOrder={createOrder}
                            onApprove={onApprove}
                            onError={err => {
                                console.error('PayPalButtons onError:', err);
                                toast.error('Payment failed to load or complete.');
                            }}
                        />
                        <button
                            onClick={onCancel}
                            disabled={running}
                            className="w-full px-4 py-2 rounded border hover:bg-gray-100"
                        >
                            Cancel
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
}

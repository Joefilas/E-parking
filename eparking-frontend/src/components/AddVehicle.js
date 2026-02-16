import React, { useState } from 'react';
import { toast } from 'react-toastify';
import axios from "axios";


export default function AddVehicle({ onNewVehicle, onClose}) {
    const [reg, setReg]     = useState('');
    const [make, setMake]   = useState('');
    const [model, setModel] = useState('');
    const [saving, setSaving] = useState(false);

    const handleSave = async () => {
        if (!reg || !make || !model) {
            toast.error("All fields required");
            return;
        }
        setSaving(true);

        const payload = {
            registration: reg,
            make,
            model
        };

        try {
            const { data: vehicle } = await axios.post("/vehicles", payload);
            toast.success("Vehicle added!");
            onNewVehicle(vehicle);
        } catch (err) {
            console.error(err);
            toast.error(
                err.response?.data?.message || "Failed to add vehicle"
            );
        } finally {
            setSaving(false);
        }
    };

    return (
        <div className="space-y-4">
            <input
                className="w-full p-2 border rounded"
                placeholder="Registration"
                value={reg}
                onChange={e => setReg(e.target.value)}
            />
            <input
                className="w-full p-2 border rounded"
                placeholder="Make"
                value={make}
                onChange={e => setMake(e.target.value)}
            />
            <input
                className="w-full p-2 border rounded"
                placeholder="Model"
                value={model}
                onChange={e => setModel(e.target.value)}
            />
            <div className="flex justify-end space-x-2">
                <button
                    type="button"
                    onClick={handleSave}
                    disabled={saving}
                    className={`px-4 py-2 rounded text-white ${
                        saving ? "bg-gray-400" : "bg-blue-600 hover:bg-blue-800"
                    }`}
                >
                    {saving ? "Saving…" : "Save"}
                </button>
                <button
                    type="button"
                    onClick={onClose}
                    disabled={saving}
                    className="px-4 py-2 rounded border hover:bg-gray-100"
                >
                    Cancel
                </button>
            </div>
        </div>
    );
}

import React from "react";

export default function VehiclesPanel({ vehicles, loading }) {
    return (
        <div className="space-y-3 p-2">
            <h2 className="text-lg font-semibold mb-4">Vehicles</h2>
            {loading ? (
                <p className="text-gray-500">Loading vehicles…</p>
            ) : vehicles.length === 0 ? (
                <p className="text-gray-500">No vehicles registered.</p>
            ) : (
                vehicles.map((v) => (
                    <div key={v.id} className="border-b pb-2">
                        <p className="font-semibold">{v.registration}</p>
                        <p className="text-sm">
                            {v.make} {v.model}
                        </p>
                    </div>
                ))
            )}
        </div>
    );
}

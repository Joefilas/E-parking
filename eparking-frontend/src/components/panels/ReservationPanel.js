import React from "react";

export default function ReservationPanel({ reservations, loading }) {
    if (loading) return <p className="text-gray-500">Loading reservations…</p>;
    if (!reservations.length) return <p className="text-gray-500">No reservations found.</p>;

    // Sort by startTime, most recent first
    const sortedReservations = [...reservations].sort((a, b) =>
        new Date(b.startTime) - new Date(a.startTime)
    );

    return (
        <div className="space-y-3 p-2">
            <h2 className="text-lg font-semibold mb-4">Reservations</h2>
            {sortedReservations.map(r => {
                // Safeguard against missing status
                const rawStatus = r.status || "UNKNOWN";
                const statusLabel = rawStatus.charAt(0) + rawStatus.slice(1).toLowerCase();

                // Determine status styling
                let statusClass = "text-gray-600";
                if (rawStatus === "CONFIRMED") statusClass = "text-green-600";
                else if (rawStatus === "CANCELLED") statusClass = "text-red-600";
                else if (rawStatus === "COMPLETED") statusClass = "text-blue-600";

                return (
                    <div key={r.id} className="border-b pb-2">
                        <p className="font-semibold">{r.carParkName}</p>
                        <p className="text-sm">
                            <span className="font-bold">Start:</span>{' '}
                            {new Date(r.startTime).toLocaleString()}
                        </p>
                        <p className="text-sm">
                            <span className="font-bold">End:</span>{' '}
                            {new Date(r.endTime).toLocaleTimeString()}
                        </p>
                        <p className="text-sm">
                            <span className="font-bold">Vehicle:</span>{' '}
                            {r.vehicleRegistration}
                        </p>
                        <p className={`text-sm ${statusClass}`}>
                            <span className="font-bold">Status:</span>{' '}{statusLabel}
                        </p>
                    </div>
                );
            })}
        </div>
    );
}

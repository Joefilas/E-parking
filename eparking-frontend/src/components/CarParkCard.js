import React from "react";

const CarParkCard = ({
                         name,
                         addressLine1,
                         postcode,
                         area,
                         status,
                         distance,
                         revenue,
                         occupancy,
                         rate,
                         onClick,
                         selected = false,
                     }) => {
    const statusStyles = {
        Approved: "bg-green-100 text-green-700",
        Pending: "bg-yellow-100 text-yellow-700",
        Rejected: "bg-red-100 text-red-700",
    };

    return (
        <div
            className={`border p-4 rounded mb-3 cursor-pointer hover:bg-blue-50 ${
                selected ? "bg-blue-100" : ""
            }`}
            onClick={onClick}
        >
            <div className="flex justify-between items-center">
                <div>
                    <p className="font-semibold">{name}</p>
                    <p className="text-sm text-gray-600">
                        {addressLine1}, {postcode}
                    </p>
                    <p className="text-sm text-gray-500 italic">{area}</p>
                </div>
                {status && <span
                    className={`inline-block px-2 py-1 text-xs rounded mt-2 ${
                        statusStyles[status] || "bg-gray-100 text-gray-700"
                    }`}
                >{status}
                </span>}
            </div>

            {/* Show extra info */}
            {distance && <p className="text-sm text-green-600 font-medium">Distance: {distance}</p>}
            {revenue && <p className="text-sm text-blue-700">Revenue: {revenue}</p>}
            {occupancy && <p className="text-sm text-green-600">Occupancy: {occupancy}</p>}

            {rate && <p className="text-sm text-black">Rate: £{rate}/hr</p>}

        </div>
    );
};

export default CarParkCard;

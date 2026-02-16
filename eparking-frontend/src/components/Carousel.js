import React, { useEffect, useState, useRef } from "react";
import { FaChevronLeft, FaChevronRight } from "react-icons/fa";

export default function Carousel({ panels }) {
    const [index, setIndex] = useState(0);
    const panelCount = panels.length;
    const timerRef = useRef(null);

    // auto‑advance every 10s
    useEffect(() => {
        timerRef.current = setInterval(() => {
            setIndex(i => (i + 1) % panelCount);
        }, 10000);
        return () => clearInterval(timerRef.current);
    }, [panelCount]);

    // handlers
    const prev = () => {
        clearInterval(timerRef.current);
        setIndex(i => (i - 1 + panelCount) % panelCount);
    };
    const next = () => {
        clearInterval(timerRef.current);
        setIndex(i => (i + 1) % panelCount);
    };
    const jump = i => {
        clearInterval(timerRef.current);
        setIndex(i);
    };

    return (
        <div className="h-full flex flex-col">
            {/* panel area */}
            <div className="relative flex-1 overflow-auto">
                {panels.map((panel, i) => (
                    <div
                        key={i}
                        className={`absolute inset-0 transition-opacity duration-500 ${
                            i === index ? "opacity-100" : "opacity-0 pointer-events-none"
                        }`}
                    >
                        {panel}
                    </div>
                ))}

                {/* left/right arrows */}
                <button
                    onClick={prev}
                    className="absolute top-1/2 left-2 transform -translate-y-1/2 p-2 bg-white bg-opacity-75 rounded-full"
                >
                    <FaChevronLeft />
                </button>
                <button
                    onClick={next}
                    className="absolute top-1/2 right-2 transform -translate-y-1/2 p-2 bg-white bg-opacity-75 rounded-full"
                >
                    <FaChevronRight />
                </button>
            </div>

            {/* dots */}
            <div className="flex justify-center space-x-2 py-2">
                {panels.map((_, i) => (
                    <span
                        key={i}
                        onClick={() => jump(i)}
                        className={`h-2 w-2 rounded-full cursor-pointer ${
                            i === index ? "bg-gray-800" : "bg-gray-400"
                        }`}
                    />
                ))}
            </div>
        </div>
    );
}

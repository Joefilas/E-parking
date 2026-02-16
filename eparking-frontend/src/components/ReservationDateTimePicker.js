// ReservationDateTimePicker.js
import React, { useState } from "react";
import DatePicker from "react-datepicker";
import "react-datepicker/dist/react-datepicker.css";

export default function ReservationDateTimePicker({ value, onChange }) {

    // Round "now" up to the next 15‑minute boundary
    const now = new Date();
    const roundToNextQuarter = (dt) => {
        const ms = 1000 * 60 * 15;
        return new Date(Math.ceil(dt.getTime() / ms) * ms);
    };
    const roundedNow = roundToNextQuarter(now);

    // If the picker is on the same calendar day as today, minTime=roundedNow, else 00:00
    const getMinTime = (date) => {
        const isToday =
            date.getFullYear() === now.getFullYear() &&
            date.getMonth()    === now.getMonth() &&
            date.getDate()     === now.getDate();
        return isToday
            ? roundedNow
            : new Date(date.getFullYear(), date.getMonth(), date.getDate(), 0, 0);
    };

    const maxDate = new Date(now.getTime() + 7 * 24 * 60 * 60 * 1000);

    return (
        <DatePicker
            selected={value}
            onChange={onChange}
            showTimeSelect
            timeIntervals={15}
            dateFormat="yyyy-MM-dd HH:mm"
            minDate={now}
            minTime={getMinTime(value)}
            maxDate={maxDate}
            maxTime={new Date(value.getFullYear(), value.getMonth(), value.getDate(), 23, 45)}
            filterTime={(time) => time.getMinutes() % 15 === 0}
            className="w-full p-2 border rounded"
            placeholderText="Select date & time"
        />
    );
}

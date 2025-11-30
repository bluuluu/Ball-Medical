package com.example.app;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
public class Shift {
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;

    private String shiftID;
    public Shift(LocalDate date, LocalTime startTime, LocalTime endTime, String shiftID) {
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.shiftID = shiftID;
    }

    public String getDateFormatted() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("E, MMM dd, yyyy");
        String formattedDate = date.format(formatter);

        return formattedDate;
    }

    public LocalDate getDate() { return date; }

    // return formatted time in String
    public String getStartTimeFormatted() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        String formattedDate = startTime.format(formatter);

        return formattedDate;
    }


    //Returns starts time in type local date time (used for math purposes)
    public LocalTime getStartTime() { return startTime; }


    public String getEndTimeFormatted() {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        String formattedTime = endTime.format(formatter);

        return formattedTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getShiftID() {
        return shiftID;
    }


}

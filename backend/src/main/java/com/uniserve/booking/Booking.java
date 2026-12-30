package com.uniserve.booking;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalTime;

// One booking. The getters become the JSON that the frontend reads.
public class Booking {

    private final String bookingRef;
    private final String userId;
    private final String requesterName;
    private final String facilityId;
    private final String facilityName;
    private final String faculty;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final String purpose;

    private String status = "PENDING";
    private String reason = "";
    private String reviewedBy;
    private String reviewerName;

    public Booking(String bookingRef, SampleData.User user, SampleData.Facility facility, BookingRequest request) {
        this.bookingRef = bookingRef;
        this.userId = user.userId();
        this.requesterName = user.fullName();
        this.facilityId = request.facilityId();
        this.facilityName = facility.name();
        this.faculty = facility.faculty();
        this.date = request.date();
        this.startTime = request.startTime();
        this.endTime = request.endTime();
        this.purpose = request.purpose().trim();
    }

    public void review(String status, String reason, SampleData.User reviewer) {
        this.status = status;
        this.reason = reason;
        this.reviewedBy = reviewer.userId();
        this.reviewerName = reviewer.fullName();
    }

    public String getBookingRef() { return bookingRef; }
    public String getUserId() { return userId; }
    public String getRequesterName() { return requesterName; }
    public String getFacilityId() { return facilityId; }
    public String getFacilityName() { return facilityName; }
    public String getFaculty() { return faculty; }
    public LocalDate getDate() { return date; }

    @JsonFormat(pattern = "HH:mm")
    public LocalTime getStartTime() { return startTime; }

    @JsonFormat(pattern = "HH:mm")
    public LocalTime getEndTime() { return endTime; }

    public String getPurpose() { return purpose; }
    public String getStatus() { return status; }
    public String getReason() { return reason; }
    public String getReviewedBy() { return reviewedBy; }
    public String getReviewerName() { return reviewerName; }
}

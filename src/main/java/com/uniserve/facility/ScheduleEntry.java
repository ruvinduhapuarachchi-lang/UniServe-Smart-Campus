package com.uniserve.facility;

public record ScheduleEntry(String bookingRef, String facilityId, String facilityName,
                            String userId, String requesterName, String date,
                            String startTime, String endTime, String purpose, String status) {
}
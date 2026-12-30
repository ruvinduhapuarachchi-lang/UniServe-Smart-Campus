package com.uniserve.booking;

import com.uniserve.booking.SampleData.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class BookingService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Colombo");

    // Bookings stay in memory, so they are lost when the server stops
    private final List<Booking> bookings = new ArrayList<>();
    private int nextNumber = 1001;

    // "synchronized" = one request at a time, so two people cannot take the same slot

    public synchronized Booking create(User user, BookingRequest r) {
        if (!user.canBook()) {
            throw error(HttpStatus.FORBIDDEN, "Your role does not have access to this.");
        }
        if (r.facilityId() == null || r.date() == null || r.startTime() == null || r.endTime() == null
                || r.purpose() == null || r.purpose().isBlank()) {
            throw error(HttpStatus.BAD_REQUEST, "Fill in every field to send the request.");
        }
        SampleData.Facility facility = SampleData.FACILITIES.get(r.facilityId());
        if (facility == null) {
            throw error(HttpStatus.NOT_FOUND, "Facility was not found.");
        }
        if (!user.canUse(facility)) {
            throw error(HttpStatus.FORBIDDEN, "You can only book facilities in your own faculty.");
        }
        LocalDate today = LocalDate.now(ZONE);
        if (r.date().isBefore(today)) {
            throw error(HttpStatus.BAD_REQUEST, "Booking date cannot be in the past.");
        }
        if (!r.endTime().isAfter(r.startTime())) {
            throw error(HttpStatus.BAD_REQUEST, "End time must be later than start time.");
        }
        if (r.startTime().isBefore(LocalTime.of(8, 0)) || r.endTime().isAfter(LocalTime.of(20, 0))) {
            throw error(HttpStatus.BAD_REQUEST, "Facilities are open from 8:00 to 20:00.");
        }
        if (checkOverlap(r.facilityId(), r.date(), r.startTime(), r.endTime())) {
            throw error(HttpStatus.CONFLICT, "Selected facility is already booked for this time slot.");
        }

        // For example BK-20261230-1001
        String ref = "BK-" + today.format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + nextNumber++;
        Booking booking = new Booking(ref, user, facility, r);
        bookings.add(booking);
        return booking;
    }

    // Officers see every booking, students and staff see only their own
    public synchronized List<Booking> list(User user) {
        return bookings.stream()
                .filter(b -> user.canReview() || b.getUserId().equals(user.userId()))
                .sorted(Comparator.comparing(Booking::getDate).thenComparing(Booking::getStartTime).reversed())
                .toList();
    }

    public synchronized Booking review(User user, String ref, String status, String reason) {
        if (!user.canReview()) {
            throw error(HttpStatus.FORBIDDEN, "Your role does not have access to this.");
        }
        Booking booking = bookings.stream()
                .filter(b -> b.getBookingRef().equals(ref))
                .findFirst()
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Booking was not found."));

        if (!booking.getStatus().equals("PENDING")) {
            throw error(HttpStatus.CONFLICT, "This booking has already been reviewed.");
        }
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw error(HttpStatus.BAD_REQUEST, "Choose approve or reject.");
        }
        if (status.equals("REJECTED") && (reason == null || reason.isBlank())) {
            throw error(HttpStatus.BAD_REQUEST, "Give a reason, so the requester knows why.");
        }
        if (status.equals("APPROVED") && checkOverlap(booking.getFacilityId(), booking.getDate(),
                booking.getStartTime(), booking.getEndTime())) {
            throw error(HttpStatus.CONFLICT,
                    "Another booking was already approved for this time slot. Reject this request instead.");
        }

        booking.review(status, reason == null ? "" : reason.trim(), user);
        return booking;
    }

    // True when an APPROVED booking already uses part of this time
    private boolean checkOverlap(String facilityId, LocalDate date, LocalTime start, LocalTime end) {
        return bookings.stream().anyMatch(b ->
                b.getStatus().equals("APPROVED")
                        && b.getFacilityId().equals(facilityId)
                        && b.getDate().equals(date)
                        && b.getStartTime().isBefore(end)
                        && b.getEndTime().isAfter(start));
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}

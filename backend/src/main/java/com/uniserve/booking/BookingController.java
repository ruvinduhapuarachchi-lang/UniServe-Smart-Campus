package com.uniserve.booking;

import com.uniserve.booking.SampleData.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(originPatterns = {"http://localhost:[*]", "http://127.0.0.1:[*]"}) // lets the React app call this API
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking create(@RequestHeader(value = "Authorization", required = false) String token,
                          @RequestBody BookingRequest request) {
        return service.create(login(token), request);
    }

    @GetMapping
    public List<Booking> list(@RequestHeader(value = "Authorization", required = false) String token) {
        return service.list(login(token));
    }

    // Body: { "status": "APPROVED" or "REJECTED", "reason": "..." }
    @PatchMapping("/{ref}/status")
    public Booking review(@RequestHeader(value = "Authorization", required = false) String token,
                          @PathVariable("ref") String ref,
                          @RequestBody Map<String, String> body) {
        return service.review(login(token), ref, body.get("status"), body.get("reason"));
    }

    private User login(String token) {
        User user = token == null ? null : SampleData.USERS.get(token);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized access. Please log in.");
        }
        return user;
    }

    // Sends errors as { "message": "..." }, which the frontend shows in its pop-up
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleError(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
    }
}

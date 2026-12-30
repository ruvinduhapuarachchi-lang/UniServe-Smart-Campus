package com.uniserve.facility;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/facilities")
public class FacilityController {

    private final FacilityRepository repository;

    public FacilityController(FacilityRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Facility> all(@RequestParam(name = "faculty", required = false) String faculty) {
        return faculty == null ? repository.findAll() : repository.findByFaculty(faculty);
    }

    @GetMapping("/{id}/schedule")
    public List<ScheduleEntry> schedule(
            @PathVariable("id") String id,
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Facility facility = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Facility not found"));
        LocalDate start = from != null ? from : LocalDate.now();
        LocalDate end = to != null ? to : start;
        return repository.findSchedule(facility, start, end);
    }
}
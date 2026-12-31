package com.uniserve.maintenance;

import com.uniserve.maintenance.integration.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static com.uniserve.maintenance.Dtos.*;

/** X-User-Id / X-User-Role headers thawakalikai. Member 1 ge JWT awama ain karanna. */
@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {
    private final MaintenanceService service;

    public MaintenanceController(MaintenanceService service) {
        this.service = service;
    }

    // Frontend eka wage JSON (image eka base64 data URL)
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public RequestView createJson(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                  @RequestHeader(value = "X-User-Role", required = false) String role,
                                  @RequestBody CreateRequest body) {
        return service.create(CurrentUser.of(userId, role), body, null);
    }

    // File upload (multipart/form-data)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public RequestView createMultipart(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                       @RequestHeader(value = "X-User-Role", required = false) String role,
                                       @RequestParam(value = "category", required = false) String category,
                                       @RequestParam(value = "location", required = false) String location,
                                       @RequestParam(value = "assetId", required = false) String assetId,
                                       @RequestParam(value = "description", required = false) String description,
                                       @RequestParam(value = "image", required = false) MultipartFile image) {
        CreateRequest body = new CreateRequest(category, location, assetId, description, null);
        return service.create(CurrentUser.of(userId, role), body, image);
    }

    @PatchMapping("/{ref}/assign")
    public RequestView assign(@RequestHeader(value = "X-User-Id", required = false) String userId,
                              @RequestHeader(value = "X-User-Role", required = false) String role,
                              @PathVariable("ref") String ref,
                              @RequestBody AssignRequest body) {
        return service.assign(CurrentUser.of(userId, role), ref, body);
    }

    @PatchMapping("/{ref}/status")
    public RequestView updateStatus(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                    @RequestHeader(value = "X-User-Role", required = false) String role,
                                    @PathVariable("ref") String ref,
                                    @RequestBody StatusRequest body) {
        return service.updateStatus(CurrentUser.of(userId, role), ref, body);
    }

    @GetMapping
    public List<RequestView> list(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                  @RequestHeader(value = "X-User-Role", required = false) String role) {
        return service.list(CurrentUser.of(userId, role));
    }

    @GetMapping("/technicians")
    public List<TechnicianView> technicians(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                            @RequestHeader(value = "X-User-Role", required = false) String role) {
        return service.listTechnicians(CurrentUser.of(userId, role));
    }
}

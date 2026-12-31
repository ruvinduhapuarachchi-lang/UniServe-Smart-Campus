package com.uniserve.maintenance;

import com.uniserve.maintenance.integration.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static com.uniserve.maintenance.Dtos.*;

@Service
public class MaintenanceService {
    private final MaintenanceRepository repository;
    private final ImageStorageService images;
    private final TechnicianDirectory technicians;
    private final NotificationPort notifications;
    private final AuditPort audit;

    public MaintenanceService(MaintenanceRepository repository, ImageStorageService images,
                              TechnicianDirectory technicians, NotificationPort notifications,
                              AuditPort audit) {
        this.repository = repository;
        this.images = images;
        this.technicians = technicians;
        this.notifications = notifications;
        this.audit = audit;
    }

    // ---------- 1. Issue submission ----------
    public synchronized RequestView create(CurrentUser user, CreateRequest body, MultipartFile file) {
        user.require(Role.STUDENT, Role.ACADEMIC_STAFF);
        if (isBlank(body.description()) || isBlank(body.category())) {
            throw bad("Issue description and category are mandatory.");
        }
        Category category = Category.fromLabel(body.category())
                .orElseThrow(() -> bad("Choose a category from the list."));
        String description = body.description().trim();
        if (description.length() > 600) throw bad("Description is limited to 600 characters.");

        String imagePath = file != null ? images.store(file) : images.storeDataUrl(body.image());

        MaintenanceRequest request = repository.save(new MaintenanceRequest(
                newReference(), user.userId(), category, clean(body.location()),
                clean(body.assetId()), description, imagePath));
        notifications.notifyUser(user.userId(), "Request received. Reference: " + request.getRequestRef());
        autoAssign(request);
        return view(request);
    }

    // ---------- 2. Technician assignment ----------
    private void autoAssign(MaintenanceRequest request) {
        technicians.findAll().stream()
                .filter(t -> t.available() && t.specialties().contains(request.getCategory().label()))
                .min(Comparator.comparingLong((Technician t) -> activeTasks(t.userId())))
                .ifPresentOrElse(
                        t -> assignTo(request, t, "SYSTEM"),
                        () -> notifications.notifyRole(Role.ADMIN_OFFICER,
                                "No technician available for: " + request.getRequestRef()));
    }

    public synchronized RequestView assign(CurrentUser user, String ref, AssignRequest body) {
        user.require(Role.ADMIN_OFFICER);
        MaintenanceRequest request = find(ref);
        if (request.getStatus() == Status.COMPLETED) {
            throw new ApiException(HttpStatus.CONFLICT, "This request is already completed.");
        }
        Technician technician = technicians.findById(body.technicianId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Technician not found."));
        assignTo(request, technician, user.userId());
        audit.record(user.userId(), "MAINT_ASSIGNED", ref);
        return view(request);
    }

    private void assignTo(MaintenanceRequest request, Technician technician, String by) {
        request.assign(technician.userId(), by);
        repository.save(request);
        notifications.notifyUser(technician.userId(),
                "New maintenance task assigned: " + request.getRequestRef());
        notifications.notifyUser(request.getUserId(),
                "Technician assigned to request: " + request.getRequestRef());
    }

    // ---------- 3. Status tracking ----------
    public synchronized RequestView updateStatus(CurrentUser user, String ref, StatusRequest body) {
        user.require(Role.MAINTENANCE);
        MaintenanceRequest request = find(ref);
        if (!user.userId().equals(request.getAssignedTo())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Only the assigned technician can update this request.");
        }
        Status next = request.getStatus().next();
        if (next == null || !next.label().equals(body.status())) {
            throw new ApiException(HttpStatus.CONFLICT, "This request cannot move from "
                    + request.getStatus().label() + " to " + body.status() + ".");
        }
        request.changeStatus(next, user.userId(), clean(body.note()));
        repository.save(request);
        notifications.notifyUser(request.getUserId(), "Request " + ref + " updated to: " + next.label());
        audit.record(user.userId(), "MAINT_" + next.label(), ref);
        return view(request);
    }

    // ---------- 4. Lists ----------
    public synchronized List<RequestView> list(CurrentUser user) {
        user.require(Role.STUDENT, Role.ACADEMIC_STAFF, Role.ADMIN_OFFICER, Role.MAINTENANCE);
        boolean seesAll = user.role() == Role.ADMIN_OFFICER || user.role() == Role.MAINTENANCE;
        return repository.findAll().stream()
                .filter(r -> seesAll || r.getUserId().equals(user.userId()))
                .sorted(Comparator.comparing(MaintenanceRequest::getSubmittedAt).reversed())
                .map(this::view)
                .toList();
    }

    public synchronized List<TechnicianView> listTechnicians(CurrentUser user) {
        user.require(Role.ADMIN_OFFICER);
        return technicians.findAll().stream()
                .map(t -> new TechnicianView(t.userId(), t.fullName(), t.specialties(),
                        t.available(), activeTasks(t.userId())))
                .toList();
    }

    // ---------- Helpers ----------
    private long activeTasks(String technicianId) {
        return repository.findAll().stream()
                .filter(r -> technicianId.equals(r.getAssignedTo()) && r.getStatus() != Status.COMPLETED)
                .count();
    }

    private MaintenanceRequest find(String ref) {
        return repository.findByRef(ref)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Request not found."));
    }

    private String newReference() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String ref;
        do {
            ref = "MR-" + date + "-" + ThreadLocalRandom.current().nextInt(1000, 10000);
        } while (repository.findByRef(ref).isPresent());
        return ref;
    }

    private RequestView view(MaintenanceRequest r) {
        String name = technicians.findById(r.getAssignedTo()).map(Technician::fullName).orElse(null);
        return new RequestView(r.getRequestRef(), r.getUserId(), r.getCategory().label(), r.getLocation(),
                r.getAssetId(), r.getDescription(), r.getImagePath(), r.getStatus().label(),
                r.getAssignedTo(), name, r.getSubmittedAt(), r.getHistory());
    }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }

    private static String clean(String s) { return s == null ? "" : s.trim(); }

    private static ApiException bad(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }
}

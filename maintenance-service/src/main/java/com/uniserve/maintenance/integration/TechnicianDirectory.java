package com.uniserve.maintenance.integration;

import java.util.List;
import java.util.Optional;

/** Member 1 ge users table eken technicians la ganna thana. */
public interface TechnicianDirectory {
    List<Technician> findAll();

    default Optional<Technician> findById(String id) {
        return findAll().stream().filter(t -> t.userId().equals(id)).findFirst();
    }
}

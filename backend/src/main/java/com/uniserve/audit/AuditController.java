package com.uniserve.audit;

import com.uniserve.auth.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class AuditController {

    private final AuditService audit;
    private final AuthService auth;

    public AuditController(AuditService audit, AuthService auth) {
        this.audit = audit;
        this.auth = auth;
    }

    // system administrator only
    @GetMapping("/api/audit-logs")
    public List<Map<String, Object>> list(@RequestHeader(value = "Authorization", required = false) String header) {
        auth.requireRole(header, "SYS_ADMIN");
        return audit.latest();
    }
}

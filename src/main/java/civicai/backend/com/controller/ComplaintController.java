package civicai.backend.com.controller;

import civicai.backend.com.model.Complaint;
import civicai.backend.com.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService service;

    public ComplaintController(ComplaintService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Complaint create(@Valid @RequestBody Complaint complaint, Authentication auth) {
        return service.create(complaint, auth.getName());
    }

    @GetMapping
    public List<Complaint> getAll() {
        return service.getAll();
    }

    @GetMapping("/mine")
    public List<Complaint> mine(Authentication auth) {
        return service.getMine(auth.getName());
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return service.getStats();
    }

    @GetMapping("/status/{status}")
    public List<Complaint> byStatus(@PathVariable String status) {
        return service.getByStatus(status);
    }

    @GetMapping("/{id}")
    public Complaint getById(@PathVariable Long id, Authentication auth) {
        Complaint c = service.getById(id);
        boolean admin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!admin && !auth.getName().equals(c.getCreatedBy())) {
            throw new AccessDeniedException("Not your complaint");
        }
        return c;
    }

    @PutMapping("/{id}")
    public Complaint update(@PathVariable Long id, @Valid @RequestBody Complaint complaint) {
        return service.update(id, complaint);
    }

    @PutMapping("/{id}/status")
    public Complaint updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.updateStatus(id, body.get("status"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
package civicai.backend.com.controller;

import civicai.backend.com.exception.ResourceNotFoundException;
import civicai.backend.com.model.Complaint;
import civicai.backend.com.model.ComplaintHistory;
import civicai.backend.com.service.ComplaintService;
import civicai.backend.com.util.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import civicai.backend.com.util.NotificationService;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService service;
    private final FileStorageService storage;


    public ComplaintController(ComplaintService service, FileStorageService storage) {
        this.service = service;
        this.storage = storage;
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

    @GetMapping("/search")
    public Page<Complaint> search(@RequestParam(required = false) String status,
                                  @RequestParam(required = false) String category,
                                  @RequestParam(required = false) String q,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size) {
        return service.search(status, category, q, page, size);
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

    @GetMapping("/{id}/history")
    public List<ComplaintHistory> history(@PathVariable Long id, Authentication auth) {
        getById(id, auth);
        return service.getHistory(id);
    }

    @PutMapping("/{id}")
    public Complaint update(@PathVariable Long id, @Valid @RequestBody Complaint complaint) {
        return service.update(id, complaint);
    }

    @PutMapping("/{id}/status")
    public Complaint updateStatus(@PathVariable Long id,
                                  @RequestBody Map<String, String> body,
                                  Authentication auth) {
        return service.updateStatus(id, body.get("status"), body.get("note"), auth.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Complaint uploadImage(@PathVariable Long id,
                                 @RequestParam("file") MultipartFile file,
                                 Authentication auth) throws IOException {
        getById(id, auth);
        return service.attachImage(id, storage.save(file, id));
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> image(@PathVariable Long id, Authentication auth) {
        Complaint c = getById(id, auth);
        String name = c.getImageFile();
        if (name == null) throw new ResourceNotFoundException("No image for complaint " + id);
        MediaType type = name.endsWith(".png") ? MediaType.IMAGE_PNG
                : name.endsWith(".webp") ? MediaType.parseMediaType("image/webp")
                : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).body(storage.load(name));
    }
}
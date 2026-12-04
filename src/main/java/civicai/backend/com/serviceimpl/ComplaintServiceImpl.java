package civicai.backend.com.serviceimpl;

import civicai.backend.com.exception.ResourceNotFoundException;
import civicai.backend.com.model.Complaint;
import civicai.backend.com.repository.ComplaintRepository;
import civicai.backend.com.service.ComplaintService;
import civicai.backend.com.util.ComplaintClassifier;
import org.springframework.stereotype.Service;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ComplaintServiceImpl implements ComplaintService {

    private static final Set<String> VALID_STATUSES =
            Set.of("PENDING", "IN_PROGRESS", "RESOLVED", "REJECTED");
    private static final Set<String> VALID_PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH");

    private final ComplaintRepository repository;
    private final ComplaintClassifier classifier;

    public ComplaintServiceImpl(ComplaintRepository repository, ComplaintClassifier classifier) {
        this.repository = repository;
        this.classifier = classifier;
    }

    @Override
    public Complaint create(Complaint c) {
        if (c.getCategory() == null || c.getCategory().isBlank()) {
            c.setCategory(classifier.classifyCategory(c.getTitle(), c.getDescription()));
        }
        // keep a priority the user explicitly chose (LOW/HIGH); auto-classify the default
        String p = c.getPriority() == null ? "" : c.getPriority().trim().toUpperCase();
        if (!VALID_PRIORITIES.contains(p) || p.equals("MEDIUM")) {
            p = classifier.classifyPriority(c.getTitle(), c.getDescription());
        }
        c.setPriority(p);
        c.setStatus("PENDING");
        return repository.save(c);
    }

    @Override
    public List<Complaint> getAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public Complaint getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + id));
    }

    @Override
    public Complaint update(Long id, Complaint updated) {
        Complaint existing = getById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setCategory(updated.getCategory());
        existing.setLocation(updated.getLocation());
        if (updated.getPriority() != null) existing.setPriority(updated.getPriority());
        if (updated.getStatus() != null) existing.setStatus(validStatus(updated.getStatus()));
        return repository.save(existing);
    }

    @Override
    public Complaint updateStatus(Long id, String status) {
        Complaint existing = getById(id);
        existing.setStatus(validStatus(status));
        return repository.save(existing);
    }

    @Override
    public void delete(Long id) {
        repository.delete(getById(id));
    }

    @Override
    public List<Complaint> getByStatus(String status) {
        return repository.findByStatusIgnoreCaseOrderByCreatedAtDesc(status);
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        repository.countByStatus().forEach(r -> byStatus.put(String.valueOf(r[0]), (Long) r[1]));

        Map<String, Long> byCategory = new LinkedHashMap<>();
        repository.countByCategory().forEach(r ->
                byCategory.put(r[0] == null ? "Uncategorized" : r[0].toString(), (Long) r[1]));

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", repository.count());
        stats.put("byStatus", byStatus);
        stats.put("byCategory", byCategory);
        return stats;
    }

    private String validStatus(String status) {
        String s = status == null ? "" : status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(s)) {
            throw new IllegalArgumentException("Status must be one of " + VALID_STATUSES);
        }
        return s;
    }
    @Override
    public Complaint create(Complaint c, String createdBy) {
        c.setId(null);                 // never let the client choose the id
        c.setCreatedBy(createdBy);
        // ...rest of your existing create body unchanged
    }

    @Override
    public List<Complaint> getMine(String email) {
        return repository.findByCreatedByOrderByCreatedAtDesc(email);
    }
}
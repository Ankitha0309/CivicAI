package civicai.backend.com.serviceimpl;

import civicai.backend.com.exception.ResourceNotFoundException;
import civicai.backend.com.model.Complaint;
import civicai.backend.com.model.ComplaintHistory;
import civicai.backend.com.repository.ComplaintHistoryRepository;
import civicai.backend.com.repository.ComplaintRepository;
import civicai.backend.com.service.ComplaintService;
import civicai.backend.com.util.ComplaintClassifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import civicai.backend.com.util.NotificationService;


import java.time.LocalDateTime;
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
    private final ComplaintHistoryRepository historyRepository;
    private final NotificationService notifier;

    public ComplaintServiceImpl(ComplaintRepository repository,
                                ComplaintClassifier classifier,
                                ComplaintHistoryRepository historyRepository,
                                NotificationService notifier) {
        this.repository = repository;
        this.classifier = classifier;
        this.historyRepository = historyRepository;
        this.notifier=notifier;
    }


    @Override
    @Transactional
    public Complaint create(Complaint c, String createdBy) {
        c.setId(null);
        c.setCreatedBy(createdBy);
        c.setCreatedAt(LocalDateTime.now());
        c.setStatus("PENDING");

        if (c.getCategory() == null || c.getCategory().isBlank()) {
            c.setCategory(classifier.classifyCategory(c.getTitle(), c.getDescription()));
        }
        String p = c.getPriority() == null ? "" : c.getPriority().trim().toUpperCase();
        if (!VALID_PRIORITIES.contains(p) || p.equals("MEDIUM")) {
            p = classifier.classifyPriority(c.getTitle(), c.getDescription());
        }
        c.setPriority(p);

        Complaint saved = repository.save(c);
        log(saved.getId(), null, "PENDING", "Complaint submitted", createdBy);
        return saved;
    }

    @Override
    public List<Complaint> getAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public List<Complaint> getMine(String email) {
        return repository.findByCreatedByOrderByCreatedAtDesc(email);
    }

    @Override
    public Complaint getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found: " + id));
    }

    @Override
    @Transactional
    public Complaint update(Long id, Complaint updated) {
        Complaint existing = getById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setCategory(updated.getCategory());
        existing.setLocation(updated.getLocation());
        if (updated.getPriority() != null) existing.setPriority(updated.getPriority());
        if (updated.getStatus() != null) {
            String next = validStatus(updated.getStatus());
            if (!next.equals(existing.getStatus())) {
                log(id, existing.getStatus(), next, "Edited by admin", "admin");
                existing.setStatus(next);
            }
        }
        return repository.save(existing);
    }

    @Override
    @Transactional
    public Complaint updateStatus(Long id, String status, String note, String changedBy) {
        Complaint existing = getById(id);
        String next = validStatus(status);
        if (!next.equals(existing.getStatus())) {
            String old = existing.getStatus();
            log(id, old, next, note, changedBy);
            existing.setStatus(next);
            notifier.statusChanged(existing.getCreatedBy(), id, existing.getTitle(), old, next, note);
        }
        return repository.save(existing);
    }

    @Override
    public List<ComplaintHistory> getHistory(Long id) {
        getById(id); // 404 if missing
        return historyRepository.findByComplaintIdOrderByChangedAtAsc(id);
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
    public Page<Complaint> search(String status, String category, String q, int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by("createdAt").descending());
        String st = blankToNull(status);
        return repository.search(st == null ? null : st.toUpperCase(),
                blankToNull(category), blankToNull(q), pageable);
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        repository.countByStatus().forEach(r ->
                byStatus.put(String.valueOf(r[0]), ((Number) r[1]).longValue()));

        Map<String, Long> byCategory = new LinkedHashMap<>();
        repository.countByCategory().forEach(r ->
                byCategory.put(r[0] == null ? "Uncategorized" : r[0].toString(),
                        ((Number) r[1]).longValue()));

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", repository.count());
        stats.put("byStatus", byStatus);
        stats.put("byCategory", byCategory);
        return stats;
    }

    @Override
    public Complaint attachImage(Long id, String filename) {
        Complaint c=getById(id);
        c.setImageFile(filename);
        return repository.save(c);

    }

    private void log(Long complaintId, String oldStatus, String newStatus, String note, String by) {
        ComplaintHistory h = new ComplaintHistory();
        h.setComplaintId(complaintId);
        h.setOldStatus(oldStatus);
        h.setNewStatus(newStatus);
        h.setNote(note);
        h.setChangedBy(by);
        historyRepository.save(h);
    }

    private String validStatus(String status) {
        String s = status == null ? "" : status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(s)) {
            throw new IllegalArgumentException("Status must be one of " + VALID_STATUSES);
        }
        return s;
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank() || s.equalsIgnoreCase("ALL")) ? null : s.trim();
    }
}
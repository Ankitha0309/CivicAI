package civicai.backend.com.service;

import civicai.backend.com.model.Complaint;
import civicai.backend.com.model.ComplaintHistory;
import org.springframework.data.domain.Page;
import java.util.List;
import java.util.Map;

public interface ComplaintService {
    Complaint create(Complaint complaint, String createdBy);
    List<Complaint> getAll();
    List<Complaint> getMine(String email);
    Complaint getById(Long id);
    Complaint update(Long id, Complaint complaint);
    Complaint updateStatus(Long id, String status, String note, String changedBy);
    List<ComplaintHistory> getHistory(Long id);
    void delete(Long id);
    List<Complaint> getByStatus(String status);
    Page<Complaint> search(String status, String category, String q, int page, int size);
    Map<String, Object> getStats();
    Complaint attachImage(Long id, String filename);
}
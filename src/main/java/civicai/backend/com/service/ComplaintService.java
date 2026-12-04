package civicai.backend.com.service;

import civicai.backend.com.model.Complaint;
import java.util.List;
import java.util.Map;

public interface ComplaintService {
    Complaint create(Complaint complaint);
    List<Complaint> getAll();
    Complaint getById(Long id);
    Complaint update(Long id, Complaint complaint);
    Complaint updateStatus(Long id, String status);
    void delete(Long id);
    List<Complaint> getByStatus(String status);

    Map<String, Object> getStats();
    Complaint create(Complaint complaint, String createdBy);
    List<Complaint> getMine(String email);
}

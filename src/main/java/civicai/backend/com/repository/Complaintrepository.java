package civicai.backend.com.repository;

import civicai.backend.com.model.Complaint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    List<Complaint> findByStatusIgnoreCaseOrderByCreatedAtDesc(String status);
    List<Complaint> findAllByOrderByCreatedAtDesc();

    @Query("SELECT c.status, COUNT(c) FROM Complaint c GROUP BY c.status")
    List<Object[]> countByStatus();

    @Query("SELECT c.category, COUNT(c) FROM Complaint c GROUP BY c.category")
    List<Object[]> countByCategory();

    List<Complaint> findByCreatedByOrderByCreatedAtDesc(String email);
    @Query("""
    SELECT c FROM Complaint c
    WHERE (:status IS NULL OR c.status = :status)
      AND (:category IS NULL OR c.category = :category)
      AND (:q IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :q, '%'))
                      OR LOWER(c.description) LIKE LOWER(CONCAT('%', :q, '%')))
    """)
    Page<Complaint> search(@Param("status") String status,
                           @Param("category") String category,
                           @Param("q") String q,
                           Pageable pageable);
}
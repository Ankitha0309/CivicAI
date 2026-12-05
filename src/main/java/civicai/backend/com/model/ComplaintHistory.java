package civicai.backend.com.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "complaint_history")
public class ComplaintHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long complaintId;
    private String oldStatus;
    private String newStatus;

    @Column(length = 1000)
    private String note;

    private String changedBy;
    private LocalDateTime changedAt = LocalDateTime.now();
}
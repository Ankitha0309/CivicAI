package civicai.backend.com.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;

@Data
@Entity
@Table(name = "complaints")
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    @Column(length = 2000)
    private String description;

    private String priority="MEDIUM";
    private String category;
    private String location;
    private String createdBy;
    private  String imageFile;
    private String status = "PENDING";
    private LocalDateTime createdAt = LocalDateTime.now();
}
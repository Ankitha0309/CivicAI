package civicai.backend.com.util;

import civicai.backend.com.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;

@Component
public class FileStorageService {

    private static final Map<String, String> TYPES =
            Map.of("image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp");

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String dir) throws IOException {
        this.root = Path.of(dir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public String save(MultipartFile file, Long complaintId) throws IOException {
        String ext = TYPES.get(file.getContentType());
        if (file.isEmpty() || ext == null) {
            throw new IllegalArgumentException("Only JPEG, PNG or WebP images are allowed");
        }
        String name = complaintId + "-" + UUID.randomUUID() + ext;
        Files.copy(file.getInputStream(), root.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        return name;
    }

    public Resource load(String name) {
        Path p = root.resolve(name).normalize();
        if (!p.startsWith(root) || !Files.exists(p)) {
            throw new ResourceNotFoundException("Image not found");
        }
        return new FileSystemResource(p);
    }
}
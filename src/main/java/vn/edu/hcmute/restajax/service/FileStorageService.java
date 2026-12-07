package vn.edu.hcmute.restajax.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {
    private final Path root = Paths.get("uploads").toAbsolutePath().normalize();

    public String saveImage(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new CatalogConflictException("Please choose an image file");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new CatalogConflictException("Maximum image size is 5 MB");
        }

        String type = file.getContentType();
        String extension;
        if ("image/png".equalsIgnoreCase(type)) {
            extension = ".png";
        } else if ("image/jpeg".equalsIgnoreCase(type)) {
            extension = ".jpg";
        } else {
            throw new CatalogConflictException("Only PNG/JPG image files are accepted");
        }

        try {
            Path dir = root.resolve(folder);
            Files.createDirectories(dir);
            String filename = UUID.randomUUID() + extension;
            Path target = dir.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + folder + "/" + filename;
        } catch (IOException ex) {
            throw new CatalogConflictException("Could not save uploaded image");
        }
    }
}

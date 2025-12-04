package springboot_backend.property_Management_backend.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
@Service
public class FileStorageService {
    @Value("${file.upload-dir}")
    private String uploadDir;
    public List<String> storeFiles(MultipartFile[] files) throws IOException {
        List<String> filenames = new ArrayList<>();
        if (files != null) {
            for (MultipartFile file : files) {
                String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path filePath = Paths.get(uploadDir, filename);
                Files.write(filePath, file.getBytes());
                filenames.add(filename);
            }
        }
        return filenames;
    }
}

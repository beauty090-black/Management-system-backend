package springboot_backend.property_Management_backend.controller;

import springboot_backend.property_Management_backend.model.Property;
import springboot_backend.property_Management_backend.repository.PropertyRepository;
import springboot_backend.property_Management_backend.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/properties")
@CrossOrigin(origins = "*")
public class PropertyController {

    private final PropertyRepository propertyRepository;
    private final FileStorageService fileStorageService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public PropertyController(PropertyRepository propertyRepository, FileStorageService fileStorageService) {
        this.propertyRepository = propertyRepository;
        this.fileStorageService = fileStorageService;
    }

    // Get all properties
    @GetMapping
    public List<Property> all() {
        return propertyRepository.findAll();
    }

    // Create new property with optional images
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Property create(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String address,
            @RequestParam double price,
            @RequestParam(required = false) MultipartFile[] images
    ) throws IOException {
        Property property = new Property();
        property.setTitle(title);
        property.setDescription(description);
        property.setAddress(address);
        property.setPrice(price);

        // Handle images safely
        List<String> uploaded = fileStorageService.storeFiles(images); // storeFiles should handle null internally
        property.setImageFilenames(String.join(",", uploaded));

        return propertyRepository.save(property);
    }

    // Serve property images safely
    @GetMapping("/image/{filename:.+}")
    public ResponseEntity<Resource> serveImage(@PathVariable String filename) throws MalformedURLException {
        filename = filename.trim(); // remove spaces/newlines
        Path path = Paths.get(uploadDir).resolve(filename);
        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG) // or adjust dynamically based on file type
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }
}

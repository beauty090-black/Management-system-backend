package springboot_backend.property_Management_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class FallbackController {

    // Redirect /properties to /api/properties
    @GetMapping("/properties")
    public ResponseEntity<?> redirectToApi() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header("Location", "/api/properties")
                .body(Map.of(
                        "message", "Redirecting to /api/properties"
                ));
    }

    // Catch all other unmapped requests
    @RequestMapping("/**")
    public ResponseEntity<?> handleUnknownRequests() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "error", "Endpoint not found",
                        "message", "Please check the URL. Example: /api/properties"
                ));
    }
}

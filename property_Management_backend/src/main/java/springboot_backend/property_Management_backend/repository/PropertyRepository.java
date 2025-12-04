package springboot_backend.property_Management_backend.repository;
import springboot_backend.property_Management_backend.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PropertyRepository extends JpaRepository<Property, Long> {

}
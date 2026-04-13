package userservice.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import userservice.userservice.entity.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByKeycloakId(String keycloakId);
}

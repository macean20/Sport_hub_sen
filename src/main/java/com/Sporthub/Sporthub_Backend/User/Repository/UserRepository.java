package com.Sporthub.Sporthub_Backend.User.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.Sporthub.Sporthub_Backend.User.Data.User;
import java.util.Optional;
import java.util.List;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;


@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
    boolean existsByTelephone(
        String telephone
);

Long countByRole(Role role);

List<User> findByNomContainingIgnoreCase(String nom);

List<User> findByPrenomContainingIgnoreCase(String prenom);

List<User> findByEmailContainingIgnoreCase(String email);
    
}

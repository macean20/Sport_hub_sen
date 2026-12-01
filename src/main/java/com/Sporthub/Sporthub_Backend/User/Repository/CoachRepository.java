package com.Sporthub.Sporthub_Backend.User.Repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.Sporthub.Sporthub_Backend.User.Data.Coach;
import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;

public interface CoachRepository
        extends JpaRepository<Coach, Long> {

    Optional<Coach> findByEmail(String email);

    Optional<Coach> findByEmailAndRole(
            String email,
            Role role
    );

    Optional<Coach> findByIdAndRole(
            Long id,
            Role role
    );

    List<Coach> findByRole(Role role);

    Page<Coach> findByRole(
            Role role,
            Pageable pageable
    );

    @Query("""
            select c from Coach c
            where c.role = :role
            and (
                lower(c.nom) like lower(concat('%', :nom, '%'))
                or lower(c.prenom) like lower(concat('%', :nom, '%'))
            )
            """)
    Page<Coach> searchByNomAndRole(
            @Param("nom") String nom,
            @Param("role") Role role,
            Pageable pageable
    );
}

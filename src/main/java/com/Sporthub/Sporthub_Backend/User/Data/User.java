package com.Sporthub.Sporthub_Backend.User.Data;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.Sporthub.Sporthub_Backend.User.Data.Enum.Role;

import jakarta.persistence.*;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "users")

@Getter
@Setter

@NoArgsConstructor
@AllArgsConstructor

@SuperBuilder

@Inheritance(strategy = InheritanceType.JOINED)

public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    protected Long id;

    protected String nom;

    protected String prenom;

    @Column(unique = true, nullable = false)

    protected String email;

    protected String motDePasse;

    @Column(unique = true, nullable = false)

    protected String telephone;

    @Enumerated(EnumType.STRING)

    protected Role role;

    @Builder.Default
    protected Boolean actif = true;


    // =========================
    // AUTHORITIES
    // =========================

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        return List.of(
                new SimpleGrantedAuthority(
                        "ROLE_" + role.name()
                )
        );
    }

    // =========================
    // USER DETAILS
    // =========================

    @Override
    public String getPassword() {

        return motDePasse;
    }

    @Override
    public String getUsername() {

        return email;
    }

    @Override
    public boolean isAccountNonExpired() {

        return true;
    }

    @Override
    public boolean isAccountNonLocked() {

        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {

        return true;
    }


    @Override
public boolean isEnabled() {
    return actif;
}

}
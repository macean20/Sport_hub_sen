package com.Sporthub.Sporthub_Backend.Admin.Data;
import com.Sporthub.Sporthub_Backend.User.Data.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "admins")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Admin extends User {

    private String matricule;
}

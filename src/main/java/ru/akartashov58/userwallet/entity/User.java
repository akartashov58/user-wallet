package ru.akartashov58.userwallet.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "users")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String password;

    @Column(name = "date_of_birth")
    private LocalDate birthday;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @BatchSize(size = 50)
    Set<UserEmail> emails;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @BatchSize(size = 50)
    Set<UserPhone> phones;
}

package com.sagar.hotelbooking.entity;
import jakarta.persistence.*;

/**
 * A user account, stored in the {@code app_users} table.
 *
 * <p>Named {@code AppUser} (and the table {@code app_users}) because {@code USER} is a reserved
 * word in H2 and many other databases, and to avoid clashing with Spring Security's
 * {@code User} class.
 *
 * <p>Spring Security reads these rows through {@code AppUserDetailsService}.
 */
@Entity
@Table(name = "app_users")
public class AppUser {

    /** Database-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Login name; unique across all users. */
    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password; // stored as BCrypt hash, never plain text

    /** Single role per user, stored by name ({@code "USER"} / {@code "ADMIN"}) rather than ordinal. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    protected AppUser() { } // required by JPA

    /**
     * @param username unique login name
     * @param password <strong>already-encoded</strong> (BCrypt) password hash
     * @param role     the user's role
     */
    public AppUser(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    /** @return the primary key, or {@code null} before the entity is first saved */
    public Long getId() { return id; }
    /** @return the login name */
    public String getUsername() { return username; }
    /** @return the BCrypt password hash */
    public String getPassword() { return password; }
    /** @return the user's role */
    public Role getRole() { return role; }
}

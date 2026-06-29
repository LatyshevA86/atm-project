package ru.otus.auth.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import ru.otus.auth.enumerator.UserRole;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "auth", name = "users")
public class User {

    @Id
    private Long id;

    private String username;
    private String passwordHash;
    private boolean enabled;
    private UserRole role;
}

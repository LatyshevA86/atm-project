package ru.otus.auth.repository;

import java.util.Optional;
import org.springframework.data.repository.ListCrudRepository;
import ru.otus.auth.model.User;

public interface UserRepository extends ListCrudRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}

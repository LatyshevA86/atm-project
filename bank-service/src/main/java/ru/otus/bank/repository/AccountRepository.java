package ru.otus.bank.repository;

import java.util.Optional;
import org.springframework.data.repository.ListCrudRepository;
import ru.otus.bank.model.Account;

public interface AccountRepository extends ListCrudRepository<Account, Long> {

    Optional<Account> findByUserId(Long userId);
}

package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.users.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findUserByFirstName(String firstName);
}

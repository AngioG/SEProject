package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.users.User;
import org.springframework.data.repository.CrudRepository;

public interface UserRepository extends CrudRepository<User, Long> {

}

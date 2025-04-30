package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.website.Website;
import org.springframework.data.repository.CrudRepository;

public interface WebsiteRepository extends CrudRepository<Website, Long> {
}

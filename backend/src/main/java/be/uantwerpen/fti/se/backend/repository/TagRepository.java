package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.products.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
}
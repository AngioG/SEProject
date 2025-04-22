package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.images.ImageData;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ImageDataRepository extends CrudRepository<ImageData, Long>
{
    Optional<ImageData> findByName(String name);
}

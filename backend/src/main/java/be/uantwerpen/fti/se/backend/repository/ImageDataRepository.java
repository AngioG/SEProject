package be.uantwerpen.fti.se.backend.repository;

import be.uantwerpen.fti.se.backend.model.images.ImageData;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface ImageDataRepository extends CrudRepository<ImageData, Long>
{
    Optional<ImageData> findByName(String name);
}

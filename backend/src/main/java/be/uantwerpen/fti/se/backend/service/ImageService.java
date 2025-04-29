package be.uantwerpen.fti.se.backend.service;

import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.repository.ImageDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;

@Service
public class ImageService
{
    @Autowired
    private ImageDataRepository imageDataRepository;

    public ImageData uploadImage(MultipartFile file) throws IOException
    {
        if(imageDataRepository.findByName(file.getOriginalFilename()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Image already exists");

        ImageData newImage = new ImageData();
        newImage.setName(file.getOriginalFilename());
        newImage.setType(file.getContentType());
        newImage.setImageData(file.getBytes());

        return imageDataRepository.save(newImage);
    }

    public ImageData uploadImage(String name, String type, byte[] imageData)
    {
        if(imageDataRepository.findByName(name).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Image already exists");

        ImageData newImage = new ImageData();
        newImage.setName(name);
        newImage.setType(type);
        newImage.setImageData(imageData);

        return imageDataRepository.save(newImage);
    }

    public ImageData getImageData(String name)
    {
        return imageDataRepository.findByName(name)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));
    }

    public void deleteImage(ImageData image)
    {
        if (image != null) imageDataRepository.delete(image);
    }
}

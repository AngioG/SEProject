package be.uantwerpen.fti.se.backend.model.products.dto;

import be.uantwerpen.fti.se.backend.model.products.Batch;
import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.Tag;
import lombok.Getter;
import lombok.Setter;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class ProductDTO
{
    private Long id;
    private String name;
    private String description;
    private List<Batch> batches;
    private Set<Tag> tags;
    private String imageUrl;

    public ProductDTO(Product product)
    {
        this.id = product.getId();
        this.name = product.getName();
        this.description = product.getDescription();
        this.batches = product.getBatches();
        this.tags = product.getTags();
        this.imageUrl = (product.getImage() != null) ? product.getImage().getName() : null;
    }
}

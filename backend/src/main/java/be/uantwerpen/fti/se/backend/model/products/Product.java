package be.uantwerpen.fti.se.backend.model.products;

import be.uantwerpen.fti.se.backend.model.images.ImageData;
import be.uantwerpen.fti.se.backend.model.products.dto.ThirdPartyProductDTO;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private boolean thirdParty;

    private float price;

    private String description;

    @OneToOne(cascade = CascadeType.ALL) // Image gets deleted if product is deleted
    @JoinColumn(name = "image_id", referencedColumnName = "id")
    private ImageData image;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Batch> batches;

    @ManyToMany
    @JoinTable(
            name = "product_tags",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags;

    public Product() {}

    public Product(String name, String description) {
        this.name = name;
        this.description = description;
        this.price = 0.0f;
        this.thirdParty = false;
    }

    public Product(ThirdPartyProductDTO product) {
        this.name = product.getName();
        this.description = product.getDescription();
        this.price = product.getPrice();
        this.thirdParty = true;
    }
}
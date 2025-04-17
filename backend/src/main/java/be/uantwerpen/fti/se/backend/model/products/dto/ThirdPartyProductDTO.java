package be.uantwerpen.fti.se.backend.model.products.dto;

import lombok.Getter;

@Getter
public class ThirdPartyProductDTO {
    private String name;
    private String description;
    private float price;

    public ThirdPartyProductDTO(String name, String description, float price) {
        this.name = name;
        this.description = description;
        this.price = price;
    }

    public ThirdPartyProductDTO() {}
}

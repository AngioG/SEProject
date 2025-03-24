package be.uantwerpen.fti.se.backend.model.products.dto;

import be.uantwerpen.fti.se.backend.model.products.Product;
import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ShoppingListDTO
{
    private Long id;
    private List<ShoppingListProduct> products;

    public ShoppingListDTO(List<ShoppingListProduct> products, Long id)
    {
        this.products = products;
        this.id = id;
    }
}

package be.uantwerpen.fti.se.backend.model.users.dto;

import be.uantwerpen.fti.se.backend.model.products.ShoppingListProduct;
import be.uantwerpen.fti.se.backend.model.users.User;
import lombok.Getter;

@Getter
public class UserShoppingDTO {
    long id;
    String firstName;
    String lastName;
    int items;

    public UserShoppingDTO(User user) {
        this.id = user.getId();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        int count = 0;
        if (user.getShoppingList() != null) {
            for(ShoppingListProduct item : user.getShoppingList().getProducts())
            {
                count += item.getQuantity();
            }
        }

        this.items = count;
    }

    public UserShoppingDTO(){}
}

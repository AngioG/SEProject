import {Product} from "@/models/Product";
import {ShoppingListProduct} from "@/models/ShoppingListProduct";

export class ShoppingList
{
    id : number
    products : Array<ShoppingListProduct>

    constructor(id: number, products: Array<ShoppingListProduct>)
    {
        this.id = id;
        this.products = products;
    }
}
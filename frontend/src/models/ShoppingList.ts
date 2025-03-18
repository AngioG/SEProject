import {Product} from "@/models/Product";

export class ShoppingList
{
    id : number
    products : Array<Product>

    constructor(id: number, products: Array<Product>)
    {
        this.id = id;
        this.products = products;
    }
}
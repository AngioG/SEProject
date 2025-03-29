import {Product} from "@/models/Product";

export class ShoppingListProduct
{
    id : number
    product : Product
    quantity : number

    constructor(id: number, product : Product, quantity : number)
    {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
    }
}
export class Tag {
    id: number;
    name: string;
    color: string;

    constructor(id: number, name: string, color: string) {
        this.id = id;
        this.name = name;
        this.color = color;
    }
}

export class Product {
    id: number;
    name: string;
    description: string;
    price: number;
    tags: Tag[];

    constructor(id: number, name: string, description: string, price: number, tags: Tag[] = []) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.tags = tags;
    }
}
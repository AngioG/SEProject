export class Tag {
    id: number;
    name: string;
    color: string;

    constructor(id: number, name: string) {
        this.id = id;
        this.name = name;
    }
}

export class Product {
    id: number;
    name: string;
    description: string;
    tags: Tag[];
    imageUrl: string;

    constructor(id: number, name: string, description: string, tags: Tag[] = [], imageUrl: string = '') {
        this.id = id;
        this.name = name;
        this.description = description;
        this.tags = tags;
        this.imageUrl = imageUrl;
    }
}

export class Batch {
    id: number;
    quantity: number;
    purchasePrice: number;
    purchaseDate: string;
    expirationDate: string;

    constructor(id: number, quantity: number, purchasePrice: number, purchaseDate: string, expirationDate: string) {
        this.id = id;
        this.quantity = quantity;
        this.purchasePrice = purchasePrice;
        this.purchaseDate = purchaseDate;
        this.expirationDate = expirationDate;
    }
}
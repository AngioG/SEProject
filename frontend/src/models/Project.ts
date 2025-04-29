import {User} from "@/models/User";

export class Project
{
    id : number
    name : string;
    description : string;
    status : Status;
    contributors : Array<User>;
    imageName : string;

    constructor(id: number, name: string, description: string, status: Status, contributors : Array<User>, imageName : string)
    {
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
        this.contributors = contributors;
        this.imageName = imageName;
    }
}

export enum Status {
    Draft = 'Draft',
    Active = 'Active',
    Completed = 'Completed',
    Canceled = 'Canceled',
    On_hold = 'On_hold'
}

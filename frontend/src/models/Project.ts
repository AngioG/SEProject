import {User} from "@/models/User";

export class Project
{
    id : number
    name : string;
    description : string;
    status : Status;
    contributors : Array<User>;

    constructor(id: number, name: string, description: string, status: Status, contributors : Array<User>)
    {
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
        this.contributors = contributors;
    }
}

export enum Status {
    Draft = 'Draft',
    Active = 'Active',
    Completed = 'Completed',
    Canceled = 'Canceled',
    On_hold = 'On_hold'
}

export class Project
{
    id : number
    name : string;
    description : string;
    status : Status;

    constructor(id: number, name: string, description: string, status: Status)
    {
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
    }
}

export enum Status {
    Draft = 'Draft',
    Active = 'Active',
    Completed = 'Completed',
    Canceled = 'Canceled',
    On_hold = 'On_hold'
}

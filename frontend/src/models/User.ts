export class User  {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    imagineCoinBalance: number;
    visibleInProjects: boolean;
    visibleInEvents: boolean;

    constructor(id: number, firstName: string, lastName: string, email: string, balance: number, visibleInProjects: boolean, visibleInEvents: boolean) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.imagineCoinBalance = balance;
        this.visibleInProjects = visibleInProjects;
        this.visibleInEvents = visibleInEvents;
    }
}

export class Id {
    id: number;

    constructor(id: number) {
        this.id = id;
    }
}

export class Passwords {
    oldPassword: string;
    newPassword: string;
    confirmPassword: string;

    constructor(oldPassword: string, newPassword: string, confirmPassword: string) {
        this.oldPassword = oldPassword;
        this.newPassword = newPassword;
        this.confirmPassword = confirmPassword;
    }
}
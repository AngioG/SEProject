export class User  {
    id: number;
    firstName: string;
    lastName: string;
    email: string;
    imagineCoinBalance: number;

    constructor(id: number, firstName: string, lastName: string, email: string, balance: number) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.imagineCoinBalance = balance;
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
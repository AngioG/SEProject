import { jwtDecode } from "jwt-decode"

export class UserCredentials {
    email: string;
    password: string;

    constructor(email: string, password: string) {
        this.email = email;
        this.password = password;
    }
}

export class JWTUser{
    email: string;
    permits: string[];
    exp: number;
    iat: number;
    iss: string;
    sub: string;
    constructor(email: string, permits: string[], exp: number, iat: number, iss: string, sub: string) {
        this.email = email;
        this.permits = permits;
        this.exp = exp;
        this.iat = iat;
        this.iss = iss;
        this.sub = sub;
    }
}

export class JWTToken {
    token: string;

    constructor(token: string) {
        this.token = token;
    }

    decode(): JWTUser {
        return jwtDecode(this.token);
    }
}
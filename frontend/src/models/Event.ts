// Event.ts
import { User } from './User'; // Assuming you have a User class defined

export class Event {
    name: string;
    description: string;
    date: string; // ISO string date format (or you could use Date depending on your need)
    duration: number; // Duration in minutes
    location: string;
    coverPictureName: string; // URL for the cover picture (optional)
    participants: Set<User>; // List of User objects representing participants

    constructor(
        name: string,
        description: string,
        date: string,
        duration: number,
        location: string,
        coverPictureName: string,
        participants: Set<User> = new Set<User>()
    ) {
        this.name = name;
        this.description = description;
        this.date = date;
        this.duration = duration;
        this.location = location;
        this.coverPictureName = coverPictureName;
        this.participants = participants;
    }
}

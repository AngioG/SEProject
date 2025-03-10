// Event.ts
import { User } from './User'; // Assuming you have a User class defined

export class Event {
    name: string;
    description: string;
    date: string; // ISO string date format (or you could use Date depending on your need)
    duration: number; // Duration in minutes
    location: string;
    coverPictureURL: string; // URL for the cover picture (optional)
    participants: Set<User>; // List of User objects representing participants

    constructor(
        name: string,
        description: string,
        date: string,
        duration: number,
        location: string,
        coverPictureURL: string,
        participants: Set<User> = new Set<User>()
    ) {
        this.name = name;
        this.description = description;
        this.date = date;
        this.duration = duration;
        this.location = location;
        this.coverPictureURL = coverPictureURL;
        this.participants = participants;
    }
}

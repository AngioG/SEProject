package be.uantwerpen.fti.se.backend.model.website;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Website {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column(nullable = false)
    private String link;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    public Website(String link, String name, String description) {
        this.link = link;
        this.name = name;
        this.description = description;
    }

    public Website() {
        this.link = "";
        this.name = "";
        this.description = "";
    }
}

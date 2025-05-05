package be.uantwerpen.fti.se.backend.model.report;

import be.uantwerpen.fti.se.backend.model.projects.Status;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class ProjectLog {

    @jakarta.persistence.Id
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long projectId;
    private String projectName;
    private Status status;
    private int contributorCount;

    private LocalDateTime snapshotTime;

    public ProjectLog() {
    }

    public ProjectLog(Long projectId, String projectName, Status status, int contributorCount, LocalDateTime snapshotTime) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.status = status;
        this.contributorCount = contributorCount;
        this.snapshotTime = snapshotTime;
    }
}


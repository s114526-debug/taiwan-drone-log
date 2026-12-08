package mywebsite.demo.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Data
public class FlightLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String locationName;

    @Column(length = 1000)
    private String description;

    private Double latitude;
    private Double longitude;

    private String mediaUrl;
    private String mediaType;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "author_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User author;

    @ManyToOne
    @JoinColumn(name = "drone_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Drone drone;
}
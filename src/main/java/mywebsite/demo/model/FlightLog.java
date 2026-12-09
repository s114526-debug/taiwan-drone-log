package mywebsite.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "flight_log_useful_likes",
        joinColumns = @JoinColumn(name = "log_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<User> likedByUsers = new HashSet<>();
    @OneToMany(mappedBy = "flightLog", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("createdAt ASC")
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<LogComment> comments = new ArrayList<>();
}
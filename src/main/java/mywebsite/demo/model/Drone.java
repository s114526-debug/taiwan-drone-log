package mywebsite.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Drone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String modelName;      // 例如：DJI Mini 4 Pro、DJI Mavic 3 Pro
    private Double maxWindSpeed;   // 最大抗風速度 (m/s)，例如 10.7 或 12.0

    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User owner;
}
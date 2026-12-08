package mywebsite.demo.repository;

import mywebsite.demo.model.Drone;
import mywebsite.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DroneRepository extends JpaRepository<Drone, Long> {
    List<Drone> findByOwner(User owner);
}
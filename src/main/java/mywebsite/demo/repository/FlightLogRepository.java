package mywebsite.demo.repository;

import mywebsite.demo.model.FlightLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FlightLogRepository extends JpaRepository<FlightLog, Long> {
    // 依照發文時間由新到舊排序（最新的空拍作品排在最上面）
    List<FlightLog> findAllByOrderByCreatedAtDesc();
}
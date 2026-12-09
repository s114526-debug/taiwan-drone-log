package mywebsite.demo.repository;

import mywebsite.demo.model.LogComment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogCommentRepository extends JpaRepository<LogComment, Long> {
}
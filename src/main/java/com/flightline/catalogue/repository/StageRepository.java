package com.flightline.catalogue.repository;
import com.flightline.catalogue.entity.Stage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface StageRepository extends JpaRepository<Stage, Long> {
    List<Stage> findAllByOrderByDisplayOrderAsc();
    Optional<Stage> findBySlug(String slug);
}

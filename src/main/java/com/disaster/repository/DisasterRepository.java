package com.disaster.repository;
import com.disaster.entity.Disaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface DisasterRepository extends JpaRepository<Disaster, Integer> {

    List<Disaster> findTop100ByOrderByTimestampDesc();

    List<Disaster> findTop20ByOrderByTimestampDesc();
}




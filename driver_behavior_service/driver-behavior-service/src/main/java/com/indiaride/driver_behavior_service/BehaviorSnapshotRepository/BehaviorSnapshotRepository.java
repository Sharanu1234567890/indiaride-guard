package com.indiaride.driver_behavior_service.BehaviorSnapshotRepository;

//import com.indiaride.driverbehavior.model.BehaviorSnapshot;
import com.indiaride.driver_behavior_service.model.BehaviorSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BehaviorSnapshotRepository extends JpaRepository<BehaviorSnapshot, Long> {}
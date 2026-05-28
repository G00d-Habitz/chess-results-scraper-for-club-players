package it.bieda.hetmanbot.repository;


import it.bieda.hetmanbot.entity.Performance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerformanceRepository extends JpaRepository<Performance, Long> {
}

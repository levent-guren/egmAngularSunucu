package tr.gov.egm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tr.gov.egm.entity.Misafir;

public interface MisafirRepository extends JpaRepository<Misafir, String> {
	List<Misafir> findByOtelId(String otelId);
}

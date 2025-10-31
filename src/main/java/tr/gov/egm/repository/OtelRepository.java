package tr.gov.egm.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tr.gov.egm.entity.Otel;

public interface OtelRepository extends JpaRepository<Otel, String> {
	public Optional<Otel> findByAdi(String adi);
}

package tr.gov.egm.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tr.gov.egm.entity.Personel;

public interface PersonelRepository extends JpaRepository<Personel, String> {
	public Optional<Personel> findByAdi(String adi);
}

package tr.gov.egm.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import tr.gov.egm.entity.Misafir;
import tr.gov.egm.repository.MisafirRepository;

@Service
public class MisafirService {
	@Autowired
	private MisafirRepository misafirRepository;

	public List<Misafir> getMisafirler(String otelId) {
		return misafirRepository.findByOtelId(otelId);
	}

	@Transactional
	public void girisYap(String misafirId) {
		Misafir misafir = misafirRepository.findById(misafirId).get();
		misafir.setGirisTarihi(LocalDateTime.now());
		misafirRepository.save(misafir);
	}

	@Transactional
	public void cikisYap(String misafirId) {
		Misafir misafir = misafirRepository.findById(misafirId).get();
		misafir.setCikisTarihi(LocalDateTime.now());
		misafirRepository.save(misafir);
	}
}

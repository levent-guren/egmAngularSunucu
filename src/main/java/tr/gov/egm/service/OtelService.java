package tr.gov.egm.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import tr.gov.egm.entity.Otel;
import tr.gov.egm.repository.OtelRepository;

@Service
public class OtelService {
	@Autowired
	private OtelRepository otelRepository;

	public List<Otel> getOteller() {
		return otelRepository.findAll();
	}

	public Optional<Otel> loadOtelByUsername(String adi) {
		return otelRepository.findByAdi(adi);
	}

	@Transactional
	public void otelSil(String id) {
		otelRepository.deleteById(id);
	}

	@Transactional
	public void otelGuncelle(String id, String adi) {
		Otel otel;
		if (id.equals("")) {
			otel = new Otel();
			otel.setId(UUID.randomUUID().toString());
		} else {
			otel = otelRepository.findById(id).get();
		}
		otel.setAdi(adi);
		otelRepository.save(otel);
	}
}

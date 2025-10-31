package tr.gov.egm.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tr.gov.egm.entity.Personel;
import tr.gov.egm.repository.PersonelRepository;

@Service
public class PersonelService {
	@Autowired
	private PersonelRepository personelRepository;

	public List<Personel> getPersoneller() {
		return personelRepository.findAll();
	}

	public Personel loadUserByUsername(String username) {
		return personelRepository.findByAdi(username).get();
	}
}

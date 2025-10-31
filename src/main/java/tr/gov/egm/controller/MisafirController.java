package tr.gov.egm.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tr.gov.egm.dto.GlobalResponseDTO;
import tr.gov.egm.dto.MisafirRequestDTO;
import tr.gov.egm.dto.MisafirResponseDTO;
import tr.gov.egm.entity.Misafir;
import tr.gov.egm.service.MisafirService;

@RestController
@RequestMapping("/api/v1/misafir")
public class MisafirController {

	@Autowired
	private MisafirService misafirService;

	@PostMapping("/list")
	public List<MisafirResponseDTO> getMisafirler(String otelId) {
		List<Misafir> misafirler = misafirService.getMisafirler(otelId);
		return misafirler.stream().map(m -> {
			MisafirResponseDTO dto = new MisafirResponseDTO();
			dto.setId(m.getId());
			dto.setAdi(m.getAdi());
			return dto;
		}).toList();
	}

	@PostMapping("/giris")
	public GlobalResponseDTO girisYap(@RequestBody MisafirRequestDTO dto) {
		misafirService.girisYap(dto.getMisafirId());
		return new GlobalResponseDTO("success", "0");
	}

	@PostMapping("/cikis")
	public GlobalResponseDTO cikisYap(@RequestBody MisafirRequestDTO dto) {
		misafirService.cikisYap(dto.getMisafirId());
		return new GlobalResponseDTO("success", "0");
	}

}

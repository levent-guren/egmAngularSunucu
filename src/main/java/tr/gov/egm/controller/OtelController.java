package tr.gov.egm.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tr.gov.egm.dto.GlobalResponseDTO;
import tr.gov.egm.dto.OtelRequestDTO;
import tr.gov.egm.dto.OtelResponseDTO;
import tr.gov.egm.entity.Otel;
import tr.gov.egm.service.OtelService;

@RestController
@RequestMapping("/api/v1/otel")
public class OtelController {

	@Autowired
	private OtelService otelService;

	@PostMapping("/list")
	public List<OtelResponseDTO> getOteller() {
		List<Otel> oteller = otelService.getOteller();
		return oteller.stream().map(o -> {
			OtelResponseDTO dto = new OtelResponseDTO();
			dto.setId(o.getId());
			dto.setAdi(o.getAdi());
			return dto;
		}).toList();
	}

	@PostMapping("/adi")
	public OtelResponseDTO getOtel(String adi) {
		return otelService.loadOtelByUsername(adi).map(o -> {
			OtelResponseDTO dto = new OtelResponseDTO();
			dto.setId(o.getId());
			dto.setAdi(o.getAdi());
			return dto;
		}).get();
	}

	@PostMapping("/sil")
	public GlobalResponseDTO getOtel(@RequestBody OtelRequestDTO dto) {
		otelService.otelSil(dto.getId());
		return new GlobalResponseDTO("success", "0");
	}

	@PostMapping("/guncelle")
	public GlobalResponseDTO otelGuncelle(@RequestBody OtelRequestDTO dto) {
		otelService.otelGuncelle(dto.getId(), dto.getAdi());
		return new GlobalResponseDTO("success", "0");
	}

}

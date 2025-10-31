package tr.gov.egm.entity;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

@Data
@Entity
public class Otel {
	@Id
	private String id;
	private String adi;
	@ManyToOne
	private Personel personel;
	@OneToMany(mappedBy = "otel")
	private List<Misafir> misafirler;
}

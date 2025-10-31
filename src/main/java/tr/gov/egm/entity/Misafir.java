package tr.gov.egm.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
@Entity
public class Misafir {
	@Id
	private String id;
	private String adi;
	@Column(columnDefinition = "TIMESTAMP")
	private LocalDateTime girisTarihi;
	@Column(columnDefinition = "TIMESTAMP")
	private LocalDateTime cikisTarihi;
	@ManyToOne
	private Otel otel;
}

package tr.gov.egm.util;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class OtelUser extends User {
	private static final long serialVersionUID = 8246173763472994148L;

	public OtelUser(String username, String password, Collection<? extends GrantedAuthority> authorities,
			List<String> otelId) {
		super(username, password, authorities);
		this.otelId = otelId;
	}

	private List<String> otelId;
}

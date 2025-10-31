package db.migration;

import java.sql.PreparedStatement;
import java.util.UUID;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_0_9__create_otel extends BaseJavaMigration {
	@Override
	public void migrate(Context context) throws Exception {

		try (PreparedStatement rol = context.getConnection()
				.prepareStatement("insert into otel values(?,?,select id from personel where adi = 'veli')")) {
			rol.setString(1, UUID.randomUUID().toString());
			rol.setString(2, "Büyük");
			rol.execute();
		}

	}

}

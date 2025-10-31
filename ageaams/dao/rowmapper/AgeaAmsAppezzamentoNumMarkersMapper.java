package it.lispa.sisco.amotori.job.ageaams.dao.rowmapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

@SuppressWarnings("rawtypes")
public class AgeaAmsAppezzamentoNumMarkersMapper implements RowMapper {

	/* (non-Javadoc)
	 * @see org.springframework.jdbc.core.RowMapper#mapRow(java.sql.ResultSet, int)
	 */
	@Override
	public Object mapRow(ResultSet rs, int line) throws SQLException {
		AgeaAmsAppezzamentoNumMarkersResultSetExtractor extractor = new AgeaAmsAppezzamentoNumMarkersResultSetExtractor();
		return extractor.extractData(rs);
	}

}

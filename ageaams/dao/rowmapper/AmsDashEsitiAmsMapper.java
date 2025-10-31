package it.lispa.sisco.amotori.job.ageaams.dao.rowmapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import it.lispa.sisco.amotori.job.ageaams.model.AmsDashEsitiAms;

public class AmsDashEsitiAmsMapper implements RowMapper<AmsDashEsitiAms> {

	/* (non-Javadoc)
	 * @see org.springframework.jdbc.core.RowMapper#mapRow(java.sql.ResultSet, int)
	 */
	@Override
	public AmsDashEsitiAms mapRow(ResultSet rs, int line) throws SQLException {
		AmsDashEsitiAmsResultSetExtractor extractor = new AmsDashEsitiAmsResultSetExtractor();
		return extractor.extractData(rs);
	}

}

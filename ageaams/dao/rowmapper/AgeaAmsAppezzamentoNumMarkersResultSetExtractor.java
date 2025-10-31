package it.lispa.sisco.amotori.job.ageaams.dao.rowmapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.ResultSetExtractor;

import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsAppezzamentoNumMarkers;


@SuppressWarnings("rawtypes")
public class AgeaAmsAppezzamentoNumMarkersResultSetExtractor  implements ResultSetExtractor{
	
	/* (non-Javadoc)
	 * @see org.springframework.jdbc.core.ResultSetExtractor#extractData(java.sql.ResultSet)
	 */
	public Object extractData(ResultSet rs) throws SQLException {
		AgeaAmsAppezzamentoNumMarkers appezzamentoNumMarkers = new AgeaAmsAppezzamentoNumMarkers();	

		appezzamentoNumMarkers.setIdAppeSIAN(Integer.valueOf(rs.getInt("IDAPPESIAN")));			
		appezzamentoNumMarkers.setNumeroMarkers(Integer.valueOf(rs.getInt("NUM_MARKERS")));	
		appezzamentoNumMarkers.setIdAppeOPR(rs.getString("IDAPPEOPR"));
		
		return appezzamentoNumMarkers;
	}

}

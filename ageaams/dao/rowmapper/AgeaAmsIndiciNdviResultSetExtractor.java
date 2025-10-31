package it.lispa.sisco.amotori.job.ageaams.dao.rowmapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Locale;

import org.springframework.jdbc.core.ResultSetExtractor;

import com.fasterxml.jackson.annotation.JsonFormat;

import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsAziendaDomanda;
import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsIndiciNdvi;


@SuppressWarnings("rawtypes")
public class AgeaAmsIndiciNdviResultSetExtractor  implements ResultSetExtractor{
	
	/* (non-Javadoc)
	 * @see org.springframework.jdbc.core.ResultSetExtractor#extractData(java.sql.ResultSet)
	 */
	public Object extractData(ResultSet rs) throws SQLException {
		
		AgeaAmsIndiciNdvi indici = new AgeaAmsIndiciNdvi();	

		SimpleDateFormat dtFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.ITALIAN);
		
		
		indici.setIdIndiciNdviAms(Long.valueOf(rs.getInt("ID_INDICI_NDVI_AMS")));
		
		if(rs.getString("CUAA") != null){
			indici.setCuaa(rs.getString("CUAA").toString());
		}		
		
		indici.setAnnoCampagna(Integer.valueOf(rs.getInt("ANNOCAMPAGNA")));
		
		indici.setIdAppeSian(Long.valueOf(rs.getInt("IDAPPESIAN")));

		if (rs.getTimestamp("DATAFOTO") != null) {
			indici.setDataFoto(dtFormatter.format(rs.getTimestamp("DATAFOTO")));
		}

		indici.setMedia(Double.valueOf(rs.getDouble("MEDIA")));	
		
		if (rs.getTimestamp("DATASCARICO") != null) {
			indici.setDataScarico(dtFormatter.format(rs.getTimestamp("DATASCARICO")));
		}
		
		return indici;
	}

}

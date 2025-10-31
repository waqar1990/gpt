package it.lispa.sisco.amotori.job.ageaams.dao.rowmapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Locale;

import org.springframework.jdbc.core.ResultSetExtractor;

import it.lispa.sisco.amotori.job.ageaams.model.AmsDashEsitiAms;


@SuppressWarnings("rawtypes")
public class AmsDashEsitiAmsResultSetExtractor  implements ResultSetExtractor{
	
	/* (non-Javadoc)
	 * @see org.springframework.jdbc.core.ResultSetExtractor#extractData(java.sql.ResultSet)
	 */
	public AmsDashEsitiAms extractData(ResultSet rs) throws SQLException {
		
		AmsDashEsitiAms amsDashEsitiAms = new AmsDashEsitiAms();	

		SimpleDateFormat dtFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.ITALIAN);
		
		if (rs.getString("ID") != null)
			amsDashEsitiAms.setId(Integer.valueOf(rs.getInt("ID")));
		
		if (rs.getString("ID_APPEZZAMENTO") != null)
			amsDashEsitiAms.setIdAppezzamento(rs.getString("ID_APPEZZAMENTO"));
		
		if (rs.getString("COD_REG_AIUTO") != null)
			amsDashEsitiAms.setCodRegAiuto(rs.getString("COD_REG_AIUTO"));
		
		amsDashEsitiAms.setIdDomanda(Integer.valueOf(rs.getInt("ID_DOMANDA")));
		
		if (rs.getString("CONFERMA_ESITO") != null) {
			amsDashEsitiAms.setConfermaEsito(rs.getString("CONFERMA_ESITO"));
		}
		
		amsDashEsitiAms.setEsitoBandiera(Integer.valueOf(rs.getInt("ESITO_BANDIERINA")));
		
		if (rs.getString("UTENTE") != null)
			amsDashEsitiAms.setUtente(rs.getString("UTENTE"));
		
		if (rs.getTimestamp("DATA_AGGIORNAMENTO") != null)
			amsDashEsitiAms.setDtAggiornamento(dtFormatter.format(rs.getTimestamp("DATA_AGGIORNAMENTO")));
		
		if (rs.getTimestamp("DATA_CARICAMENTO") != null)
			amsDashEsitiAms.setDtAggiornamento(dtFormatter.format(rs.getTimestamp("DATA_CARICAMENTO")));
		
		if (rs.getString("CUAA") != null)
			amsDashEsitiAms.setCuaa(rs.getString("CUAA"));		
		
		amsDashEsitiAms.setAnnoCamp(Integer.valueOf(rs.getInt("ANNO_CAMP")));
		
		if (rs.getString("ID_APPE_DETT_SIAN") != null)
			amsDashEsitiAms.setIdAppeDettSian(rs.getString("ID_APPE_DETT_SIAN"));
		
		if (rs.getString("MOTIVO_CAMBIAMENTO") != null) {
			amsDashEsitiAms.setMotivoCambiamento(rs.getString("MOTIVO_CAMBIAMENTO"));
		}
		
		if (rs.getTimestamp("DATA_INVIO") != null) {
			amsDashEsitiAms.setDtInvio(dtFormatter.format(rs.getTimestamp("DATA_INVIO")));
		}
		
		return amsDashEsitiAms;
	}

}

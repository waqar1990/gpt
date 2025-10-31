package it.lispa.sisco.amotori.job.ageaams.dao.rowmapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.ResultSetExtractor;
import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsAziendaDomanda;


@SuppressWarnings("rawtypes")
public class AgeaAmsAziendaDomandaResultSetExtractor  implements ResultSetExtractor{
	
	/* (non-Javadoc)
	 * @see org.springframework.jdbc.core.ResultSetExtractor#extractData(java.sql.ResultSet)
	 */
	public Object extractData(ResultSet rs) throws SQLException {
		AgeaAmsAziendaDomanda aziendaDomanda = new AgeaAmsAziendaDomanda();	

		if(rs.getString("RAGIONE_SOCIALE") != null){
			aziendaDomanda.setRagioneSociale(rs.getString("RAGIONE_SOCIALE"));
		}		
		if(rs.getString("ID_ATTO") != null){
			aziendaDomanda.setIdAtto(rs.getString("ID_ATTO"));
		}
		if(rs.getString("IDAPPEDETTOPR") != null){
			aziendaDomanda.setIdAppeDettOPR(rs.getString("IDAPPEDETTOPR"));
		}

		aziendaDomanda.setIdAppeDettSIAN(Integer.valueOf(rs.getInt("IDAPPEDETTSIAN")));

		if(rs.getString("IDAPPEOPR") != null){
			aziendaDomanda.setIdAppeOPR(rs.getString("IDAPPEOPR"));
		}

		aziendaDomanda.setIdAppeSIAN(Integer.valueOf(rs.getInt("IDAPPESIAN")));			

		if(rs.getString("CODREGIMEDIAIUTO") != null){
			aziendaDomanda.setCodRegimeDiAiuto(rs.getString("CODREGIMEDIAIUTO"));		
		}
		
		if(rs.getString("TIPO_CALCOLO") != null){
			aziendaDomanda.setTipoCalcolo(rs.getString("TIPO_CALCOLO"));		
		}
		
		aziendaDomanda.setSuperficie(Double.valueOf(rs.getDouble("SUPERFICIE")));
		
		//CODICE_SEDE, DESCRIZIONE_SEDE, CODICE_ENTE, DESCRIZIONE_ENTE
		
		if(rs.getString("CODICE_SEDE") != null){
			aziendaDomanda.setCodiceSede(rs.getString("CODICE_SEDE"));
		}
		
		if(rs.getString("DESCRIZIONE_SEDE") != null){
			aziendaDomanda.setDescrizioneSede(rs.getString("DESCRIZIONE_SEDE"));
		}
		
		if(rs.getString("CODICE_ENTE") != null){
			aziendaDomanda.setCodiceEnte(rs.getString("CODICE_ENTE"));
		}
		
		if(rs.getString("DESCRIZIONE_ENTE") != null){
			aziendaDomanda.setDescrizioneEnte(rs.getString("DESCRIZIONE_ENTE"));
		}
		
		return aziendaDomanda;
	}

}

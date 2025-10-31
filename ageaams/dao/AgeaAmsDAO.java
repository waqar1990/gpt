package it.lispa.sisco.amotori.job.ageaams.dao;

import java.util.ArrayList;
import java.util.List;

import it.lispa.sisco.amotori.exceptions.AmotoriException;
import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsAppezzamentoNumMarkers;
import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsAziendaDomanda;
import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsIndiciNdvi;
import it.lispa.sisco.amotori.job.ageaams.model.AmsDashEsitiAms;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Appezzamenti;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Azienda;
import it.lispa.sisco.amotori.job.ageaams.model.ws.IndiciNdvi;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Layers;
import it.lispa.sisco.asset.dbmanager.ConnectionInterface;

public interface AgeaAmsDAO {
		
	String GET_AGEA_AMS_AZIENDA_SEQUENCE = "SELECT SQ_AGEA_AMS_AZIENDA.NEXTVAL FROM DUAL";
	
	String GET_AGEA_AMS_APPEZZAMENTI_SEQUENCE = "SELECT SQ_AGEA_AMS_APPEZZAMENTI.NEXTVAL FROM DUAL";
	
	String GET_AGEA_AMS_LAYER_SEQUENCE = "SELECT SQ_AGEA_AMS_LAYER_SEGMENTAZ.NEXTVAL FROM DUAL";
	
	String GET_AGEA_AMS_DOMANDE_SEQUENCE = "SELECT SQ_AGEA_AMS_DOMANDE.NEXTVAL FROM DUAL";
	
	String GET_AGEA_AMS_MARKER_SEQUENCE = "SELECT SQ_AGEA_AMS_MARKER.NEXTVAL FROM DUAL";
	
	String INSERT_AGEA_AMS_AZIENDA = "INSERT INTO AGEA_AMS_AZIENDA(ID_AZI_AMS,"
			+"ANNOCAMP,"
			+"TIPOCALCOLO,"
			+"CUAA,"
			+"IDATTO,"
			+"DATA_RICHIESTA_SCARICO) "
			+"VALUES (?,?,?,?,?,SYSDATE)";
	
	String INSERT_AGEA_AMS_APPEZZAMENTI = "INSERT INTO AGEA_AMS_APPEZZAMENTI(ID_APPEZZAMENTI_AMS,"
			+"ID_AZI_AMS, "
			+"IDAPPESIAN, "
			+"IDAPPEOPR, "
			+"IDAPPEDETTSIAN, "
			+"IDAPPEDETTOPR, "
			+"TIPOCALCOLO, "
			+"ANNO_CAMPAGNA) "
			+"VALUES (?,?,?,?,?,?,?,?)";
	
	String INSERT_AGEA_AMS_MARKER = "INSERT INTO AGEA_AMS_MARKER(ID_MARKER_AMS,"
			+ "ID_APPEZZAMENTI_AMS,"
			+ "TIPOMARKER,"
			+ "ESITOMARKER,"
			+ "PERCAFFIDABILITA,"
			+ "DATACALCOLO, "
			+ "ANNO_CAMPAGNA,"
			+ "CR_CODICEMACRO,"
			+ "CR_CODICEFAMIGLIA,"
			+ "CR_CODICECOLTURA,"
			+ "PR_PERCINERBITA,"
			+ "PR_PERCNONINERBITA,"
			+ "PR_PERCNONDEFINITA ) "
			+ "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";

	String INSERT_AGEA_AMS_DATEFOTO = "INSERT INTO AGEA_AMS_DATEFOTO(ID_AGEA_AMS_DATEFOTO,"
			+ "ID_MARKER_AMS,"
			+ "DATAFOTO) "
			+ "VALUES (SQ_AGEA_AMS_DATEFOTO.NEXTVAL,?,?)";
	
	String INSERT_AGEA_AMS_FLAG = "INSERT INTO AGEA_AMS_FLAG(ID_FLAG_AMS,"
			+"ID_APPEZZAMENTI_AMS,"
			+"CODREGIMEDIAIUTO,"
			+"ESITOFLAG,"
			+"MOTIVAZIONE, "
			+"ANNO_CAMPAGNA) "
			+"VALUES (SQ_AGEA_AMS_FLAG.NEXTVAL,"
			+"?,?,?,?,?)";

	String INSERT_AGEA_AMS_RESPONSE = "DECLARE PRAGMA AUTONOMOUS_TRANSACTION; BEGIN " 
			+ "INSERT INTO AGEA_AMS_RESPONSE (ID_AGEA_AMS_RESPONSE, "
			+ "ID_ESITO, "
			+ "CUAA,"
			+ "DATA_INVIO, "
			+ "COD_RET, "
			+ "SERVICE_NAME, "
			+ "REQUEST_STRING, "
			+ "REQUEST_BODY, "
			+ "RESPONSE_JSON, "
			+ "ANNO_CAMPAGNA) "
			+ "VALUES (SQ_AGEA_AMS_RESPONSE.NEXTVAL, "
			+ "?,?,SYSDATE,?,?,?,?,?,?); "
			+ "COMMIT; EXCEPTION WHEN OTHERS THEN ROLLBACK; END; ";
	
	String DELETE_AGEA_AMS_LAYER = "DELETE FROM AGEA_AMS_LAYER_SEGMENTAZIONE";
	
	String INSERT_AGEA_AMS_LAYER = "INSERT INTO AGEA_AMS_LAYER_SEGMENTAZIONE(ID_AGEA_AMS_LAYER_SEGMENTAZ,"
			+"NOME_LAYER,"
			+"DATA_INIZIO,"
			+"DATA_FINE,"
			+"DATA_RICHIESTA_SCARICO) "
			+"VALUES (?,?,?,?,SYSDATE)";
	
	String INSERT_AGEA_AMS_DOMANDE = "INSERT INTO AGEA_AMS_DOMANDE(ID_DOMANDA_AMS,"
			+"ID_AZI_AMS, "
			+"IdAtto, "
			+"Settore, "
			+"ANNO_CAMPAGNA, "
			+"CODICEDOMANDAOPR ) "
			+"VALUES (?,?,?,?,?,?)";
	
	String GET_AGEA_AMS_AMSDASH = "SELECT ID_ATTO, RAGIONE_SOCIALE, IDAPPESIAN, IDAPPEOPR, IDAPPEDETTSIAN, IDAPPEDETTOPR, CODREGIMEDIAIUTO, TIPO_CALCOLO, SUPERFICIE"
								 +" ,CODICE_SEDE, DESCRIZIONE_SEDE, CODICE_ENTE, DESCRIZIONE_ENTE "
								 +" FROM V_AGEA_AMS_AMSDASH "			
								 +" WHERE ID_AZI_AMS = ? "
								 +" ORDER BY ID_ATTO, IDAPPESIAN, IDAPPEOPR, IDAPPEDETTSIAN, IDAPPEDETTOPR, CODREGIMEDIAIUTO ";
	
	String GET_AMS_APPEZZAMENTI = "SELECT DISTINCT AP.IDAPPESIAN, AP.IDAPPEOPR, COUNT(MK.ID_MARKER_AMS) as NUM_MARKERS "
			+ " FROM AGEA_AMS_APPEZZAMENTI AP "
			+ " LEFT JOIN AGEA_AMS_MARKER MK ON (MK.ID_APPEZZAMENTI_AMS = AP.ID_APPEZZAMENTI_AMS) "
			+ " WHERE AP.ID_AZI_AMS IN ( SELECT MAX(ID_AZI_AMS) "
			+ "							 FROM AGEA_AMS_AZIENDA "
			+ " 						 WHERE CUAA = ? AND ANNOCAMP=? ) "
			+ " GROUP BY AP.IDAPPESIAN, AP.IDAPPEOPR "
			+ " ORDER BY AP.IDAPPESIAN ";	
	
	String INSERT_AGEA_AMS_INDICI_NDVI = "INSERT INTO AGEA_AMS_INDICI_NDVI(ID_INDICI_NDVI_AMS,"
			+" CUAA,"
			+" ANNOCAMPAGNA,"
			+" IDAPPESIAN, "
			+" DATAFOTO, "
			+" MEDIA, "
			+" datascarico ) "
			+"VALUES (SQ_AGEA_AMS_INDICI_NDVI.NEXTVAL,"
			+ "?,?,?,?,?,?)";
	
	String GET_AGEA_AMS_INDICI_NDVI = "SELECT ID_INDICI_NDVI_AMS,"
			+" CUAA,"
			+" ANNOCAMPAGNA,"
			+" IDAPPESIAN, "
			+" DATAFOTO, "
			+" MEDIA, "
			+" datascarico "
			+" FROM AGEA_AMS_INDICI_NDVI ";
	
	String GET_AGEA_AMS_INDICI_NDVI_ULTIMA_DATA = " select "
			+" ID_INDICI_NDVI_AMS, "
			+" CUAA, "
			+" ANNOCAMPAGNA, "
			+" IDAPPESIAN, "
			+" DATAFOTO, "
			+" MEDIA, "
			+" datascarico "
			+" from agea_ams_indici_ndvi  "
			+" where datascarico is not null "
			+" and datascarico = (select max(datascarico) "
			+" from agea_ams_indici_ndvi where CUAA= ? and ANNOCAMPAGNA= ? and IDAPPESIAN= ? ) "
			+" and CUAA= ? " 
			+" and ANNOCAMPAGNA= ? " 
			+" and IDAPPESIAN= ? " ;
	
	String DELETE_AGEA_AMS_INDICI_NDVI = "DELETE FROM AGEA_AMS_INDICI_NDVI "
										+" WHERE CUAA = ? AND ANNOCAMPAGNA = ? AND IDAPPESIAN = ? ";
	
	String GET_AMS_DASH_ESITI_AMS_DA_INVIARE = "SELECT ID,"
			+" ID_APPEZZAMENTO,"
			+" COD_REG_AIUTO,"
			+" ID_DOMANDA, "
			+" CONFERMA_ESITO, "
			+" ESITO_BANDIERINA, "
			+" UTENTE, "
			+" DATA_AGGIORNAMENTO, "
			+" DATA_CARICAMENTO, "
			+" CUAA, "
			+" ANNO_CAMP, "
			+" ID_APPE_DETT_SIAN, "
			+" MOTIVO_CAMBIAMENTO, "
			+" DATA_INVIO "
			+" FROM amsdash_esiti_ams "
			+" where CUAA = ? AND ANNO_CAMP = ? AND DATA_INVIO is null";
	
	String GET_AMS_DASH_ESITI_AMS_ELENCO_CUAA_ANNOCAMP = "SELECT DISTINCT CUAA, ANNO_CAMP "
			+" FROM amsdash_esiti_ams "
			+" where DATA_INVIO is null";
	
	String GET_AMS_DASH_ESITI_AMS_ELENCO_CUAA_1 = "SELECT ID,"
			+" ID_APPEZZAMENTO,"
			+" COD_REG_AIUTO,"
			+" ID_DOMANDA, "
			+" CONFERMA_ESITO, "
			+" ESITO_BANDIERINA, "
			+" UTENTE, "
			+" DATA_AGGIORNAMENTO, "
			+" DATA_CARICAMENTO, "
			+" CUAA, "
			+" ANNO_CAMP, "
			+" ID_APPE_DETT_SIAN, "
			+" MOTIVO_CAMBIAMENTO, "
			+" DATA_INVIO "
			+" FROM amsdash_esiti_ams "
			+" where DATA_INVIO is null";
	
	String UPD_AMS_DASH_ESITI_AMS = "Update amsdash_esiti_ams g SET g.DATA_INVIO = SYSDATE "
			+ " WHERE g.id= ? AND DATA_INVIO is null ";
	
	String GET_V_AGEA_AMS_SUPERFICI = "SELECT TO_CHAR(IDAPPEDETTOPR) IDAPPEDETTOPR "
			+ " FROM V_AGEA_AMS_SUPERFICI "
			+ " WHERE CUAA =? AND ANNO_CAMPAGNA = ? "
			+ " MINUS "
			+ " SELECT TO_CHAR(AP.IDAPPEDETTOPR) IDAPPEDETTOPR "
			+ " FROM AGEA_AMS_APPEZZAMENTI AP "
			+ " LEFT OUTER JOIN AGEA_AMS_AZIENDA AZ ON AP.ID_AZI_AMS = AZ.ID_AZI_AMS "
			+ " WHERE AZ.ID_AZI_AMS = ?";
	
	long insertAgeaAmsAzienda (Long idEsito, Azienda azienda, ConnectionInterface con) throws AmotoriException;

	int insertAgeaAmsAppezzamenti(Long idEsito, ArrayList<Appezzamenti> appez, String tipoCalcolo, long idAziAms, ConnectionInterface con, int annoCampagna) throws AmotoriException;
	
	boolean insertAgeaAmsResponse (Long idEsito, String cuaa, String codRet, String serviceName, String requestString, String requestBody, String responseString, ConnectionInterface con, int annoCampagna) throws AmotoriException;

	boolean insertAgeaAmsLayers (Long idEsito, Layers layers, ConnectionInterface con) throws AmotoriException;
	
	List<AgeaAmsAziendaDomanda> getDatiAziendaDomanda(long id_azi_ams,  ConnectionInterface con) throws AmotoriException;
	
	List<AgeaAmsAppezzamentoNumMarkers> getAppezzamentiByCUAA(String cuaa, String annoCampagna,  ConnectionInterface con) throws AmotoriException;
		
	List<AgeaAmsIndiciNdvi> getUltimoScaricoIndiciNdvi(String callId, String cuaa, int annoCampagna, long idAppeSIAN, ConnectionInterface con) throws AmotoriException;
	
	boolean insertAgeaAmsIndiciNDVI(IndiciNdvi indiciNdvi, String cuaa, int annoCampagna, long idAppeSIAN, ConnectionInterface con) throws AmotoriException;

	List<AmsDashEsitiAms> getAmsdashEsitiNonInviati(Boolean isForElencoCuaa, String cuaa, String annoCampagna, ConnectionInterface con) throws AmotoriException;

	void saveDataInvioForAmsdashEsiti(List<Integer> lstId, ConnectionInterface con) throws AmotoriException;
	
	List<String> getAppezzamentiMancantiByCUAA(String cuaa, String annoCampagna, long idAziAms, ConnectionInterface con) throws AmotoriException;
}

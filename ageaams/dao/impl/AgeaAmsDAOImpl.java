package it.lispa.sisco.amotori.job.ageaams.dao.impl;

import java.sql.Date;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.apache.log4j.Logger;
import org.aspectj.apache.bcel.generic.Type;
import org.springframework.jdbc.core.JdbcTemplate;

import it.lispa.sisco.amotori.exceptions.AmotoriException;
import it.lispa.sisco.amotori.job.ageaams.dao.AgeaAmsDAO;
import it.lispa.sisco.amotori.job.ageaams.dao.rowmapper.AgeaAmsAppezzamentoNumMarkersMapper;
import it.lispa.sisco.amotori.job.ageaams.dao.rowmapper.AgeaAmsAziendaDomandaMapper;
import it.lispa.sisco.amotori.job.ageaams.dao.rowmapper.AgeaAmsIndiciNdviMapper;
import it.lispa.sisco.amotori.job.ageaams.dao.rowmapper.AmsDashEsitiAmsMapper;
import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsAppezzamentoNumMarkers;
import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsAziendaDomanda;

import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsIndiciNdvi;
import it.lispa.sisco.amotori.job.ageaams.model.AmsDashEsitiAms;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Appezzamenti;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Azienda;
import it.lispa.sisco.amotori.job.ageaams.model.ws.DateFoto;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Domande;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Flag;
import it.lispa.sisco.amotori.job.ageaams.model.ws.IndiciNdvi;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Layer;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Layers;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Marker;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Ndvi;
import it.lispa.sisco.asset.dbmanager.ConnectionInterface;
import it.lispa.sisco.asset.exception.ConnectionException;

public class AgeaAmsDAOImpl implements AgeaAmsDAO{

	/** The Constant LOGGER. */
	private static final Logger LOGGER  =  Logger.getLogger(AgeaAmsDAOImpl.class.getName());

	/** The Constant CLASS_NAME. */
	private static final String CLASS_NAME = "AgeaAmsDAOImpl";
	
	/** The Constant QUERY. */
	private static final String QUERY = " query: "; 

	/** The Constant PARAMS. */
	private static final String PARAMS = " params: ";

	@Override
	public long insertAgeaAmsAzienda(Long idEsito, Azienda azienda, ConnectionInterface con) throws AmotoriException {
		String nomeMetodo = "AgeaAmsDAOImpl[insertAgeaAmsAzienda] ";
		String errorMessage = nomeMetodo+"Errore durante il salvataggio dei dati AMS dell'azienda: ";				
		long idAziAms = 0;		
		
		try {						
			//Inserisco l'azienda
			JdbcTemplate sql = new JdbcTemplate(con.getDataSource());										
			idAziAms = sql.queryForObject(AgeaAmsDAO.GET_AGEA_AMS_AZIENDA_SEQUENCE, Long.class);
					
			int[] types = new int[] { Types.BIGINT, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.BIGINT };
			Object[] params = new Object[] { idAziAms, azienda.getAnnoCamp(), azienda.getTipoCalcolo(), azienda.getCuaa(), azienda.getIdAtto() };			

			LOGGER.debug(nomeMetodo + " INSERT AZIENDA AMS: " + AgeaAmsDAO.INSERT_AGEA_AMS_AZIENDA);
			sql.update(AgeaAmsDAO.INSERT_AGEA_AMS_AZIENDA, params, types);
			
			//se presenti, inserisco le domande dell'azienda
			if(null != azienda.getDomande()) {							
				long idDomandaAms = 0;
				int[] domandeTypes = new int[] { Types.BIGINT, Types.BIGINT, Types.BIGINT, Types.VARCHAR, Types.INTEGER, Types.VARCHAR};	
				
				for(Domande dom : azienda.getDomande()) {
					sql = new JdbcTemplate(con.getDataSource());
					
					idDomandaAms = sql.queryForObject(AgeaAmsDAO.GET_AGEA_AMS_DOMANDE_SEQUENCE, Long.class);
					
					Object[] domandeParams = new Object[] { idDomandaAms, idAziAms, dom.getIdAtto(), dom.getSettore(), Integer.parseInt(azienda.getAnnoCamp()), dom.getCodiceDomandaOPR()};
					
					LOGGER.warn(nomeMetodo + " INSERT DOMANDE AMS: " + AgeaAmsDAO.INSERT_AGEA_AMS_DOMANDE);
					sql.update(AgeaAmsDAO.INSERT_AGEA_AMS_DOMANDE, domandeParams, domandeTypes);
				}
			}
			
			//se presenti, inserisco gli appezzamenti dell'azienda
			if(null != azienda.getAppezzamenti()) {						
				this.insertAgeaAmsAppezzamenti(idEsito, azienda.getAppezzamenti(), azienda.getTipoCalcolo(), idAziAms, con, Integer.parseInt(azienda.getAnnoCamp()));
			}

		} catch (Exception e) {
			tracciaEccezione(errorMessage, e);
		}
				
		return idAziAms;
	}

	@Override
	public int insertAgeaAmsAppezzamenti(Long idEsito, ArrayList<Appezzamenti> appez, String tipoCalcolo, long idAziAms, ConnectionInterface con, int annoCampagna) throws AmotoriException {
		String nomeMetodo = "AgeaAmsDAOImpl[insertAgeaAmsAppezzamento] ";
		String errorMessage = nomeMetodo+"Errore durante il salvataggio dei dati AMS dell'azienda: ";					
		int cntAppez = 0;
		
		try {						
			//Inserisco l'azienda
			JdbcTemplate sql = new JdbcTemplate(con.getDataSource());										
			
			//se presenti, inserisco gli appezzamenti dell'azienda
			if(null != appez) {							
				long idAppezzAms = 0;
				int[] appezzamentiTypes = new int[] { Types.BIGINT, Types.BIGINT, Types.BIGINT, Types.VARCHAR, 
													Types.BIGINT, Types.VARCHAR, Types.VARCHAR, Types.INTEGER};	
				for(Appezzamenti app : appez) {
					//sql = new JdbcTemplate(con.getDataSource());
					cntAppez +=1;
					
					if( (app.getTipoCalcolo()==null) || ("".equals(app.getTipoCalcolo())) ){
						app.setTipoCalcolo(tipoCalcolo);
					}
					
					idAppezzAms = sql.queryForObject(AgeaAmsDAO.GET_AGEA_AMS_APPEZZAMENTI_SEQUENCE, Long.class);
					
					Object[] appezzamentiParams = new Object[] { idAppezzAms, idAziAms, app.getIdAppeSIAN(), app.getIdAppeOPR(), 
																 app.getIdAppeDettSIAN(), app.getIdAppeDettOPR(), app.getTipoCalcolo(), annoCampagna};
					
					LOGGER.warn(nomeMetodo + " INSERT APPEZZAMENTI AMS: " + AgeaAmsDAO.INSERT_AGEA_AMS_APPEZZAMENTI);
					sql.update(AgeaAmsDAO.INSERT_AGEA_AMS_APPEZZAMENTI, appezzamentiParams, appezzamentiTypes);
					
					//se presenti, inserisco i Markers dell'appezzamento
					if(null != app.getMarkers()) {
						long idMarkerAms = 0;
						int[] markersTypes = new int[] { Types.BIGINT, Types.BIGINT, Types.VARCHAR, Types.BIGINT, 
														 Types.BIGINT, Types.VARCHAR, Types.INTEGER,
														 Types.VARCHAR, Types.VARCHAR, Types.VARCHAR,
														 Types.DOUBLE, Types.DOUBLE, Types.DOUBLE
														};	
						
						for(Marker marker : app.getMarkers()) {
							//sql = new JdbcTemplate(con.getDataSource());
							
							idMarkerAms = sql.queryForObject(AgeaAmsDAO.GET_AGEA_AMS_MARKER_SEQUENCE, Long.class);
							
							Object[] markersParams = new Object[] { idMarkerAms, idAppezzAms, marker.getTipoMarker(), marker.getEsitoMarker(), 
																	marker.getPercAffidabilita(), marker.getDataCalcolo(), annoCampagna,
																	(marker.getColturaRilevata() == null ? null : marker.getColturaRilevata().getCodiceMacro()), 
																	(marker.getColturaRilevata() == null ? null : marker.getColturaRilevata().getCodiceFamiglia()),
																	(marker.getColturaRilevata() == null ? null : marker.getColturaRilevata().getCodiceColtura()),
																	(marker.getPercentualiRilevate() == null ? null : marker.getPercentualiRilevate().getPercentualeInerbita()),
																	(marker.getPercentualiRilevate() == null ? null : marker.getPercentualiRilevate().getPercentualeNonInerbita()),
																	(marker.getPercentualiRilevate() == null ? null : marker.getPercentualiRilevate().getPercentualeNonDefinita())};
							
							LOGGER.warn(nomeMetodo + " INSERT MARKERS AMS: " + AgeaAmsDAO.INSERT_AGEA_AMS_MARKER);
							sql.update(AgeaAmsDAO.INSERT_AGEA_AMS_MARKER, markersParams, markersTypes);
							
							//se presenti, inserisco le dateFoto
							if(null != marker.getDateFoto()) {
								
								int[] datefotoTypes = new int[] { Types.BIGINT, Types.VARCHAR};	
								
								for(DateFoto dataFoto :  marker.getDateFoto()) {
									//sql = new JdbcTemplate(con.getDataSource());
									
									Object[] datefotoParams = new Object[] { idMarkerAms, dataFoto.getData()};
									
									LOGGER.warn(nomeMetodo + " INSERT DATEFOTO AMS: " + AgeaAmsDAO.INSERT_AGEA_AMS_DATEFOTO);
									sql.update(AgeaAmsDAO.INSERT_AGEA_AMS_DATEFOTO, datefotoParams, datefotoTypes);
								}
							}
						}
					}
					
					//se presenti, inserisco i Flags dell'appezzamento
					if(null != app.getFlags()) {
						
						int[] flagsTypes = new int[] { Types.BIGINT, Types.VARCHAR, Types.BIGINT, Types.VARCHAR, Types.INTEGER};	
						for(Flag flags : app.getFlags()) {
							//sql = new JdbcTemplate(con.getDataSource());
							
							Object[] flagsParams = new Object[] { idAppezzAms, flags.getCodRegimeDiAiuto(), flags.getEsitoFlag(), flags.getMotivazione(), annoCampagna};
							
							LOGGER.warn(nomeMetodo + " INSERT FLAGS AMS: " + AgeaAmsDAO.INSERT_AGEA_AMS_FLAG);
							sql.update(AgeaAmsDAO.INSERT_AGEA_AMS_FLAG, flagsParams, flagsTypes);
						}
					}
				}
			}

		} catch (Exception e) {
			tracciaEccezione(errorMessage, e);
		}
				
		return cntAppez;
	}
	
	private void tracciaEccezione(String errorMessage, Exception e) throws AmotoriException {
		String message = e.getMessage();
		if(null != e.getCause())  message = e.getCause().getMessage();
		LOGGER.error(errorMessage+message,e);
		
		if(e instanceof AmotoriException) throw (AmotoriException) e;
		
		throw new AmotoriException(message, e);
	}

	@Override
	public boolean insertAgeaAmsResponse(Long idEsito, String cuaa, String codRet, String serviceName, String requestString, String requestBody, String responseString, ConnectionInterface con, int annoCampagna) throws AmotoriException {
		
		String nomeMetodo = CLASS_NAME + " - [insertAgeaAmsResponse] ";
		String errorMessage = nomeMetodo + "Errore inserimento response";
		try {

			JdbcTemplate ins = new JdbcTemplate(con.getDataSource());
			
			Object[] params = new Object[] { idEsito, cuaa, codRet, serviceName, 
											requestString, requestBody, 
											responseString, annoCampagna};
			
			int[] types = new int[] { Types.BIGINT, Types.VARCHAR, Types.VARCHAR,
									  Types.VARCHAR, Types.VARCHAR, Types.VARCHAR,
									  Types.VARCHAR, Types.INTEGER
									};

			LOGGER.warn(nomeMetodo + QUERY + INSERT_AGEA_AMS_RESPONSE);
			LOGGER.warn(nomeMetodo + PARAMS + Arrays.toString(params));
			ins.update(INSERT_AGEA_AMS_RESPONSE, params, types);

		} catch (Exception e) {
			LOGGER.error(errorMessage + e.getMessage(), e);
			throw new AmotoriException(e);
		}
		
		return true;
	}

	@Override
	public boolean insertAgeaAmsLayers(Long idEsito, Layers layers, ConnectionInterface con) throws AmotoriException {
		String nomeMetodo = "AgeaAmsDAOImpl[insertAgeaAmsLayers] ";
		String errorMessage = nomeMetodo+"Errore durante il salvataggio dei dati AMS dei layers: ";				
	
		try {						

			//se presenti, elimino i layers precedenti ed inserisco i nuovi
			if( (null != layers) && (null != layers.getLayers()) && (layers.getLayers().size()>0) ) {
				
				JdbcTemplate sql = new JdbcTemplate(con.getDataSource());										

				LOGGER.warn(nomeMetodo + " DELETE LAYER AMS: " + AgeaAmsDAO.DELETE_AGEA_AMS_LAYER);
				sql.update(AgeaAmsDAO.DELETE_AGEA_AMS_LAYER);
				
				int idLayer = 0;
				int[] types = new int[] { Types.BIGINT, Types.VARCHAR, Types.DATE, Types.DATE};	
				
				for(Layer layer : layers.getLayers()) {
					sql = new JdbcTemplate(con.getDataSource());
					
					idLayer = sql.queryForObject(AgeaAmsDAO.GET_AGEA_AMS_LAYER_SEQUENCE, Integer.class);
					
					Object[] params = new Object[] { idLayer, layer.getNomeLayer(), layer.getDataInizio(), layer.getDataFine()};
					
					LOGGER.warn(nomeMetodo + " INSERT LAYER AMS: " + AgeaAmsDAO.INSERT_AGEA_AMS_LAYER);
					sql.update(AgeaAmsDAO.INSERT_AGEA_AMS_LAYER, params, types);
					
				}
			}

		} catch (Exception e) {
			tracciaEccezione(errorMessage, e);
		}
				
		return true;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public List<AgeaAmsAziendaDomanda> getDatiAziendaDomanda(long id_azi_ams,  ConnectionInterface con) throws AmotoriException {
		String nomeMetodo = "AgeaAmsDAOImpl[getDatiForAmsDash] ";
		String errorMessage = nomeMetodo+"Errore durante il recupero dei dati AMS da inviare ad AMSDASH: ";					
		LOGGER.debug("Start - "+nomeMetodo+"  id_azi_ams:" + id_azi_ams );
		
		List<AgeaAmsAziendaDomanda> lstAziendaDomanda = new ArrayList<>();
		
		try {
			JdbcTemplate select = new JdbcTemplate(con.getDataSource());
			lstAziendaDomanda = select.query(AgeaAmsDAO.GET_AGEA_AMS_AMSDASH, new Object[] {id_azi_ams}, new AgeaAmsAziendaDomandaMapper());
			
		} catch (Exception e) {
			tracciaEccezione(errorMessage, e);
		}
		
		return lstAziendaDomanda;
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public List<AgeaAmsAppezzamentoNumMarkers> getAppezzamentiByCUAA(String cuaa, String annoCampagna,  ConnectionInterface con) throws AmotoriException {
		String nomeMetodo = "AgeaAmsDAOImpl[getAppezzamentiByCUAA] ";
		String errorMessage = nomeMetodo+"Errore durante il recupero degli appezzamenti tramite cuaa ed anno campagna: ";					
		LOGGER.debug("Start - "+nomeMetodo+"  cuaa:" + cuaa + " - anno campagna: " + annoCampagna);
		
		List<AgeaAmsAppezzamentoNumMarkers> lstAppezzamenti = new ArrayList<>();
		
		try {
			JdbcTemplate select = new JdbcTemplate(con.getDataSource());						
			lstAppezzamenti = select.query(AgeaAmsDAO.GET_AMS_APPEZZAMENTI,new Object[] {cuaa, annoCampagna}, new AgeaAmsAppezzamentoNumMarkersMapper());
			
		
			
		} catch (Exception e) {
			tracciaEccezione(errorMessage, e);
		}
		
		return lstAppezzamenti;
	}
	
	@Override
	public boolean insertAgeaAmsIndiciNDVI(IndiciNdvi indiciNdvi, String cuaa, int annoCampagna, long idAppeSIAN, ConnectionInterface con) throws AmotoriException {
		String nomeMetodo = "AgeaAmsDAOImpl[insertAgeaAmsIndiciNDVI] ";
		String errorMessage = nomeMetodo+"Errore durante il salvataggio degli Indici NDVI: ";				
	
		try {						

			//se presenti, elimino gli indici precedenti, per la tripletta CUAA, ANNOCAMPAGNA, IDAPPESIAN ed inserisco i nuovi
			if( (null != indiciNdvi) && (null != indiciNdvi.getNdvi()) && (indiciNdvi.getNdvi().size()>0) ) {
				
				JdbcTemplate sql = new JdbcTemplate(con.getDataSource());										

				Object[] params = new Object[] { cuaa, annoCampagna, idAppeSIAN };
				
				int[] types = new int[] { Types.VARCHAR, Types.BIGINT, Types.BIGINT };

				LOGGER.warn(nomeMetodo + " DELETE INDICI NDVI: " + AgeaAmsDAO.DELETE_AGEA_AMS_INDICI_NDVI + " | Params: " + params);
				sql.update(AgeaAmsDAO.DELETE_AGEA_AMS_INDICI_NDVI, params, types);
				
				int idLayer = 0;
				types = new int[] { Types.VARCHAR, Types.BIGINT, Types.BIGINT, Types.DATE, Types.DOUBLE, Types.DATE};	
				
				for(Ndvi ndvi : indiciNdvi.getNdvi()) {
					sql = new JdbcTemplate(con.getDataSource());
					SimpleDateFormat dtFormatter = new SimpleDateFormat("yyyy-MM-dd", Locale.ITALIAN);
					Date d = new Date(System.currentTimeMillis());
					params = new Object[] { cuaa, annoCampagna, idAppeSIAN, ndvi.getData(), ndvi.getMedia(), dtFormatter.format(d).toString() };
					
					LOGGER.warn(nomeMetodo + " INSERT INDICI NDVI: " + AgeaAmsDAO.INSERT_AGEA_AMS_INDICI_NDVI);
					sql.update(AgeaAmsDAO.INSERT_AGEA_AMS_INDICI_NDVI, params, types);
					
				}
			}

		} catch (Exception e) {
			tracciaEccezione(errorMessage, e);
		}
				
		return true;
	}

	@SuppressWarnings({ "unchecked"})
	@Override
	public List<AgeaAmsIndiciNdvi> getUltimoScaricoIndiciNdvi(String callId, String cuaa, int annoCampagna, long idAppeSIAN, ConnectionInterface con) throws AmotoriException{
		
		List<AgeaAmsIndiciNdvi> ultimoScarico = null;
		String nomeMetodo = "AgeaAmsDAOImpl[getUltimoScaricoIndiciNdvi] ";
		String errorMessage = nomeMetodo+"Errore durante  il recupero dell'ultimo scarico degli Ndvi: ";					
		LOGGER.info(nomeMetodo);
		try {
			String query = AgeaAmsDAO.GET_AGEA_AMS_INDICI_NDVI_ULTIMA_DATA;
	
			Object[] params = new Object[] { cuaa, annoCampagna, idAppeSIAN, cuaa, annoCampagna, idAppeSIAN};
			int[] types = new int[] { Types.VARCHAR, Types.INTEGER, Types.BIGINT, Types.VARCHAR, Types.INTEGER, Types.BIGINT};
			
			LOGGER.info("La query per la ricerca dell'ultimo scarico del cuaa: "+cuaa+", annoCampagna: "+annoCampagna+", idAppeSian: "+idAppeSIAN+" e' :- "+query);
			JdbcTemplate select = new JdbcTemplate(con.getDataSource());						
			ultimoScarico = select.query(query, params, types, new AgeaAmsIndiciNdviMapper());
		
		} catch (Exception e) {
			tracciaEccezione(errorMessage, e);
		}
		
		return ultimoScarico;
	}
	
	@Override
	public List<AmsDashEsitiAms> getAmsdashEsitiNonInviati(Boolean isForElencoCuaa, String cuaa, String annoCampagna,  ConnectionInterface con) throws AmotoriException {
		String nomeMetodo = "AgeaAmsDAOImpl[getAmsdashEsitiNonInviati] ";
		String errorMessage = nomeMetodo+"Errore durante il recupero dei AmsdashEsitiAms da inviare aSian: ";					
		LOGGER.debug("Start - "+nomeMetodo+"  cuaa:" + cuaa + " anno Campagna: " + annoCampagna );
		
		List<AmsDashEsitiAms> lstAmsDashEsitiAms = new ArrayList<>();
		String query = null;		
		List<Map<String, Object>> rows;		
		try {
			if(!isForElencoCuaa){

				query = AgeaAmsDAO.GET_AMS_DASH_ESITI_AMS_DA_INVIARE;

				Object[] params = new Object[] { cuaa, Integer.valueOf(annoCampagna) };
				int[] types = new int[] { Types.VARCHAR, Types.INTEGER };

				JdbcTemplate select = new JdbcTemplate(con.getDataSource());
				lstAmsDashEsitiAms = select.query(query, params, types, new AmsDashEsitiAmsMapper());

			}else{
				JdbcTemplate select = new JdbcTemplate(con.getDataSource());
				rows = select.queryForList(AgeaAmsDAO.GET_AMS_DASH_ESITI_AMS_ELENCO_CUAA_ANNOCAMP);
				for (int i=0; i < rows.size(); i++) {
					Map<String, Object> row = rows.get(i);					
					AmsDashEsitiAms amsDash = new AmsDashEsitiAms();
					if(row.get("cuaa")!=null && row.get("ANNO_CAMP")!=null) {
						amsDash.setCuaa(row.get("cuaa").toString());
						amsDash.setAnnoCamp(Integer.valueOf(row.get("ANNO_CAMP").toString()));
						lstAmsDashEsitiAms.add(amsDash);
					}									
				}
			}
			
		} catch (Exception e) {
			tracciaEccezione(errorMessage, e);
		}
		
		return lstAmsDashEsitiAms;
	}
	
	@Override
	public void saveDataInvioForAmsdashEsiti(List<Integer> lstId, ConnectionInterface con) throws AmotoriException {
		String nomeMetodo = "AgeaAmsDAOImpl[saveDataInvioForAmsdashEsiti] - ";
		String errorMessage = nomeMetodo+"Errore durante l'inserimento della data_invio nella tabella Amsdash_Esiti_Ams per gli esiti inviati: ";					
		LOGGER.debug("Start - "+nomeMetodo);
		String query = AgeaAmsDAO.UPD_AMS_DASH_ESITI_AMS;
		List<Integer> lstIdSalvati = new ArrayList<>();
		AmsDashEsitiAms esito = new AmsDashEsitiAms();
		try {
			if(!lstId.isEmpty()){
				for(Integer id : lstId){
					Object[] params = new Object[] { id,  };
					int[] types = new int[] { Types.INTEGER };
	
					JdbcTemplate update = new JdbcTemplate(con.getDataSource());
					update.update(query, params);
					lstIdSalvati.add(id);
					
				}
			}
		} catch (ConnectionException e) {
			tracciaEccezione(errorMessage, e);
		}
		LOGGER.info("Data_invio aggiornata per i seguenti id: "+ lstIdSalvati);
	
	}

	@Override
	public List<String> getAppezzamentiMancantiByCUAA(String cuaa, String annoCampagna, long idAziAms, ConnectionInterface con) throws AmotoriException {
		String nomeMetodo = "AgeaAmsDAOImpl[getAppezzamentiMancantiByCUAA] ";
		String errorMessage = nomeMetodo+"Errore durante il recupero degli appezzamenti mancanti tramite cuaa ed anno campagna: ";					
		LOGGER.debug("Start - "+nomeMetodo+"  cuaa:" + cuaa + " - anno campagna: " + annoCampagna + " - idAziAms: " + idAziAms);
		
		List<Map<String, Object>> rows;
		List<String> lstAppezzamenti = new ArrayList<String>();
		
		try {
			JdbcTemplate select = new JdbcTemplate(con.getDataSource());						
			rows = select.queryForList(AgeaAmsDAO.GET_V_AGEA_AMS_SUPERFICI,new Object[] {cuaa, annoCampagna, idAziAms});
			
			
			for (int i=0; i < rows.size(); i++) {
				Map<String, Object> row = rows.get(i);

				if(row.get("IDAPPEDETTOPR")!=null){
					lstAppezzamenti.add(row.get("IDAPPEDETTOPR").toString());
				}				
			}
			
		} catch (Exception e) {
			tracciaEccezione(errorMessage, e);
		}
		
		return lstAppezzamenti;
	}
	
}

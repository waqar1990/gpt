package it.lispa.sisco.amotori.job.ageaams.ws.client.utility;

import java.util.Map;

import org.apache.log4j.Logger;

import it.lispa.sisco.amotori.cache.ConstantsCache;
import it.lispa.sisco.amotori.model.CFGParametroConstants;
import it.lispa.sisco.asset.shared.cache.CacheServer;

public class AgeaAmsWsUtil {
	
	public static final String SERVICE_NAME_AZIENDA = "azienda";
	public static final String SERVICE_NAME_ELENCO_AZIENDE = "ElencoAziende";
	public static final String SERVICE_NAME_SEGMENTAZIONE = "LayerSegmentazione";
	public static final String SERVICE_NAME_NDVI = "IndiciNDVI";
	public static final String SERVICE_NAME_AMSDASH_ESITI_AMS = "AmsdashEsitiAms";
	public static final String SERVICE_NAME_ELENCO_APP = "ElencoAppezzamenti";
	public static final String SERVICE_NAME_APPEZZAMENTO = "Appezzamento";
	public static final String SERVICE_NAME_INVIO_AMSDASH = "InvioAMSDASH";
	
	public static final String TIPO_CALCOLO_DEFINITIVO = "calcolo";

	public static final String PACKAGE_AGEA_AMS = "PKG_AGEA_AMS";
	public static final String SINCRONIZZA_LAYER_SEGMENTAZIONE_PROCEDURE = "SP_SYNC_SEGMENTAZIONE";
	public static final String SINCRONIZZA_ATTO_PROCEDURE = "SP_SYNC_ATTO_BY_CUAA";
	/*Sincronizza Tabella AGEA_AMSDASH_ESITI_AGEA*/ //
	public static final String SINCRONIZZA_PAGAMRNTI = "SP_SYNC_PAGAMENTI";
	
	public static final int PROC_RESULT_OK = 0;
	//il risultato KO di una SP con anomalia gia scritta dal DB, quindi da non scrivere nuovamente.
	public static final int PROC_RESULT_KO_ANOMALIA_DB = -9999;
	public static final String MSG_ERR_RESULT_PROCEDURA_NULL = " codice messaggio: result procedura null";
	
	/** The Constant PARAM1_SCARICO_ESITI. */
	public static final String PARAM1_SCARICO_ESITI = "E";
	/** The Constant PARAM1_SCARICO_ESITI_BY_APPEZZAMENTO. */
	public static final String PARAM1_SCARICO_ESITI_TOTALE = "EC";
	/** The Constant PARAM1_SCARICO_INDICI_NDVI. */
	public static final String PARAM1_SCARICO_INDICI_NDVI = "I";
	/** The Constant PARAM1_SCARICO_ESITI_MODIFICATI. */
	public static final String PARAM1_SCARICO_ESITI_MODIFICATI = "A";
	
	/**
	 * Recupera il valore di nomeParametro
	 * in ConstantsCache.CFG_PARAMETRO_CACHE. 
	 * 
	 * @param nomeParametro
	 * @param logger
	 * @return
	 */
	public static String getCfgParam(String nomeParametro, Logger logger){
		try{
			Map<String, String> cfgParametro = (Map<String, String>) CacheServer.getObjectCached(ConstantsCache.CFG_PARAMETRO_CACHE);
			return getCfgParam(nomeParametro, cfgParametro, logger);
		}catch(Exception e){
			logError(logger, "Errore CacheServer.getObjectCached(ConstantsCache.CFG_PARAMETRO_CACHE) ",e);
			return null;
		}
	}
	
	public static String getCfgParam(String nomeParametro, Map<String, String> cfgParametro, Logger logger){
		String cfgParam = null;
		try{
			cfgParam = cfgParametro.get(nomeParametro);
			log(logger, nomeParametro + ": " + cfgParam);
		}catch(Exception e){
			logError(logger, "cfgParametro: " + (nomeParametro == null ? "nome parametro non presente" : nomeParametro) + ", errore parsing ",e);
		}
		return cfgParam;
	}
	
	public static Integer getCfgParamInt(String nomeParametro, Logger logger){
		return Integer.valueOf(getCfgParam(nomeParametro, logger));
	}
	
	public static void log(Logger logger, String log) {
		if(logger != null){
			if(logger.isDebugEnabled()){ 
				logger.debug(log);
			}else if(logger.isInfoEnabled()){ 
				logger.info(log);
			}
		}
	}

	public static void logError(Logger logger, String msgErr, Exception e) {
		if(logger != null){
			if(e != null){
				logger.error(msgErr, e); 
			}else{
				logger.error(msgErr); 
			}
		}
	}
	public static void logError(Logger logger, String msgErr) {
		logError(logger, msgErr, null);
	}
	
		
	public static String getAmsEndpoint(String versione, Logger logger){
		try{
			String endpoint = getCfgParam(CFGParametroConstants.AGEA_AMS_ENDPOINT, logger);
			
			endpoint += "/" + versione + "/ams/" ;
			
			return endpoint;
		}catch(Exception e){
			logError(logger, "Errore getAmsEndpoint ",e);
			return null;
		}
	}
	
}

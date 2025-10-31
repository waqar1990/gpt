package it.lispa.sisco.amotori.job.ageaams;

import static it.lispa.sisco.amotori.job.ageaams.ws.client.utility.AgeaAmsWsUtil.getCfgParam;
import static it.lispa.sisco.amotori.job.ageaams.ws.client.utility.AgeaAmsWsUtil.getAmsEndpoint;
import java.io.IOException;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpEntity;
import org.apache.http.ParseException;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.config.CookieSpecs;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.conn.ssl.TrustAllStrategy;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;
import org.apache.log4j.Logger;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import it.lispa.sisco.amotori.dao.PackageDAO;
import it.lispa.sisco.amotori.exceptions.AmotoriException;
import it.lispa.sisco.amotori.exceptions.ExceptionUtil;
import it.lispa.sisco.amotori.exceptions.JobMotoriException;
import it.lispa.sisco.amotori.exceptions.OracleProcedureMotoriException;
import it.lispa.sisco.amotori.generics.GenericDaoImpl;
import it.lispa.sisco.amotori.job.ageaams.dao.AgeaAmsDAO;
import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsAppezzamentoNumMarkers;
import it.lispa.sisco.amotori.job.ageaams.model.AgeaAmsAziendaDomanda;
import it.lispa.sisco.amotori.job.ageaams.model.AmsDashEsitiAms;
import it.lispa.sisco.amotori.job.ageaams.model.ws.AmsAppezzamenti;
import it.lispa.sisco.amotori.job.ageaams.model.ws.AmsDashAzienda;
import it.lispa.sisco.amotori.job.ageaams.model.ws.AmsdashEsiti;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Appezzamenti;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Azienda;
import it.lispa.sisco.amotori.job.ageaams.model.ws.ElencoCuaa;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Flag;
import it.lispa.sisco.amotori.job.ageaams.model.ws.IndiciNdvi;
import it.lispa.sisco.amotori.job.ageaams.model.ws.Layers;
import it.lispa.sisco.amotori.job.ageaams.ws.client.utility.AgeaAmsWsResponse;
import it.lispa.sisco.amotori.job.ageaams.ws.client.utility.AgeaAmsWsUtil;
import it.lispa.sisco.amotori.job.model.InputProcedure;
import it.lispa.sisco.amotori.job.model.Parameter;
import it.lispa.sisco.amotori.job.model.Result;
import it.lispa.sisco.amotori.job.service.GenericJobService;
import it.lispa.sisco.amotori.job.service.IService;
import it.lispa.sisco.amotori.model.CFGParametroConstants;
import it.lispa.sisco.amotori.model.ResultJob;
import it.lispa.sisco.amotori.model.ResultProcedure;
import it.lispa.sisco.amotori.model.Util;
import it.lispa.sisco.asset.dbmanager.ConnectionFactory;
import it.lispa.sisco.asset.dbmanager.ConnectionInterface;
import it.lispa.sisco.asset.exception.ConnectionException;

/**
 * The Class AgeaAmsService.
 */

public class AgeaAmsService  extends GenericJobService implements IService{

	/** The Constant LOGGER. */
	private static final Logger LOGGER  =  Logger.getLogger(AgeaAmsService.class.getName());
	
	@Override
	public Result setParameters(Long idEsito, Date dataEsecuzione, String sync, String param1, String param2,
			String codServizio, String callId) throws JobMotoriException {
		String metodo = callId + "AgeaAmsService[setParameters] ";		
		String errorMessage = "Errore durante l'esecuzione del metodo";
		
		LOGGER.info(metodo+"INIZIO" );
		StringBuilder sb = new StringBuilder();
		sb.append(callId + " Parametri AgeaAmsService setParameters -> ");
		sb.append(" dataEsecuzione: ").append(dataEsecuzione).append(" sync/attesa: ").append(sync);
		sb.append(" codServizio: ").append(codServizio);
		sb.append(" param1: ").append(param1);
		sb.append(" param2: ").append(param2);
		LOGGER.info(sb.toString());
		
		Result result = null;
		boolean locked = false;
		ConnectionInterface con = null;
		
		try {
			result = new Result(Result.EXIT_KO, 0, idEsito);
			
			// lock del servizio solo per l' id che lancio
			locked = this.callPrepareJobService(idEsito,param1,param2,codServizio,sync, "*", callId);
			
			con = getConnection();
			con.beginTransaction();
			
			AgeaAmsDAO ageaAmsDao = GenericDaoImpl.getAgeaAmsDAO();
						
			Calendar calendar = Calendar.getInstance();
			final int annoCampagna = calendar.get(Calendar.YEAR);
			
			Layers layers = this.callServiceSegmentazione(callId, idEsito, con, annoCampagna);
			
			if((layers!=null) && (layers.getLayers()!=null) && (layers.getLayers().size()>0)){
				ageaAmsDao.insertAgeaAmsLayers(idEsito, layers, con);
				
				//chiamo il package per la sincronizzazione con SISCO
				callProcedureSyncLayerSegmentazione(callId, idEsito, con);
				
				result.setNumOggettiTrasferiti(1);
			}
			
			con.commitTransaction();				
			result.setEsito(Result.EXIT_OK);
		 
		} catch (OracleProcedureMotoriException e) {
			//nel caso di anomalia gia sollevata da Oracle propago l'eccezione ma non segno nuovamente l'anomalia
			LOGGER.error(metodo+ "OracleProcedureMotoriException: " + e.getErrorMessage()); 
			rollbackConnection(LOGGER, con, callId);
			throw e;			
		}  catch (JobMotoriException e){			
			LOGGER.error(metodo+errorMessage +e.getErrorMessage(),e);
			rollbackConnection(LOGGER, con, callId);	
			this.callLogAnomaliaService(idEsito,null,e.getErrorMessage(), callId);
			throw new JobMotoriException(errorMessage,ResultJob.EXIT_KO);			
		} catch (Exception e) {
			LOGGER.error(metodo+e.getMessage(),e);	
			rollbackConnection(LOGGER, con, callId);	
			this.callLogAnomaliaService(idEsito, null, e.getMessage(), callId);
			throw new JobMotoriException(errorMessage,ResultJob.EXIT_KO);
		} finally {
			// unlock del servizio per l' id che ho lanciato
			if(locked){
				this.callUnLockService(idEsito,param1,param2,codServizio, "*", callId);
			}
		}
		return result;
	}
	
	@Override
	public Result executeByDate(final Long idEsito, final Date dataEsecuzione, final String sync, Date da, Date a, final String codServizio, final String callId, final String param1, final String param2) throws JobMotoriException {			
		String nomeMetodo = callId+" AgeaAmsService[executeByDate]";
		String futureMsg = "Future Task nr. ";
		
		LOGGER.info(nomeMetodo +" Parametri AgeaAmsService executeByDate -> dataEsecuzione: "+dataEsecuzione+" sync/attesa: "+sync+" da: "+da+" a: "+a+" codServizio: "+codServizio);

		Result result = new Result(Result.EXIT_KO, 0, idEsito);

		ExecutorService executorService = null;
		List<Future<Result>> retListEsiti = new ArrayList<>();

		int numOggettiTrasferiti = 0;
		int k = 1;
		String dtEsecuzioneLock = null;

		try {

			ConnectionInterface con = ConnectionFactory.getConnection();	
			final String annoCampagna;
			
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(a);
			
	        // Sottraggo 6 mesi, per mantennere l'anno campagna precedente per i primi 6 mesi dell'anno solare
	        calendar.add(Calendar.MONTH, -6);
	        
			int count = 0;
			String hostName = InetAddress.getLocalHost().getHostName();
			annoCampagna =Integer.toString(calendar.get(Calendar.YEAR));
			
			try {
			//Esecuzione massiva SCARICO_ESITI param1=E
				if( (param1==null) || (AgeaAmsWsUtil.PARAM1_SCARICO_ESITI.equalsIgnoreCase(param1)) ){
					LOGGER.info("INIZIO :- Esecuzione massiva SCARICO_ESITI - " + AgeaAmsWsUtil.PARAM1_SCARICO_ESITI);
					
					// recuperare la lista dei cuaa da elaborare
					ElencoCuaa elencoCuaa = this.callServiceElencoAziende(callId, idEsito, da, annoCampagna, con);
	
					if (elencoCuaa != null) {
						List<Azienda> listaCuaaDaElaborare = elencoCuaa.getAziende();
	
						if ((listaCuaaDaElaborare != null) && !listaCuaaDaElaborare.isEmpty()) {
							LOGGER.info(
									callId + "Numero richieste elaborazioni da effettuare: " + listaCuaaDaElaborare.size());
							executorService = Executors.newCachedThreadPool();
							dtEsecuzioneLock = STANDARD_DATE_FORMAT.format(dataEsecuzione);
							for (final Azienda cuaa : listaCuaaDaElaborare) {
								Integer sleep = null;
	
								// i servizi vengono lanciati insieme ma se ci sono
								// esiti gia in corso oltre il limite massimo
								// attende a chiamare l'executeById
								while ((sleep = GenericDaoImpl.getServizioDAO().checkFunGetLock(hostName, dtEsecuzioneLock,
										callId, con)) > 0) {
									LOGGER.debug("ExecuteById...Elaborazione in sleep per " + sleep + " secondi");
									Thread.sleep(Util.tomillis(sleep, Util.TYPE_SECONDS));
								}
	
								Callable<Result> task = new Callable<Result>() {
	
									@Override
									public Result call() throws Exception {
										return executeById(idEsito, dataEsecuzione, sync, cuaa.getCuaa(),
												AgeaAmsWsUtil.PARAM1_SCARICO_ESITI, annoCampagna, codServizio, callId);
									}
								};
								retListEsiti.add(executorService.submit(task));
	
								if (count > 0) {
									// se non primo avvio rigenero la data corrente
									dtEsecuzioneLock = STANDARD_DATE_FORMAT.format(new Date());
								}
								// dopo aver recuperato l'id schedulazione
								// incremento il count
								count++;
							}
						}
					}
					// ispeziono la lista di oggetti di return dei task per
					// recuperare il numero di oggetti elaborati
					for (Future<Result> fut : retListEsiti) {
						try {
							if (fut != null) {
								LOGGER.info(callId + futureMsg + k + " is not null.");
								if (fut.isCancelled()) {
									LOGGER.info(callId + futureMsg + k + " was cancelled.");
								} else {
									if (fut.isDone()) {
										LOGGER.info(callId + futureMsg + k + " is DONE.");
										// nel caso in cui si e verificata una
										// Exception il metodo .get() restituisce
										// una ExecutionException che viene stampata
										// nel LOGGER
										// le anomalie vengono loggate sul DB
										// direttamente in ExecuteById
										Result res = fut.get();
										if (res != null) {
											LOGGER.info(callId + "Oggetti trasferiti richiesta esiti elaborazione " + k
													+ ": " + res.getNumOggettiTrasferiti());
											numOggettiTrasferiti += res.getNumOggettiTrasferiti();
										}
									}
								}
							}
						} catch (ExecutionException e) {
							// il metodo FutureTask.get restituisce una Exception,
							// quindi l'executeById e andato in errore ma l'anomalia
							// e gia stata registrata non la inserisco nuovamente
							LOGGER.error(callId + " Il task " + k
									+ " ha rilevato una Exception durante l'esecuzione di executeById idEsito " + idEsito
									+ ": " + e.getCause());
						} catch (InterruptedException e) {
							LOGGER.error(callId + "Il Task n." + k + " per idEsito: " + idEsito
									+ ": risulta interrotto -- >" + e.getCause());
							this.callLogAnomaliaService(idEsito, "*", e.getMessage(), callId);
							// Restore interrupted state...
						    Thread.currentThread().interrupt();
						}
						k++;
					}
	
					// lancio evento di shutdown di executorService
					if (executorService != null && !executorService.isTerminated()) {
						executorService.shutdown();
					}
					LOGGER.info(callId + "SCARICO_ESITI - oggetti trasferiti idEsito " + idEsito + ": " + numOggettiTrasferiti);
				}
			} catch(JobMotoriException e){
				result = new Result(Result.EXIT_KO, 0, idEsito);
				this.callLogAnomaliaService(idEsito,"*", e.getErrorMessage(), callId);
				
			}catch (InterruptedException e) {
				LOGGER.error(callId + "Il Task n."+k+" per idEsito: "+idEsito+": risulta interrotto -- >"+ e.getCause());						
				this.callLogAnomaliaService(idEsito, "*", e.getMessage(), callId);
				// Restore interrupted state...
			    Thread.currentThread().interrupt();
			}catch(Exception e){
				LOGGER.error(callId + " Il task "+k+" ha rilevato una Exception durante l'esecuzione di executeById idEsito "+idEsito+": "+ e.getCause());
				LOGGER.info("Errore nel metodo SCARICO_ESITI massivo di cui (param del metodo puntuale = E) - continuo con il metodo successivo");
			}
			LOGGER.info("FINE :- Esecuzione massiva SCARICO_ESITI - E.");
			
			try{
				/** Esecuzione massiva dei Amsdash_esiti_amd modificati da inviar */
				if( (param1==null) || (AgeaAmsWsUtil.PARAM1_SCARICO_ESITI_MODIFICATI.equalsIgnoreCase(param1)) ){
	
					//recuperare la lista dei cuaa da elaborare
					LOGGER.info("INIZIO :- Esecuzione massiva dei Amsdash_esiti_amd modificati da inviar - Param1: A");
					List<AmsDashEsitiAms> listAmsdashEsitiModificati = this.callServiceAmsdashEsiti(callId, idEsito, da, null, con);			
					
					count = 0;
			
					if ((listAmsdashEsitiModificati != null) && !listAmsdashEsitiModificati.isEmpty()) {
						LOGGER.info(callId + "Numero richieste elaborazioni da effettuare: " + listAmsdashEsitiModificati.size());
						executorService = Executors.newCachedThreadPool();
						dtEsecuzioneLock = STANDARD_DATE_FORMAT.format(dataEsecuzione);
						for (final AmsDashEsitiAms esiti : listAmsdashEsitiModificati) {
							Integer sleep = null;
							// i servizi vengono lanciati insieme ma se ci sono esiti
							// gia in corso oltre il limite massimo attende a chiamare
							// l'executeById
							while ((sleep = GenericDaoImpl.getServizioDAO().checkFunGetLock(hostName, dtEsecuzioneLock, callId,
									con)) > 0) {
								LOGGER.debug("ExecuteById...Elaborazione in sleep per " + sleep + " secondi");
								Thread.sleep(Util.tomillis(sleep, Util.TYPE_SECONDS));
							}
						
							Callable<Result> task = new Callable<Result>() {
		
								@Override
								public Result call() throws Exception {
									return executeById(idEsito, dataEsecuzione, sync, esiti.getCuaa(), AgeaAmsWsUtil.PARAM1_SCARICO_ESITI_MODIFICATI, String.valueOf(esiti.getAnnoCamp()), codServizio, callId);
								}
							};
							retListEsiti.add(executorService.submit(task));
		
							if (count > 0) {
								// se non primo avvio rigenero la data corrente
								dtEsecuzioneLock = STANDARD_DATE_FORMAT.format(new Date());
							}
							// dopo aver recuperato l'id schedulazione incremento il
							// count
							count++;
						}
					}
		
					//ispeziono la lista di oggetti di return dei task per recuperare il numero di oggetti elaborati
		 			for(Future<Result> fut : retListEsiti) {				
						try {
							if(fut != null){
								LOGGER.info(callId + futureMsg+k+" is not null.");
								if(fut.isCancelled()){
									LOGGER.info(callId + futureMsg+k+" was cancelled.");
								} else{
									if(fut.isDone()){
										LOGGER.info(callId + futureMsg+k+" is DONE.");
										//nel caso in cui si e verificata una Exception il metodo .get() restituisce una ExecutionException che viene stampata nel LOGGER
										//le anomalie vengono loggate sul DB direttamente in ExecuteById
										Result res = fut.get();
										if(res != null){
											LOGGER.info(callId + "Oggetti trasferiti richiesta esiti elaborazione "+k+": "+res.getNumOggettiTrasferiti());
											numOggettiTrasferiti += res.getNumOggettiTrasferiti();
										}	
									}
								}	
							}					
						} catch (ExecutionException e) {
							//il metodo FutureTask.get restituisce una Exception, quindi l'executeById e andato in errore ma l'anomalia e gia stata registrata non la inserisco nuovamente
							LOGGER.error(callId + " Il task "+k+" ha rilevato una Exception durante l'esecuzione di executeById idEsito "+idEsito+": "+ e.getCause());
						} catch (InterruptedException e) {
							LOGGER.error(callId + "Il Task n."+k+" per idEsito: "+idEsito+": risulta interrotto -- >"+ e.getCause());						
							this.callLogAnomaliaService(idEsito, "*", e.getMessage(), callId);
							// Restore interrupted state...
						    Thread.currentThread().interrupt();
						}
						k++;
					}
					
					//lancio evento di shutdown di executorService
					if(executorService != null && !executorService.isTerminated()){
						executorService.shutdown();
					}
					
					LOGGER.info(callId + "Amsdash_esiti_ams - oggetti trasferiti idEsito " + idEsito + ": " + numOggettiTrasferiti);
				}
			} catch(JobMotoriException e){
				result = new Result(Result.EXIT_KO, 0, idEsito);
				this.callLogAnomaliaService(idEsito,"*", e.getErrorMessage(), callId);

			}catch(Exception e){
				LOGGER.error(callId + " Il task "+k+" ha rilevato una Exception durante l'esecuzione di executeById idEsito "+idEsito+": "+ e.getCause());
				LOGGER.info("Errore nel metodo Amsdash_esiti_ams massivo di cui (param del metodo puntuale = A) - continuo con il metodo successivo");
			} 		
			
			LOGGER.info("FINE :- Esecuzione massiva dei Amsdash_esiti_ams modificati da inviare ");
			
			LOGGER.info(callId + "Fine metodo massivo - Totale oggetti trasferiti idEsito "+idEsito+": "+numOggettiTrasferiti);
			 
		} catch (Exception e) {		
			result = new Result(Result.EXIT_KO, 0, idEsito);
			
			StringBuilder cause = ExceptionUtil.joinStackTrace(e);
			result.setInfo(cause.toString());			
			LOGGER.error(nomeMetodo + " Eccezione durante l eseguzione: " + e.getMessage());
			this.callLogAnomaliaService(idEsito, "*", cause.toString(), callId);
			throw new JobMotoriException(e.getMessage(), ResultJob.EXIT_KO, e);
		}
		
		result.setNumOggettiTrasferiti(numOggettiTrasferiti);
		
		return result;
		
	}

	@Override
	public Result executeById(Long idEsito, Date dataEsecuzione, String sync, String id, String param1, String param2, String codServizio, String callId) throws JobMotoriException {		
		String metodo = callId + "AgeaAmsService[executeById] ";
		LOGGER.info(metodo + "id: " + id+ " INIZIO" );
		String idNull =  "Parametro id nullo";
		String idNonValido =  "Parametro id non valido";			
		String param1Null = "parametro 1 mancante";
		String param1NonValido =  "Parametro 1 non valido";
		String param2Null = "parametro 2 mancante";
		String param2NonValido =  "Parametro 2 non valido";
		String indiciNullPerCuaa = "Indici non trovati per questo CUAA ed Anno Campagna";
		String indiciNullPerIdAppeSIAN = "Indici non trovati per l'IdAppeSIAN: ";
		String markersAssentiPerIdAppeSIAN = " - Markers assenti ";
		String annoCampagna = null;
		
		ConnectionInterface con = null;
		
		Result result = new Result(Result.EXIT_KO, 0, idEsito);
		boolean locked = false;
		
		try {
			// lock del servizio solo per l' id che lancio
			locked = this.callPrepareJobService(idEsito,param1,param2,codServizio,sync, id, callId);
			
			con = getConnection();
			con.beginTransaction();
			
			AgeaAmsDAO ageaAmsDao = GenericDaoImpl.getAgeaAmsDAO();
			
			if(id == null || "".equalsIgnoreCase(id)){
				LOGGER.info(idNull);
				result.setInfo(idNull);
				throw new JobMotoriException(idNull, ResultJob.EXIT_KO);
			}			
			
			if(! checkCUAA(id)) {
				LOGGER.info(idNonValido);
				result.setInfo(idNonValido);
				
				throw new JobMotoriException(idNonValido, ResultJob.EXIT_KO);
			}												
			
			if(param1 == null || "".equalsIgnoreCase(param1)){
				LOGGER.info(param1Null);
				result.setInfo(param1Null);
				throw new JobMotoriException(param1Null, ResultJob.EXIT_KO);
			}						
			
			if(param2 == null || "".equalsIgnoreCase(param2)){
				LOGGER.info(param2Null);
				result.setInfo(param2Null);
				throw new JobMotoriException(param2Null, ResultJob.EXIT_KO);
			}
			
			if (StringUtils.isNumeric(param2)){
				annoCampagna = param2;
			}else{
				LOGGER.info(param2NonValido);
				result.setInfo(param2NonValido);
				throw new JobMotoriException(param2NonValido, ResultJob.EXIT_KO);
			}
			
			
			if( (param1.equalsIgnoreCase(AgeaAmsWsUtil.PARAM1_SCARICO_ESITI)) || (param1.equalsIgnoreCase(AgeaAmsWsUtil.PARAM1_SCARICO_ESITI_TOTALE)) ){
				
				Azienda azienda = this.callServiceAzienda(callId, idEsito, id, annoCampagna, con);
				
				if(azienda!=null){
					long idAmsAzi = ageaAmsDao.insertAgeaAmsAzienda(idEsito, azienda, con);	
					
					//se il parametro e' ESITI_TOTALE (2.7 + 2.6) verifico se ci sono appezzamenti mancanti tra lo scarico effettuato e gli appezzamenti della vista e nel caso li scarico col 2.6
					if(param1.equalsIgnoreCase(AgeaAmsWsUtil.PARAM1_SCARICO_ESITI_TOTALE)){
					
						List<String> lstAppMancanti = ageaAmsDao.getAppezzamentiMancantiByCUAA(id, annoCampagna, idAmsAzi, con);
						ArrayList<Appezzamenti> lstAppezToIns = new ArrayList<Appezzamenti>();
						
						if( (lstAppMancanti!=null) && (lstAppMancanti.size()>0) ){
							try {													
								LOGGER.info(metodo + "Trovati n. " + lstAppMancanti.size() + " appezzamenti mancanti per il CUAA richiesto");
								Azienda soloAppe = this.callServiceAziendaOnlyApp(callId, idEsito, id, annoCampagna, con);
								
								for (String idAppeDettOprMancante : lstAppMancanti) {
											
									String idAppeDettSIAN = "";
									for (Appezzamenti app : soloAppe.getAppezzamenti()) {
										if(app.getIdAppeDettOPR().equalsIgnoreCase(idAppeDettOprMancante)){
											idAppeDettSIAN = Integer.toString(app.getIdAppeDettSIAN());
											break;
										}
									}
												
									if(!idAppeDettSIAN.equals("")){
										try {
											LOGGER.info(metodo + "Trovato idAppeDettSIAN: " + idAppeDettSIAN + " corrispondente all'idAppeDettOPR: " + idAppeDettOprMancante + " (metodo 2.5)");
											Appezzamenti appez = this.callServiceAppezzamento(callId, idEsito, id, annoCampagna, idAppeDettSIAN, con);								
											
											azienda.getAppezzamenti().add(appez);
											lstAppezToIns.add(appez);
										} catch(JobMotoriException e){
											LOGGER.error(metodo + e.getErrorMessage(),e);							
											this.callLogAnomaliaService(idEsito,id,e.getErrorMessage(), callId);							
										}
									}else {
										String errMsg="idAppeDettSIAN non trovato per l'appezzamento con idAppeDettOPR: " + idAppeDettOprMancante + " nell'elenco degli appezzamenti AGEA";
										LOGGER.error(metodo + errMsg);							
										this.callLogAnomaliaService(idEsito,id,errMsg, callId);	
									}
								}
								
								if(lstAppezToIns.size()>0){
									//Inserisco gli appezzamenti mancanti nel DB									
									int cnt = ageaAmsDao.insertAgeaAmsAppezzamenti(idEsito, lstAppezToIns, null ,idAmsAzi, con, Integer.parseInt(annoCampagna));
									LOGGER.info(metodo + "N. " + lstAppezToIns.size() + " appezzamenti mancanti, scaricati correttamente.");
								}
								
							} catch(JobMotoriException e){
								LOGGER.error(metodo + e.getErrorMessage(),e);							
								this.callLogAnomaliaService(idEsito,id,e.getErrorMessage(), callId);							
							}
						}else {
							LOGGER.info(metodo + "Nessun appezzamento mancante per il CUAA richiesto");
						}

					}
													
					//Se abilitato, invio dati ad AMSDASH e al gruppo Pagamenti (SISCO.AGEA_AMSDASH_ESITI_AGEA)
					String respDash="";				
					String amsDashAttivo = getCfgParam(CFGParametroConstants.AGEA_AMS_ATTIVA_AMSDASH, LOGGER);	
					
					if (amsDashAttivo.equalsIgnoreCase("S") && (azienda.getTipoCalcolo().equalsIgnoreCase(AgeaAmsWsUtil.TIPO_CALCOLO_DEFINITIVO))) {
						
						try {	
							boolean retVal = sendAziendaToAmsDash(callId, idEsito, id, annoCampagna, azienda, idAmsAzi, con);	
							
							if (retVal) {
								//invio dati al gruppo pagamenti
								callProcedureSincronizzaTabellaPagamenti(callId, idEsito, idAmsAzi, con);
							}
							
						} catch(JobMotoriException e){
							LOGGER.error(metodo + e.getErrorMessage(),e);							
							this.callLogAnomaliaService(idEsito,id,e.getErrorMessage(), callId);							
						}						
					}
					
					
					result.setNumOggettiTrasferiti(1);
				}
			
			}else if(param1.equalsIgnoreCase(AgeaAmsWsUtil.PARAM1_SCARICO_INDICI_NDVI)){
				List<AgeaAmsAppezzamentoNumMarkers> lstAppe = ageaAmsDao.getAppezzamentiByCUAA(id, annoCampagna, con);
				
				if( (lstAppe != null) && lstAppe.size()>0 ){								
					LOGGER.info("Trovati n." + lstAppe.size() + " appezzamenti per il CUAA: " + id + " e Anno Campagna: " + annoCampagna);
					int cntIndici = 0;
 
					for (AgeaAmsAppezzamentoNumMarkers appe : lstAppe) {
						try {
							LOGGER.info("Trovati n." + appe.getNumeroMarkers() + " per l'appezzamento: " + appe.getIdAppeSIAN() + " - IdAppeOPR: " + appe.getIdAppeOPR() );
							IndiciNdvi indici = this.callServiceNDVI(callId, id,Long.valueOf(appe.getIdAppeSIAN()), annoCampagna, idEsito, con);													
							if(indici != null){														
								LOGGER.info("IdAppeSIAN: " + appe.getIdAppeSIAN() + " - IdAppeOPR: " + appe.getIdAppeOPR() + " - Numero Indici: " + indici.getNdvi().size());
								ageaAmsDao.insertAgeaAmsIndiciNDVI(indici, id, Integer.valueOf(annoCampagna), Long.valueOf(appe.getIdAppeSIAN()), con);
								cntIndici += 1;		
							}else{																											
								LOGGER.info(indiciNullPerIdAppeSIAN + appe.getIdAppeSIAN() + " - IdAppeOPR: " + appe.getIdAppeOPR());
								result.setInfo(indiciNullPerIdAppeSIAN + appe.getIdAppeSIAN() + " - IdAppeOPR: " + appe.getIdAppeOPR());
								this.callLogAnomaliaService(idEsito,id,indiciNullPerIdAppeSIAN + appe.getIdAppeSIAN() + " - IdAppeOPR: " + appe.getIdAppeOPR(), callId);								
							}
						}catch(JobMotoriException e){
							LOGGER.error(metodo + e.getErrorMessage(),e);
							if (appe.getNumeroMarkers()<=0) {
								LOGGER.info("IdAppeSIAN: " + appe.getIdAppeSIAN() + " - IdAppeOPR: " + appe.getIdAppeOPR() + markersAssentiPerIdAppeSIAN + " - Indici NDVI: " + e.getErrorMessage());								
								this.callLogAnomaliaService(idEsito,id,"IdAppeSIAN: " + appe.getIdAppeSIAN() + " - IdAppeOPR: " + appe.getIdAppeOPR() + markersAssentiPerIdAppeSIAN + " - Indici NDVI: " + e.getErrorMessage(), callId);
							}else{
								this.callLogAnomaliaService(idEsito,id,"IdAppeSIAN: " + appe.getIdAppeSIAN() + " - IdAppeOPR: " + appe.getIdAppeOPR() + " - Indici NDVI: " + e.getErrorMessage(), callId);
							}																										
						}															
 
					}
					result.setNumOggettiTrasferiti(cntIndici);
				}else{
					LOGGER.info(indiciNullPerCuaa);
					result.setInfo(indiciNullPerCuaa);
					throw new JobMotoriException(indiciNullPerCuaa, ResultJob.EXIT_KO);
				}
												
			}else if(param1.equalsIgnoreCase(AgeaAmsWsUtil.PARAM1_SCARICO_ESITI_MODIFICATI)) {
				
				LOGGER.info("INIZIO - AGEA_AMS - Scarico esiti modificati - cuaa: " + id + " e Anno Campagna: " + annoCampagna);
				int cntEsiti = 0;
				try {	
					List<AmsDashEsitiAms> listAmsdashEsiti = ageaAmsDao.getAmsdashEsitiNonInviati(false, id, annoCampagna, con);
					if (!listAmsdashEsiti.isEmpty()) {
						LOGGER.info("Numero di esiti_ams modificati da inviare: "+listAmsdashEsiti.size());
						cntEsiti = callUpdateEsitiAmsToSian(callId, idEsito, id, annoCampagna, listAmsdashEsiti, con);
					} else {
						LOGGER.info("Non ci sono Amsdash_esiti_ams da inviare a Agea");
						result.setInfo("Non ci sono Amsdash_esiti_ams da inviare a Agea");
						throw new JobMotoriException("Non ci sono Amsdash_esiti_ams da inviare a Agea", ResultJob.EXIT_KO);
					}
					result.setNumOggettiTrasferiti(cntEsiti);
				} catch(JobMotoriException e){
					LOGGER.error(metodo + e.getErrorMessage(),e);							
					this.callLogAnomaliaService(idEsito,id,e.getErrorMessage(), callId);							
				}
				
				LOGGER.info("FINE - AGEA_AMS - Scarico esiti modificati - cuaa: " + id + " e Anno Campagna: " + annoCampagna);
				
			}else{
				LOGGER.info(param1NonValido);
				result.setInfo(param1NonValido);
				throw new JobMotoriException(param1NonValido, ResultJob.EXIT_KO);
			}
			
			con.commitTransaction();				
			result.setEsito(Result.EXIT_OK);
						
		} catch(OracleProcedureMotoriException e){
			//non inserisco anomalia perche' inserita dal DB
			LOGGER.error(metodo + e.getErrorMessage(),e);
			rollbackConnection(LOGGER, con, callId);			
			result = new Result(Result.EXIT_KO, 0, idEsito, metodo + e.getErrorMessage());
		} catch(JobMotoriException e){
			LOGGER.error(metodo + e.getErrorMessage(),e);
			rollbackConnection(LOGGER, con, callId);
			this.callLogAnomaliaService(idEsito,id,e.getErrorMessage(), callId);
			result = new Result(Result.EXIT_KO, 0, idEsito, metodo + e.getErrorMessage());
		} catch (AmotoriException e) {
			String msgAnomalia = e.getMessage();
			String msgErr = e.getErrorMessage();			
			LOGGER.error(metodo + msgErr,e);
			rollbackConnection(LOGGER, con, callId);
			this.callLogAnomaliaService(idEsito,id,msgAnomalia, callId);
			result = new Result(Result.EXIT_KO, 0, idEsito, metodo + msgErr);
		} catch (Exception e) {
			LOGGER.error(metodo + e.getMessage(),e);	
			rollbackConnection(LOGGER, con, callId);
			this.callLogAnomaliaService(idEsito,id,e.toString(), callId);
			result = new Result(Result.EXIT_KO, 0, idEsito, metodo + e.toString());			
		}  finally {
			// unlock del servizio per l' id che ho lanciato
			if(locked){
				this.callUnLockService(idEsito,param1,param2,codServizio, id, callId);
			}
		}
		
		LOGGER.info(metodo + "id: " + id+ " FINE" );
		return result;
		
	}
		
	public AgeaAmsWsResponse callServiceAMS(String callId, String serviceName, String cuaa, URL url) throws JobMotoriException, 
											URISyntaxException, KeyManagementException, NoSuchAlgorithmException, KeyStoreException, 
											ClientProtocolException, IOException {
		
		String metodo =  callId + "[callServiceAMS] - [" + serviceName + "] ";
		AgeaAmsWsResponse risposta = new AgeaAmsWsResponse();
  
		    final HttpClientBuilder clientBuilder = HttpClientBuilder.create();
		    clientBuilder.useSystemProperties();
			clientBuilder.setSSLContext(new SSLContextBuilder().loadTrustMaterial(null, TrustAllStrategy.INSTANCE).build());
		    clientBuilder.setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE);	    

		    CloseableHttpClient httpclient = clientBuilder.build();
    		
			URI uri = new URI(url.getProtocol(), url.getUserInfo(), url.getHost(), url.getPort(), url.getPath(), url.getQuery(), url.getRef());

            HttpGet request = new HttpGet(uri.toString());

            RequestConfig requestConfig = RequestConfig.custom()	            			           
            		.setCircularRedirectsAllowed(true)
            		.setCookieSpec(CookieSpecs.DEFAULT)
                    .build();	            	                       
            
        	request.setConfig(requestConfig);
        	
        	final String wsApiKey = getCfgParam(CFGParametroConstants.AGEA_AMS_WS_API_KEY, LOGGER);        	
            request.setHeader("X-API-KEY", wsApiKey);
            
            final String wsHost = getCfgParam(CFGParametroConstants.AGEA_AMS_HOST_REVERSE_PROXY, LOGGER);        	
            request.setHeader("Host", wsHost);
	    	
            LOGGER.info(metodo+"HTTP Request: " + request.getRequestLine());
            
            //decommentare per test in locale 
            
            LOGGER.info(metodo+" debug from File: ");
            risposta.setCode(200);
            
            if(risposta.getCode()==200){

                try {
    		        if(serviceName.equalsIgnoreCase(AgeaAmsWsUtil.SERVICE_NAME_AZIENDA)){ 	
    					risposta.setBody(new String(Files.readAllBytes(Paths.get("C:\\works\\ARIA_SPA\\Attività ARIA\\AGEA_AMS\\test JSON\\Esercizio\\cuaa-"+cuaa+".json"))));
    		        }else if(serviceName.equalsIgnoreCase(AgeaAmsWsUtil.SERVICE_NAME_ELENCO_AZIENDE)){
    		        	risposta.setBody(new String(Files.readAllBytes(Paths.get("C:\\works\\ARIA_SPA\\Attività ARIA\\AGEA_AMS\\test JSON\\Esercizio\\elenco-cuaa.json"))));
    		        }else if(serviceName.equalsIgnoreCase(AgeaAmsWsUtil.SERVICE_NAME_SEGMENTAZIONE)){
    		        	risposta.setBody(new String(Files.readAllBytes(Paths.get("C:\\works\\ARIA_SPA\\Attività ARIA\\AGEA_AMS\\test JSON\\Esercizio\\layers-segmentazione.json"))));
    		        }else if(serviceName.equalsIgnoreCase(AgeaAmsWsUtil.SERVICE_NAME_NDVI)){
    		        	risposta.setBody(new String(Files.readAllBytes(Paths.get("C:\\Users\\aed5078\\Documents\\Sviluppi_Doc\\AMS\\NDVI-cuaa-"+cuaa+"-idAppeSIAN-1371243523.json"))));
    		        }else if(serviceName.equalsIgnoreCase(AgeaAmsWsUtil.SERVICE_NAME_ELENCO_APP)){
    		        	risposta.setBody(new String(Files.readAllBytes(Paths.get("C:\\works\\ARIA_SPA\\Attività ARIA\\AGEA_AMS\\test JSON\\Esercizio\\elenco-appe-cuaa-"+cuaa+".json"))));
    		        }else if(serviceName.equalsIgnoreCase(AgeaAmsWsUtil.SERVICE_NAME_APPEZZAMENTO)){
    		        	risposta.setBody(new String(Files.readAllBytes(Paths.get("C:\\works\\ARIA_SPA\\Attività ARIA\\AGEA_AMS\\test JSON\\Esercizio\\appe-1490205266-cuaa-"+cuaa+".json"))));
    		        }
    			} catch (IOException e) {
    				risposta.setBody("file non presente in locale");
    				risposta.setCode(404);
    			}

            }else if(risposta.getCode()==200){
            	risposta.setBody("{\"error\":\"NOT_FOUND\",\"timestamp\":\"2024-02-15T17:14:54.69876\",\"message\":\"\"}");
            	
            }else{
            	//{\"error\":\"BAD_REQUEST\",\"timestamp\":\"2023-11-27T16:57:49.143701\",\"message\":\"\"}
            	risposta.setBody("");
            }
            
	        if((risposta.getBody()==null) || (risposta.getBody()=="")) throw new JobMotoriException("NOT_FOUND", 404);

                  
/*		
			CloseableHttpResponse response = httpclient.execute(request);	           
            
			HttpEntity entity = response.getEntity();            
             
            LOGGER.info(metodo+"HTTP Response status: " + response.getStatusLine().toString());	               
            
            risposta.setCode(response.getStatusLine().getStatusCode());      		
            risposta.setBody(EntityUtils.toString(entity));			
            
            LOGGER.info(metodo+"HTTP Response: " + risposta.getBody());	 
*/			            
	        	       	
 		return risposta;
	}

	public AgeaAmsWsResponse callPutService(String callId, String serviceName, String jsonDati, URL url) throws JobMotoriException {
		String metodo = callId + "[callPutService] - [" + serviceName + "] ";
		AgeaAmsWsResponse risposta = new AgeaAmsWsResponse();
		String responseBody = null;
		int responseCode = 0;
		
		try {
			final HttpClientBuilder clientBuilder = HttpClientBuilder.create();
			clientBuilder.useSystemProperties();			
			clientBuilder.setSSLContext(new SSLContextBuilder().loadTrustMaterial(null, TrustAllStrategy.INSTANCE).build());
			clientBuilder.setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE);

			CloseableHttpClient httpclient = clientBuilder.build();

			URI uri = new URI(url.getProtocol(), url.getUserInfo(), url.getHost(), url.getPort(), url.getPath(),
					url.getQuery(), url.getRef());

			HttpPut httpPut = new HttpPut(uri.toString());

			StringEntity strEntity = new StringEntity(jsonDati, ContentType.APPLICATION_JSON);
			httpPut.setEntity(strEntity);
			httpPut.setHeader("Content-type", "application/json");
			
			final String wsApiKey = getCfgParam(CFGParametroConstants.AGEA_AMS_WS_API_KEY, LOGGER);
			httpPut.setHeader("X-API-KEY", wsApiKey);

			final String wsHost = getCfgParam(CFGParametroConstants.AGEA_AMS_HOST_REVERSE_PROXY, LOGGER);
			httpPut.setHeader("Host", wsHost);

			LOGGER.info(metodo + "HTTP Request: " + httpPut.getRequestLine());

			// ************ decommentare per test in locale
			
			  LOGGER.info(metodo + " debug from File: "); 
			  //** test senza errori -> staus ok
			 
			  responseBody = "OK -:-:-:- "+jsonDati;
			  responseCode = 200;
			  risposta.setCode(responseCode);
			  risposta.setBody(responseBody);
			/********************************************************************/

			// ************ commentare per test in locale
/*			CloseableHttpResponse response = httpclient.execute(httpPut);
			LOGGER.info(metodo + "HTTP Response status: " + response.getStatusLine().toString());
			
			HttpEntity entity = response.getEntity();

			risposta.setCode(response.getStatusLine().getStatusCode());
			risposta.setBody(EntityUtils.toString(entity));
*/
			  
			  LOGGER.info(metodo + "HTTP Response: " + risposta.toString());
		} catch (Exception e) {
			LOGGER.debug(metodo + e.getStackTrace());
			throw new JobMotoriException(e.toString(), ResultJob.EXIT_KO);
		}
		
		return risposta;
	}
	
	//Metodo 2.7 del doc AGEA
	public Azienda callServiceAzienda(String callId, Long idEsito, String cuaa, String annoCampagna, ConnectionInterface con) throws JobMotoriException  {        
		String metodo =  callId + "[callServiceAzienda] - ";		
		Azienda azienda=null;
		
        try {
	    	String endpoint = getAmsEndpoint("v4", LOGGER); //getCfgParam(CFGParametroConstants.AGEA_AMS_ENDPOINT, LOGGER);				    		
	    			
	    	endpoint += "azienda/" + cuaa + "?annoCampagna=" + annoCampagna + "&flagMotivazione=1";
			URL url = new URL(endpoint);

			AgeaAmsWsResponse risposta = callServiceAMS(callId, AgeaAmsWsUtil.SERVICE_NAME_AZIENDA, cuaa, url);
			
	        this.insertResponseXML(callId, AgeaAmsWsUtil.SERVICE_NAME_AZIENDA, idEsito, cuaa, String.valueOf(risposta.getCode()),  
	        						url.toString(), null, risposta.getBody(), con, Integer.parseInt(annoCampagna));
	        
	        if (risposta.getCode()!=200){	        	
        		String msgErrore="";
        	
	        	msgErrore = "Errore chiamata WS: " + risposta.getCode() + " - " + risposta.getBody();
	        	
	        	LOGGER.info(metodo+msgErrore);
				throw new JobMotoriException(msgErrore, ResultJob.EXIT_KO);				        		        	
	        }

	        
			if( (risposta!=null) && (risposta.getBody()!=null) ){
				ObjectMapper objectMapper = new ObjectMapper();
				azienda = objectMapper.readValue(risposta.getBody(), Azienda.class);
			}
			
		} catch(JobMotoriException e){
			LOGGER.error(metodo + e.getErrorMessage(),e);
			throw new JobMotoriException(e.getErrorMessage(), ResultJob.EXIT_KO);
		} catch (Exception e) {
			LOGGER.debug(metodo + e.getStackTrace());			
			throw new JobMotoriException(e.toString(), ResultJob.EXIT_KO);
		}

		return azienda;		
	}
	
	//Metodo 2.5 del doc AGEA
	public Azienda callServiceAziendaOnlyApp(String callId, Long idEsito, String cuaa, String annoCampagna, ConnectionInterface con) throws JobMotoriException  {        
		String metodo =  callId + "[callServiceAziendaOnlyApp] - ";		
		Azienda azienda=null;
		
        try {
	    	String endpoint = getAmsEndpoint("v1", LOGGER); //getCfgParam(CFGParametroConstants.AGEA_AMS_V1_ENDPOINT, LOGGER);

	    	endpoint += "azienda/" + cuaa + "/appezzamento?annoCampagna=" + annoCampagna;
			URL url = new URL(endpoint);

			AgeaAmsWsResponse risposta = callServiceAMS(callId, AgeaAmsWsUtil.SERVICE_NAME_ELENCO_APP, cuaa, url);
			
	        this.insertResponseXML(callId, AgeaAmsWsUtil.SERVICE_NAME_ELENCO_APP, idEsito, cuaa, String.valueOf(risposta.getCode()),  
	        						url.toString(), null, risposta.getBody(), con, Integer.parseInt(annoCampagna));
	        
	        if (risposta.getCode()!=200){	        	
        		String msgErrore="";
        	
	        	msgErrore = "Errore chiamata WS: " + risposta.getCode() + " - " + risposta.getBody();
	        	
	        	LOGGER.info(metodo+msgErrore);
				throw new JobMotoriException(msgErrore, ResultJob.EXIT_KO);				        		        	
	        }

	        
			if( (risposta!=null) && (risposta.getBody()!=null) ){
				ObjectMapper objectMapper = new ObjectMapper();
				azienda = objectMapper.readValue(risposta.getBody(), Azienda.class);
			}
			
		} catch(JobMotoriException e){
			LOGGER.error(metodo + e.getErrorMessage(),e);
			throw new JobMotoriException(e.getErrorMessage(), ResultJob.EXIT_KO);
		} catch (Exception e) {
			LOGGER.debug(metodo + e.getStackTrace());			
			throw new JobMotoriException(e.toString(), ResultJob.EXIT_KO);
		}

		return azienda;		
	}
	
	//Metodo 2.6 del doc AGEA
	public Appezzamenti callServiceAppezzamento(String callId, Long idEsito, String cuaa, String annoCampagna, String idAppeDettSIAN, ConnectionInterface con) throws JobMotoriException  {        
		String metodo =  callId + "[callServiceAppezzamento] - ";		
		Appezzamenti appez = null;
		
        try {
	    	String endpoint = getAmsEndpoint("v4", LOGGER); //getCfgParam(CFGParametroConstants.AGEA_AMS_ENDPOINT, LOGGER);

	    	endpoint += "azienda/" + cuaa + "/appezzamento/" + idAppeDettSIAN + "?annoCampagna=" + annoCampagna + "&flagMotivazione=1";
			URL url = new URL(endpoint);

			AgeaAmsWsResponse risposta = callServiceAMS(callId, AgeaAmsWsUtil.SERVICE_NAME_APPEZZAMENTO, cuaa, url);
			
	        this.insertResponseXML(callId, AgeaAmsWsUtil.SERVICE_NAME_APPEZZAMENTO, idEsito, cuaa, String.valueOf(risposta.getCode()),  
	        						url.toString(), null, risposta.getBody(), con, Integer.parseInt(annoCampagna));
	        
	        if (risposta.getCode()!=200){	        	
        		String msgErrore="";
        	
	        	msgErrore = "IdAppeDetSIAN: " + idAppeDettSIAN + " - Errore chiamata WS: " + risposta.getCode() + " - " + risposta.getBody();
	        	
	        	LOGGER.info(metodo+msgErrore);
				throw new JobMotoriException(msgErrore, ResultJob.EXIT_KO);				        		        	
	        }

	        
			if( (risposta!=null) && (risposta.getBody()!=null) ){
				ObjectMapper objectMapper = new ObjectMapper();
				
				JsonNode node = objectMapper.readValue(risposta.getBody(), JsonNode.class);				
				((ObjectNode) node).remove("annoCamp");
				((ObjectNode) node).remove("cuaa");
				((ObjectNode) node).remove("domande");
				
				appez = objectMapper.readValue(node.toString(), Appezzamenti.class);
			}
			
		} catch(JobMotoriException e){
			LOGGER.error(metodo + e.getErrorMessage(),e);
			throw new JobMotoriException(e.getErrorMessage(), ResultJob.EXIT_KO);
		} catch (Exception e) {
			LOGGER.debug(metodo + e.getStackTrace());			
			throw new JobMotoriException(e.toString(), ResultJob.EXIT_KO);
		}

		return appez;		
	}
	
	//Metodo 2.4 del doc AGEA
	public ElencoCuaa callServiceElencoAziende(String callId, Long idEsito, Date dataInizio, String annoCampagna, ConnectionInterface con) throws JobMotoriException  {        
		String metodo =  callId + "[callServiceElencoAziende] - ";		
		ElencoCuaa elencoCuaa=null;
		
        try {
	    	String endpoint = getAmsEndpoint("v3", LOGGER); //getCfgParam(CFGParametroConstants.AGEA_AMS_ENDPOINT, LOGGER);
			
	    	SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
	    	sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
	    	String strDataInizio = sdf.format(dataInizio);
	    	
	    	endpoint += "azienda?annoCampagna="+ annoCampagna +"&dataInizio=" + strDataInizio; //2021-01-01T10:00:00Z
			URL url = new URL(endpoint);

			AgeaAmsWsResponse risposta = callServiceAMS(callId, AgeaAmsWsUtil.SERVICE_NAME_ELENCO_AZIENDE, null, url);
			
			this.insertResponseXML(callId, AgeaAmsWsUtil.SERVICE_NAME_ELENCO_AZIENDE, idEsito, null, String.valueOf(risposta.getCode()),  
									url.toString(), null, risposta.getBody(), con, Integer.parseInt(annoCampagna));
	        
	        if (risposta.getCode()!=200){	        	
        		String msgErrore="";
        	
	        	msgErrore = "Errore chiamata WS: " + risposta.getCode() + " - " + risposta.getBody();
	        	
	        	LOGGER.info(metodo+msgErrore);
				throw new JobMotoriException(msgErrore, ResultJob.EXIT_KO);				        		        	
	        }

	        
			if (risposta!=null){
				ObjectMapper objectMapper = new ObjectMapper();
				elencoCuaa = objectMapper.readValue(risposta.getBody(), ElencoCuaa.class);
			}
			
		} catch(JobMotoriException e){
			LOGGER.error(metodo + e.getErrorMessage(),e);
			throw new JobMotoriException(e.getErrorMessage(), ResultJob.EXIT_KO);
		} catch (Exception e) {
			LOGGER.debug(metodo + e.getStackTrace());			
			throw new JobMotoriException(e.toString(), ResultJob.EXIT_KO);
		}

		return elencoCuaa;		
	}
	
	public List<AmsDashEsitiAms> callServiceAmsdashEsiti(String callId, Long idEsito, Date dataInizio, String annoCampagna, ConnectionInterface con) throws JobMotoriException  {        
		
		String metodo =  callId + "[callServiceAmsdashEsiti] - ";		
		List<AmsDashEsitiAms> esiti = new ArrayList<>();
		AgeaAmsDAO ageaAmsDao = GenericDaoImpl.getAgeaAmsDAO();
		try{
			esiti = ageaAmsDao.getAmsdashEsitiNonInviati(true, null, null, con);
									
		}catch (Exception e) {
			LOGGER.debug(metodo + e.getStackTrace());			
			throw new JobMotoriException(e.toString(), ResultJob.EXIT_KO);
		}
		
		return esiti;
	}
	
	public Layers callServiceSegmentazione(String callId, Long idEsito, ConnectionInterface con, int annoCampagna) throws JobMotoriException  {        
		String metodo =  callId + "[callServiceSegmentazione] - ";		
		Layers layers = null;
		
        try {			
	    	String endpoint = getCfgParam(CFGParametroConstants.AGEA_AMS_SEGMENTAZIONE_ENDPOINT, LOGGER);
			
			URL url = new URL(endpoint);

			AgeaAmsWsResponse risposta = callServiceAMS(callId, AgeaAmsWsUtil.SERVICE_NAME_SEGMENTAZIONE, null, url);
			
			this.insertResponseXML(callId, AgeaAmsWsUtil.SERVICE_NAME_SEGMENTAZIONE, idEsito, null, String.valueOf(risposta.getCode()),  url.toString(), null, risposta.getBody(), con, annoCampagna);
	        
	        if (risposta.getCode()!=200){	        	
        		String msgErrore="";
        	
	        	msgErrore = "Errore chiamata WS: " + risposta.getCode() + " - " + risposta.getBody();
	        	
	        	LOGGER.info(metodo+msgErrore);
				throw new JobMotoriException(msgErrore, ResultJob.EXIT_KO);				        		        	
	        }
	        
			if (risposta!=null){
				ObjectMapper objectMapper = new ObjectMapper();
				layers = objectMapper.readValue(risposta.getBody(), Layers.class);
			}
			
		} catch(JobMotoriException e){
			LOGGER.error(metodo + e.getErrorMessage(),e);
			throw new JobMotoriException(e.getErrorMessage(), ResultJob.EXIT_KO);
		} catch (Exception e) {
			LOGGER.debug(metodo + e.getStackTrace());			
			throw new JobMotoriException(e.toString(), ResultJob.EXIT_KO);
		}

		return layers;		
	}
	
	public void insertResponseXML(String callId, String serviceName, Long idEsito, String cuaa, String codRet, String requestString, 
									String requestBody, String responseJson, ConnectionInterface con, int annoCampagna) throws AmotoriException {
		String metodo =  callId + "[insertResponseXML] - ";
		try {							
			LOGGER.debug(metodo + "start");
			
			AgeaAmsDAO ageaAmsDao = GenericDaoImpl.getAgeaAmsDAO();	
			ageaAmsDao.insertAgeaAmsResponse(idEsito, cuaa, codRet, serviceName, requestString, requestBody, responseJson, con, annoCampagna);
						
		} catch (Exception e) {
			LOGGER.debug(metodo + e.getStackTrace());
			throw new JobMotoriException(e.toString(), ResultJob.EXIT_KO);
		}
		
		LOGGER.debug(metodo + "end");
	}
	
	public String callAmsDashApi(String callId, Long idEsito, String cuaa, int annoCampagna, List<AmsDashAzienda> lstDashAzienda, ConnectionInterface con) throws AmotoriException  {        
		String metodo =  callId + "[callAmsDashApi] - ";
		String risposta = null;
		int responseCode = 0;
		String responseBody = null;
		String strURL = null;
		String bodyJSON = null;
		
		try {													
		    
	    	String endpoint = getCfgParam(CFGParametroConstants.AGEA_AMS_AMSDASH_ENDPOINT, LOGGER);		    	
	    	URL url = new URL(endpoint);	
			strURL = url.toString();
	    	
		    final HttpClientBuilder clientBuilder = HttpClientBuilder.create();
		    clientBuilder.useSystemProperties();
		    clientBuilder.setSSLContext(new SSLContextBuilder().loadTrustMaterial(null, TrustAllStrategy.INSTANCE).build());
		    clientBuilder.setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE);	    

		    CloseableHttpClient httpclient = clientBuilder.build();
    		
			URI uri = new URI(url.getProtocol(), url.getUserInfo(), url.getHost(), url.getPort(), url.getPath(), url.getQuery(), url.getRef());
	    	                                        
            HttpPost httpPost = new HttpPost(uri.toString());
        		
            ObjectMapper mapper = new ObjectMapper();  
            
			bodyJSON = mapper.writeValueAsString(lstDashAzienda);		 
			
			bodyJSON = prepareJsonForAmsDash(bodyJSON);
			
			LOGGER.info(metodo+"HTTP Request body: " + bodyJSON); 
			
	        StringEntity strEntity = new StringEntity(bodyJSON, ContentType.APPLICATION_JSON);
	        httpPost.setEntity(strEntity);      
	        	        	       	      
            LOGGER.info(metodo+"HTTP Request: " + httpPost.getRequestLine());   

  
            //************* Decommentare per test in locale ***************************
/*
            responseCode=500;
     
            responseBody="{"
            		+ " \"status\" : 500, "
            		+ " \"error\" : \"INTERNAL_SERVER_ERROR\", "
            		+ " \"type\" : \"\", "
            		+ " \"code\" : 500, "
            		+ " \"timestamp\" : \"2023-12-15T09:16:43.901+00:00\", "
            		+ " \"title\" : \"Internal Server Error\", "
            		+ " \"details\" : \"something was wrong... please check the logs on server side\", "
            		+ " \"subErrors\" : [ { "
        			+ " \"subErrorType\" : \"InternalServerSubError\", "
        			+ " \"reason\" : \"JSON parse error: Unrecognized field \"ragioneSociale\" \", "
        			+ " \"parameter\" : \"exception\" "
				+ "  } ] "
				+ " }";
            
            responseCode=200;
            responseBody="{ \"totaleDomandeCaricate\" : 1 }";
*/
            //******************************************************************************
            
           
            //******* commentare per test in locale **********************************************
	        CloseableHttpResponse response = httpclient.execute(httpPost);	
				        
	        HttpEntity entity = response.getEntity();	    		        	                    

            LOGGER.info(metodo+"HTTP Response status: " + response.getStatusLine().toString());	               
            
            responseCode = response.getStatusLine().getStatusCode();
	        responseBody = EntityUtils.toString(entity);		
	        
	        //*************************************************************************************
	        
	        LOGGER.info(metodo+"HTTP Response body: " + responseBody);	     
            
	        
	        if (responseCode!=200){	        	
        		String msgErrore="";
        	
	        	msgErrore = "Errore chiamata AMSDASH-API: " + responseCode + " - " + responseBody;
	        	
	        	LOGGER.info(metodo+msgErrore);
				throw new JobMotoriException(msgErrore, ResultJob.EXIT_KO);		
		        		        	
	        }
	       	       
	        Map<String,String> jsonMap = mapper.readValue(responseBody, HashMap.class);
	        String totDomCaricate = String.valueOf(jsonMap.get("totaleDomandeCaricate"));
	        
			risposta = totDomCaricate;

		} catch(JobMotoriException e){
			LOGGER.error(metodo + e.getErrorMessage(),e);
			if(responseBody==null) responseBody=e.getErrorMessage();			
			throw new JobMotoriException(e.getErrorMessage(), ResultJob.EXIT_KO);
		} catch (Exception e) {
			LOGGER.debug(metodo + e.getStackTrace());
			if(responseBody==null) responseBody=e.toString();
			throw new JobMotoriException(e.toString(), ResultJob.EXIT_KO);
		} finally {
			
			this.insertResponseXML(callId, AgeaAmsWsUtil.SERVICE_NAME_INVIO_AMSDASH, idEsito, cuaa, String.valueOf(responseCode), strURL, bodyJSON, responseBody, con, annoCampagna);	
		}				        

 		return risposta;
	}
		
	public IndiciNdvi callServiceNDVI(String callId, String cuaa, Long idAppeSIAN, String annoCampagna, Long idEsito, ConnectionInterface con) 
			throws KeyManagementException, NoSuchAlgorithmException, KeyStoreException, URISyntaxException, 
				   ClientProtocolException, IOException, AmotoriException, ConnectionException  {      
		
		String metodo =  callId + "[callServiceNDVI] - ";		
		IndiciNdvi indici = null;
		
    	String endpoint = getAmsEndpoint("v1", LOGGER); //getCfgParam(CFGParametroConstants.AGEA_AMS_V1_ENDPOINT, LOGGER);		
    	endpoint += "ndvi/azienda/" + cuaa + "/idAppeSIAN/" + idAppeSIAN + "?annoCampagna=" + annoCampagna;
		URL url = new URL(endpoint);

		LOGGER.debug(metodo + "URL: " + url.toString());
		
		AgeaAmsWsResponse risposta = callServiceAMS(callId, AgeaAmsWsUtil.SERVICE_NAME_NDVI, cuaa, url);			        
	    
		//Inserisco nella response solo se presente l'IdEsito, ovvero se chiamato dal framework motori
		if( (idEsito!=null) && (con!=null) ){
			this.insertResponseXML(callId, AgeaAmsWsUtil.SERVICE_NAME_NDVI, idEsito, cuaa, String.valueOf(risposta.getCode()),  url.toString(), null, risposta.getBody(), con, Integer.parseInt(annoCampagna));			
		}

		if(risposta!=null){
			if(risposta.getCode()==200){
				ObjectMapper objectMapper = new ObjectMapper();				
				try {
					indici = objectMapper.readValue(risposta.getBody(), IndiciNdvi.class);
				} catch (IOException e) {
					LOGGER.error(metodo + e.getMessage(),e);
					throw new JobMotoriException(e.getMessage(), 500);
				}
			}else{
				throw new JobMotoriException(risposta.getBody(), risposta.getCode());
			}
		}
		
		return indici;		
	}
	
	public void callProcedureSyncLayerSegmentazione(String callId, Long idEsito, ConnectionInterface con) throws AmotoriException {
		ResultProcedure resultProc = null;
		String metodo = callId + "callProcedureSyncLayerSegmentazione ";
		
		LOGGER.debug(metodo + "start");

		InputProcedure inputProc = new InputProcedure();        
		inputProc.setPackageName(AgeaAmsWsUtil.PACKAGE_AGEA_AMS);
		inputProc.setProcedureName(AgeaAmsWsUtil.SINCRONIZZA_LAYER_SEGMENTAZIONE_PROCEDURE);
		Parameter[] paramProcedure = new Parameter[3];
		
		Parameter paramEsito = new Parameter();
		paramEsito.setName("p_id_esito");
		paramEsito.setValue(Long.toString(idEsito));
		paramEsito.setType(Types.VARCHAR);
		paramProcedure[0] = paramEsito;
		
		Parameter paramMsgOut = new Parameter();
		paramMsgOut.setName("p_msg_out");
		paramMsgOut.setType(Types.VARCHAR);
		paramProcedure[1] = paramMsgOut;
		
		Parameter paramCodOut = new Parameter();
		paramCodOut.setName("p_cod_out");
		paramCodOut.setType(Types.INTEGER);
		paramProcedure[2] = paramCodOut;
		
		inputProc.setParameterInput(paramProcedure);
			
		PackageDAO packageDao = getPackageDAO();
		resultProc = packageDao.callGenericProcedureWithParameter(callId, inputProc, con);
		
		if (resultProc != null){
			if(resultProc.getErrorCode() != AgeaAmsWsUtil.PROC_RESULT_OK) {										
				LOGGER.error(metodo + "codice error:"+  resultProc.getErrorCode() +" messaggio: "+ resultProc.getMessage());
				
				String errorProc = metodo + resultProc.getMessage() + callId;
				if(resultProc.getErrorCode() == AgeaAmsWsUtil.PROC_RESULT_KO_ANOMALIA_DB){
					throw new OracleProcedureMotoriException(errorProc, ResultJob.EXIT_KO);
				} else {
					throw new JobMotoriException(errorProc, ResultJob.EXIT_KO);
				}							
			}
		}else{
			LOGGER.debug(metodo + AgeaAmsWsUtil.MSG_ERR_RESULT_PROCEDURA_NULL);
			
			String errorProc = metodo + AgeaAmsWsUtil.MSG_ERR_RESULT_PROCEDURA_NULL + callId;
			this.callLogAnomaliaService(idEsito, "*", errorProc,callId);
			throw new JobMotoriException(errorProc, ResultJob.EXIT_KO);
		}
		
		LOGGER.debug(metodo + "end");
	}
	
	public void callProcedureSyncAtto(String callId, Long idEsito, String cuaa, String annoCampagna, ConnectionInterface con) throws AmotoriException {
		ResultProcedure resultProc = null;
		String metodo = callId + "callProcedureSyncAtto ";
		
		LOGGER.debug(metodo + "start");

		InputProcedure inputProc = new InputProcedure();        
		inputProc.setPackageName(AgeaAmsWsUtil.PACKAGE_AGEA_AMS);
		inputProc.setProcedureName(AgeaAmsWsUtil.SINCRONIZZA_ATTO_PROCEDURE);
		Parameter[] paramProcedure = new Parameter[5];
		
		Parameter paramEsito = new Parameter();
		paramEsito.setName("p_id_esito");
		paramEsito.setValue(Long.toString(idEsito));
		paramEsito.setType(Types.VARCHAR);
		paramProcedure[0] = paramEsito; 
		
		Parameter paramCuaa = new Parameter();
		paramCuaa.setName("p_cuaa");
		paramCuaa.setValue(cuaa);
		paramCuaa.setType(Types.VARCHAR);
		paramProcedure[1] = paramCuaa;
		
		Parameter paramAnnoCamp = new Parameter();
		paramAnnoCamp.setName("p_anno_campagna");
		paramAnnoCamp.setValue(annoCampagna);
		paramAnnoCamp.setType(Types.INTEGER);
		paramProcedure[2] = paramAnnoCamp;
		
		Parameter paramMsgOut = new Parameter();
		paramMsgOut.setName("p_msg_out");
		paramMsgOut.setType(Types.VARCHAR);
		paramProcedure[3] = paramMsgOut;
		
		Parameter paramCodOut = new Parameter();
		paramCodOut.setName("p_cod_out");
		paramCodOut.setType(Types.INTEGER);
		paramProcedure[4] = paramCodOut;
		
		inputProc.setParameterInput(paramProcedure);
			
		PackageDAO packageDao = getPackageDAO();
		resultProc = packageDao.callGenericProcedureWithParameter(callId, inputProc, con);
		
		if (resultProc != null){
			if(resultProc.getErrorCode() != AgeaAmsWsUtil.PROC_RESULT_OK) {										
				LOGGER.error(metodo + "codice error:"+  resultProc.getErrorCode() +" messaggio: "+ resultProc.getMessage());
				
				String errorProc = metodo + resultProc.getMessage() + callId;
				if(resultProc.getErrorCode() == AgeaAmsWsUtil.PROC_RESULT_KO_ANOMALIA_DB){
					throw new OracleProcedureMotoriException(errorProc, ResultJob.EXIT_KO);
				} else {
					throw new JobMotoriException(errorProc, ResultJob.EXIT_KO);
				}							
			}
		}else{
			LOGGER.debug(metodo + AgeaAmsWsUtil.MSG_ERR_RESULT_PROCEDURA_NULL);
			
			String errorProc = metodo + AgeaAmsWsUtil.MSG_ERR_RESULT_PROCEDURA_NULL + callId;
			this.callLogAnomaliaService(idEsito, "*", errorProc,callId);
			throw new JobMotoriException(errorProc, ResultJob.EXIT_KO);
		}
		
		LOGGER.debug(metodo + "end");
	}
	
	private boolean sendAziendaToAmsDash(String callId, Long idEsito, String cuaa, String annoCampagna, Azienda azienda, long idAmsAzi, ConnectionInterface con) throws AmotoriException, IOException {
		String metodo =  callId + "[sendAziendaToAmsDash] - ";
		boolean retVal = false;
		try {
			//chiamo il package per la sincronizzazione con SISCO 
			//per recuperare l'ID_ATTO dal CUAA
			callProcedureSyncAtto(callId, idEsito, cuaa, annoCampagna, con);
								
			List<AgeaAmsAziendaDomanda> lstAziendaDomanda;
			List<AmsDashAzienda> lstDashAzienda= new ArrayList<>();
			AmsDashAzienda dashAzienda;
			
			AgeaAmsDAO ageaAmsDao = GenericDaoImpl.getAgeaAmsDAO();
			lstAziendaDomanda = ageaAmsDao.getDatiAziendaDomanda(idAmsAzi, con);
			 										
			boolean foundError = false;
			//recupero gli idAtto univoci dalla lista
			HashMap<String, String> domande = new HashMap<>();
			HashMap<String, Double> appSuperficie = new HashMap<>();
			for (AgeaAmsAziendaDomanda ad : lstAziendaDomanda) {
										
				if (ad.getIdAtto()==null) {
					foundError=true;					
					//segno l'anomalia senza interrompere l'esecuzione del servizio
					this.callLogAnomaliaService(idEsito, cuaa, "Non si puo' procedere con il calcolo dell'IdAtto e/o RagioneSociale per l'IdAppeDettOPR=" + ad.getIdAppeDettOPR() + " e il CodRegimeDiAiuto=" + ad.getCodRegimeDiAiuto(), callId);
				
				} else {							
					if (!domande.containsKey(ad.getIdAtto()) ){
						domande.put(ad.getIdAtto(), ad.getRagioneSociale());
					}
					
					appSuperficie.put(ad.getIdAppeDettOPR(), ad.getSuperficie());
				}
			}
				
			//se non ci sono stati errori invio gli esiti ad AMSDASH
			if (!foundError){				
				ObjectMapper mapper = new ObjectMapper(); 
				
				String aziendaJson = mapper.writeValueAsString(azienda); 
				Azienda aziendaCopy;
				
				//Per tutti i diversi IdAtto che ci sono creo un'istanza della DashAzienda e rimuovo i flags che non corrispondono a questo IdAtto
				for (Map.Entry<String, String> domanda : domande.entrySet()) {
					String idAttoDom = domanda.getKey();
					String ragSocDom = domanda.getValue();
					
					dashAzienda = new AmsDashAzienda();
					aziendaCopy = mapper.readValue(aziendaJson, Azienda.class);
					dashAzienda.importFromAzienda(aziendaCopy , Integer.valueOf(idAttoDom), ragSocDom);
					
					//analizzo tutti i flag di tutti gli appezzamenti per lasciare per ogni IDAtto solo i flag corrispondenti
					
					ArrayList<Appezzamenti> lstApzToRemove = makeAppezzamentiForAmsDash(dashAzienda, appSuperficie, lstAziendaDomanda, idAttoDom);				
					
					//rimuovo i flag che non corrispondono a quell'IdAtto
					for (Appezzamenti apz : lstApzToRemove) {
						dashAzienda.getAppezzamenti().remove(apz);
					}					
	
					lstDashAzienda.add(dashAzienda);
					
				}
		
				//invio i dati ad AMSDASH
				callAmsDashApi(callId, idEsito, cuaa, Integer.parseInt(annoCampagna), lstDashAzienda, con);
				retVal = true;
				
			}

			return retVal;
			
		} catch(JobMotoriException e){
			LOGGER.error(metodo + e.getErrorMessage(),e);
			throw new JobMotoriException(e.getErrorMessage(), ResultJob.EXIT_KO);
		} catch (Exception e) {
			LOGGER.debug(metodo + e.getStackTrace());			
			throw new JobMotoriException(e.toString(), ResultJob.EXIT_KO);
		}
		
	}

	private static ArrayList<Appezzamenti> makeAppezzamentiForAmsDash(AmsDashAzienda dashAzienda, HashMap<String, Double> appSuperficie, List<AgeaAmsAziendaDomanda> lstAziendaDomanda, String idAttoDom) throws Exception {
		
		ArrayList<Appezzamenti> lstApzToRemove = new ArrayList<>();
		for (Appezzamenti app : dashAzienda.getAppezzamenti()) {					
			
			if ("precalcolo".equalsIgnoreCase(app.getTipoCalcolo())) {	
				lstApzToRemove.add(app);
				
			}else {		
			
				app.setSuperficie(appSuperficie.get(app.getIdAppeDettOPR()));
				
				ArrayList<Flag> lstFlagsToRemove = new ArrayList<>();
					
				for (Flag f : app.getFlags()) {
					
					String idAttoFlag = null;
					for (AgeaAmsAziendaDomanda ad : lstAziendaDomanda) {													
							
						if ( (app.getIdAppeDettOPR().equalsIgnoreCase(ad.getIdAppeDettOPR())) && (f.getCodRegimeDiAiuto().equalsIgnoreCase(ad.getCodRegimeDiAiuto())) )		{
							idAttoFlag = ad.getIdAtto();
							
							//aggiungo all'appezzamento queste ulteriori info recuperate dalla vista delle superfici di sisco
							app.setCodiceEnte(ad.getCodiceEnte());
							app.setDescrizioneEnte(ad.getDescrizioneEnte());
							app.setCodiceSede(ad.getDescrizioneSede());
							app.setDescrizioneSede(ad.getDescrizioneSede());
							
							break;
						}
					}																									
													
					if( (idAttoFlag==null) || (!idAttoFlag.equalsIgnoreCase(idAttoDom)) ){
						lstFlagsToRemove.add(f);									
					}
				}
				
				//rimuovo i flag che non corrispondono a quell'IdAtto
				for (Flag fr : lstFlagsToRemove) {
					app.getFlags().remove(fr);
				}
				
				//rimuovo gli appezzamenti che non hanno flags
				if(app.getFlags().size()<=0){
					lstApzToRemove.add(app);
				}

			}
												
		}		

		return lstApzToRemove;
	}
	
	private static String prepareJsonForAmsDash(String jsonString) throws JobMotoriException {
		String retJson;
        try {
        	JSONParser parser = new JSONParser();
            JSONArray jsonArray = (JSONArray) parser.parse(jsonString);

            for (Object obj : jsonArray) {
                JSONObject jsonObject = (JSONObject) obj;
                JSONArray appezzamenti = (JSONArray) jsonObject.get("appezzamenti");

                for (Object appezzamentoObj : appezzamenti) {
                    JSONObject appezzamento = (JSONObject) appezzamentoObj;
                    JSONArray markers = (JSONArray) appezzamento.get("markers");

                    for (Object markerObj : markers) {
                        JSONObject marker = (JSONObject) markerObj;
                        marker.remove("dateFoto");
                        marker.remove("percentualiRilevate");
                        marker.remove("colturaRilevata");
                    }
                }
            }

            retJson=jsonArray.toJSONString();
            
        } catch (Exception e) {
        	throw new JobMotoriException(e.getMessage(), ResultJob.EXIT_KO);
        }
        
		return retJson;
    }
	
	public boolean  appezzamentoMarker(String cuaa, long idAppeSIAN, int annoCampagna, ConnectionInterface con) throws ConnectionException, AmotoriException{
			
		Boolean isPresen = Boolean.TRUE;
		
		List<AgeaAmsAppezzamentoNumMarkers> makers= new ArrayList<AgeaAmsAppezzamentoNumMarkers>();
		AgeaAmsDAO ageaAmsDao = GenericDaoImpl.getAgeaAmsDAO();
		
		makers=ageaAmsDao.getAppezzamentiByCUAA(cuaa, String.valueOf(annoCampagna), con);
		
		for(AgeaAmsAppezzamentoNumMarkers m: makers){
			if(m.getIdAppeSIAN()==idAppeSIAN && m.getNumeroMarkers()==0){
				return isPresen = Boolean.FALSE;
			}
		}
		
		return isPresen;
		
	}
	
	//Metodo 2.10 del doc AGEA
	public Integer callUpdateEsitiAmsToSian(String callId, Long idEsito, String cuaa, String annoCampagna, List<AmsDashEsitiAms> listAmsdashEsiti, ConnectionInterface con) throws NumberFormatException, AmotoriException{
		
		String metodo =  callId + "[callUpdateEsitiAmsToSian] - ";	
		LOGGER.info("INIZIO - Invio Amsdash_Esiti_Ams per cuaa: "+cuaa+" anno campagna: "+annoCampagna);
		
		try {
			String endpoint = getAmsEndpoint("v1", LOGGER); 	
			
			endpoint += "/bandierine/azienda/" + cuaa;
			URL url = new URL(endpoint);
			
			AgeaAmsDAO ageaAmsDAO = GenericDaoImpl.getAgeaAmsDAO();			
			AmsdashEsiti esitiDaInviare = new AmsdashEsiti();
			List<AmsAppezzamenti> appezzamenti = new ArrayList();
			List<Integer> lstId = new ArrayList();
			Integer cntEsitiElab = 0;
			esitiDaInviare.setCuaa(cuaa);
			esitiDaInviare.setAnnoCamp(Integer.valueOf(annoCampagna));

			for (AmsDashEsitiAms esiti : listAmsdashEsiti) {
				AmsAppezzamenti appezzamento = new AmsAppezzamenti();
				appezzamento.setCodRegimeDiAiuto(esiti.getCodRegAiuto());
				appezzamento.setIdAppeDettSIAN(esiti.getIdAppeDettSian());
				appezzamento.setEsitoFlag(esiti.getEsitoBandiera());
				appezzamento.setMotivoCambiamento(esiti.getMotivoCambiamento());

				appezzamenti.add(appezzamento);
				lstId.add(esiti.getId());
				cntEsitiElab += 1;
			}

			esitiDaInviare.setAppezzamenti(appezzamenti);

			ObjectMapper objectMapper = new ObjectMapper();
			String jsonDati = objectMapper.writeValueAsString(esitiDaInviare);

			LOGGER.info(jsonDati);
			
			AgeaAmsWsResponse response = callPutService(callId, AgeaAmsWsUtil.SERVICE_NAME_AMSDASH_ESITI_AMS, jsonDati, url);				        
			
			//Inserisco nella response solo se presente l'IdEsito, ovvero se chiamato dal framework motori
			this.insertResponseXML(callId, AgeaAmsWsUtil.PARAM1_SCARICO_ESITI_MODIFICATI, idEsito, cuaa, String.valueOf(response.getCode()), url!=null? url.toString() : null, jsonDati, response.getBody()!=null?response.getBody():null, con, Integer.parseInt(annoCampagna));							
			
			if(response.getCode() == 200){

				ageaAmsDAO.saveDataInvioForAmsdashEsiti(lstId, con);
			}else{
				LOGGER.debug(metodo + "ErrorCode:- "+response.getCode()+" - Description:- "+response.getBody());	
				this.callLogAnomaliaService(idEsito,cuaa,"ErrorCode:- "+response.getCode()+" - Description:- "+response.getBody(), callId);
			}
			
			return cntEsitiElab;
			
		} catch (Exception e) {
			LOGGER.debug(metodo + e.getStackTrace());	
			throw new JobMotoriException(e.toString(), ResultJob.EXIT_KO);
		}
	
	}

	/* Procedura per sincronizzare la tabella del gruppo pagamenti (AGEA_AMSDASH_ESITI_AGEA) con la vista Motori (V_AGEA_AMS_AMSDASH) */	
	private void callProcedureSincronizzaTabellaPagamenti(String callId, Long idEsito, Long idAmsAzi, ConnectionInterface con) throws AmotoriException { 
		ResultProcedure resultProc = null;
		String metodo = callId + "callProcedureSincronizzaTabellaPagamenti - ";
		
		LOGGER.debug(metodo + "start");

		InputProcedure inputProc = new InputProcedure();        
		inputProc.setPackageName(AgeaAmsWsUtil.PACKAGE_AGEA_AMS);
		inputProc.setProcedureName(AgeaAmsWsUtil.SINCRONIZZA_PAGAMRNTI);
		Parameter[] paramProcedure = new Parameter[4];
		
		Parameter paramEsito = new Parameter();
		paramEsito.setName("p_id_esito");
		paramEsito.setValue(Long.toString(idEsito));
		paramEsito.setType(Types.VARCHAR);
		paramProcedure[0] = paramEsito; 
		
		Parameter paramIdAziAms = new Parameter();
		paramIdAziAms.setName("p_id_azi_ams");
		paramIdAziAms.setValue(Long.toString(idAmsAzi));
		paramIdAziAms.setType(Types.VARCHAR);
		paramProcedure[1] = paramIdAziAms;
		
		Parameter paramMsgOut = new Parameter();
		paramMsgOut.setName("p_msg_out");
		paramMsgOut.setType(Types.VARCHAR);
		paramProcedure[2] = paramMsgOut;
		
		Parameter paramCodOut = new Parameter();
		paramCodOut.setName("p_cod_out");
		paramCodOut.setType(Types.INTEGER);
		paramProcedure[3] = paramCodOut;
		

		inputProc.setParameterInput(paramProcedure);
			
		PackageDAO packageDao = getPackageDAO();
		resultProc = packageDao.callGenericProcedureWithParameter(callId, inputProc, con);
		
		if (resultProc != null){
			if(resultProc.getErrorCode() != AgeaAmsWsUtil.PROC_RESULT_OK) {										
				LOGGER.error(metodo + "codice error:"+  resultProc.getErrorCode() +" messaggio: "+ resultProc.getMessage());
				
				String errorProc = metodo + resultProc.getMessage() + callId;
				if(resultProc.getErrorCode() == AgeaAmsWsUtil.PROC_RESULT_KO_ANOMALIA_DB){
					throw new OracleProcedureMotoriException(errorProc, ResultJob.EXIT_KO);
				} else {
					throw new JobMotoriException(errorProc, ResultJob.EXIT_KO);
				}							
			}
		}else{
			LOGGER.debug(metodo + AgeaAmsWsUtil.MSG_ERR_RESULT_PROCEDURA_NULL);
			
			String errorProc = metodo + AgeaAmsWsUtil.MSG_ERR_RESULT_PROCEDURA_NULL + callId;
			this.callLogAnomaliaService(idEsito, "*", errorProc,callId);
			throw new JobMotoriException(errorProc, ResultJob.EXIT_KO);
		}
		
		LOGGER.debug(metodo + "end");
	}

	
}

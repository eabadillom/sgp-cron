package com.ferbo.sgp.cron.jobs;

import java.time.LocalDate;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.ferbo.sgp.cron.business.AusenciasBL;

/**<p>Este Job debe verificar las ausencias del día anterior. Si un empleado no tiene
 * información en la tabla det_registro del día anterior, el proceso agrega un
 * registro con status de AUSENCIA.</p>
 */
public class JobAusencias implements Job {

	private static final Logger log = LogManager.getLogger(JobAusencias.class);

	@Override
	public void execute(JobExecutionContext jec) throws JobExecutionException {
		AusenciasBL ausenciasBO;

		try {
			log.info("Inicia el proceso para generar los registros de ausencias");
			LocalDate ayerInicio = LocalDate.now().minusDays(1);
			
			ausenciasBO = new AusenciasBL();
			ausenciasBO.generarRegistros(ayerInicio);

			log.info("Finaliza el proceso para generar los registros de ausencias");
		} catch (Exception ex) {
			log.error("Sucedio un error inesperado...", ex);
			throw new JobExecutionException("Sucedio un error inesperado.");
		}
	}

}

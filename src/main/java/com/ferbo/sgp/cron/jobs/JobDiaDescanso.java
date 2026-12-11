package com.ferbo.sgp.cron.jobs;

import java.time.LocalDate;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.ferbo.sgp.cron.business.DiaDescansoBL;
import com.ferbo.sgp.tools.exceptions.SGPException;

public class JobDiaDescanso implements Job {

	public static final Logger log = LogManager.getLogger(JobDiaDescanso.class);

	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {
		DiaDescansoBL diaDescansoBO;
		
		try {
			
			LocalDate diaSiguiente;
			diaSiguiente = LocalDate.now().plusDays(1);
			
			log.info("Inicia el proceso para registro de dias de descanso de los empleados ({})", diaSiguiente);
			diaDescansoBO = new DiaDescansoBL();
			diaDescansoBO.generarDescansos(diaSiguiente);
			
			log.info("Termina el proceso para registro de días de descanso de los empleados.");

		} catch (SGPException ex) {
			throw new JobExecutionException(ex.getMessage());
		}
	}
}

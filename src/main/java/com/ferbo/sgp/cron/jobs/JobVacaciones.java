package com.ferbo.sgp.cron.jobs;

import java.time.LocalDate;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.ferbo.sgp.cron.business.VacacionesBL;

public class JobVacaciones implements Job {

    private static final Logger log = LogManager.getLogger(JobVacaciones.class);
    
    @Override
    public void execute(JobExecutionContext jec) throws JobExecutionException {
    	VacacionesBL vacacionesBO;
    	
        try {
        	log.info("Inicia el proceso para generar el nuevo periodo vacacional de los empleados");
        	vacacionesBO = new VacacionesBL();
        	vacacionesBO.generarPeriodos(LocalDate.now());
            log.info("Finaliza el proceso para generar el nuevo periodo vacacional de los empleados");
        } catch (Exception ex) {
            log.error("Sucedio un error inesperado: " + ex.getMessage());
            throw new JobExecutionException("Sucedio un error inesperado.");
        }

    }

}

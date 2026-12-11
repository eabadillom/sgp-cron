package com.ferbo.sgp.cron.jobs;

import java.time.LocalDate;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import com.ferbo.sgp.cron.business.DiaNoLaboralBL;
import com.ferbo.sgp.tools.exceptions.SGPException;

/**<p>Este Job se ejecuta a las 23:45 hrs, para verificar si el día siguiente se trata
 * de un DIA NO LABORAL, ya sea obligatorio (marcado por la LFT) o no obligatorio
 * (otorgado por el patrón de manera voluntaria).</p>
 * <p>En caso de tratarse de un día obligatorio, se guardará en la tabla DET_REGISTRO
 * su correspondiente registro de DESCANSO OBLIGATORIO a cada uno de los empleados
 * activos en el sistema.</p>
 * <p>En caso de tratarse de un día no obligatorio, también se guardará el registro
 * correspondiente de DESCANSO NO OBLIGATORIO.</p>
 * 
 * <p>
 * Los códigos usados para los descansos son los siguientes:
 * <ul>
 * <li>D: Descanso (usado para el descanso semanal del empleado).</li>
 * <li>O: Descanso obligatorio (usado para los días festivos marcados por la Ley Federal del Trabajo).</li>
 * <li>N: Descanso NO obligatorio (usado para los días que el patrón proporciona de manera voluntaria).</li>
 * </ul>
 * </p>
 */
public class JobNoLaboral implements Job {

    private static final Logger log = LogManager.getLogger(JobNoLaboral.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
    	
        LocalDate fecha = LocalDate.now().plusDays(1);
        DiaNoLaboralBL dnlBO = new DiaNoLaboralBL();
        try {
        	log.info("Verificando día no laboral con fecha {}", fecha);
			dnlBO.generarDescansos(fecha);
		} catch (SGPException ex) {
			log.error("Problema para generar los días no laborales...", ex);
		}
    }
}

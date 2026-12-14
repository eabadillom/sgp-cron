package com.ferbo.sgp.cron.business;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.ferbo.sgp.core.dao.AsistenciaDAO;
import com.ferbo.sgp.core.dao.AsistenciaStatusDAO;
import com.ferbo.sgp.core.dao.DiaNoLaboralDAO;
import com.ferbo.sgp.core.dao.PaisDAO;
import com.ferbo.sgp.core.model.Asistencia;
import com.ferbo.sgp.core.model.AsistenciaStatus;
import com.ferbo.sgp.core.model.Empleado;
import com.ferbo.sgp.core.model.Pais;
import com.ferbo.sgp.tools.exceptions.SGPException;

/**El Job corre a las 00:15 hrs todos los días. Determina las ausencias del día anterior (T-1).
 * En caso de que el trabajador deba presentarse a laborar y no tenga registro de asistencia
 * (de cualquier status), este Job deberá agregar en DET_REGISTRO la información con status
 * AUSENCIA (F).
 */
public class DiaDescansoBL {
	
	private static final Logger log = LogManager.getLogger(DiaDescansoBL.class);
	
	public void generarDescansos(LocalDate fecha) throws SGPException {
		List<Empleado> empleados;
		DiaNoLaboralDAO dnlDAO;
		PaisDAO paisDAO;
		Pais pais;
		EmpleadoBL empleadoBO;
		
		try {
			paisDAO = new PaisDAO();
			dnlDAO = new DiaNoLaboralDAO();
			
			pais = paisDAO.buscarPorClave("MX");
			if(dnlDAO.buscar(pais, fecha).isPresent())
				//La fecha indicada es NO laboral, por lo que todos los empleados deberían
				//descansar. Fin del proceso.
				return;
			
			empleadoBO = new EmpleadoBL();
			empleados = empleadoBO.buscarActivos(fecha);
			
			for(Empleado empleado : empleados) {
				this.generarDiaDescanso(fecha, empleado);
			}
			
		} catch(Exception ex) {
			throw new SGPException("Problema con el registro de días de descanso...", ex);
		}
	}
	
	public void generarDiaDescanso(LocalDate fecha, Empleado empleado) {
		Boolean esDiaDescanso;
		AsistenciaStatus statusDescanso;
		AsistenciaDAO asistenciaDAO;
		AsistenciaStatusDAO statusAsistenciaDAO;
		EmpleadoBL empleadoBO = new EmpleadoBL();
		
		Asistencia asistencia;
		
		if(empleado == null) {
			log.warn("Debe indicar un empleado.");
			return;
		}
		
		esDiaDescanso = empleadoBO.esDiaDescanso(empleado, fecha);
		
		if(esDiaDescanso == false) {
			log.info("El empleado {} debe presentarse a laborar el día {}", empleado.getNumero(), fecha);
			return;
		}
		
		try {
			
			asistenciaDAO = new AsistenciaDAO();
			statusAsistenciaDAO = new AsistenciaStatusDAO();
			statusDescanso = statusAsistenciaDAO.buscarPorCodigo("D");
			
			LocalTime lHoraEntrada = empleado.getDatoEmpresarial().getHoraEntrada();
			LocalTime lHoraSalida = empleado.getDatoEmpresarial().getHoraSalida();
			
			LocalDateTime lFechaHoraEntrada = fecha.atTime(lHoraEntrada);
			LocalDateTime lFechaHoraSalida = fecha.atTime(lHoraSalida);
			
			asistencia = new Asistencia();
			asistencia.setEmpleado(empleado);
			asistencia.setStatus(statusDescanso);
			asistencia.setFecha(fecha);
			asistencia.setFechaEntrada(lFechaHoraEntrada);
			asistencia.setFechaSalida(lFechaHoraSalida);
			
			asistenciaDAO.guardar(asistencia);
			
			log.info("Registro de descanso generado para el empleado {} - {}", empleado.getNumero(), fecha);
			
		} catch (SGPException ex) {
			log.warn("Problema para generar el día de descanso del empleado {}", empleado.getNumero(), ex);
		}
	}

}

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

public class AusenciasBL {
	
	private static final Logger log = LogManager.getLogger(AusenciasBL.class);
	
	public void generarRegistros(LocalDate fecha) {
		EmpleadoBL empleadoBO;
		List<Empleado> empleados;
		
		PaisDAO paisDAO;
		Pais pais;
		DiaNoLaboralDAO dnlDAO;
		
		try {
			log.info("Inicia el proceso para generar los registros de ausencias");
			
			paisDAO = new PaisDAO();
			pais = paisDAO.buscarPorClave("MX");
			
			dnlDAO = new DiaNoLaboralDAO();
			
			if(dnlDAO.buscar(pais, fecha).isPresent()) {
				//Si la fecha evaluada es NO Laboral, entonces no es necesario
				//generar registros de ausencia.
				log.info("Dia NO laboral: {}", fecha);
				return;
			}
			
			empleadoBO = new EmpleadoBL();
			empleados = empleadoBO.buscarActivos(fecha);
			
			for(Empleado empleado: empleados) {
				this.generarRegistro(fecha, empleado);
			}
			
			log.info("Finaliza el proceso para generar los registros de ausencias");
		} catch(SGPException ex) {
			log.warn("Problema al momento de generar las ausencias de los empleados:  " + ex.getMessage());
		} catch(Exception ex) {
			log.error("Sucedio un error inesperado...", ex);
		}
	}

	private void generarRegistro(LocalDate fecha, Empleado empleado) {
		AsistenciaDAO asistenciaDAO;
		AsistenciaStatusDAO statusAsistenciaDAO;
		AsistenciaStatus statusAusencia;
		EmpleadoBL empleadoBO;
		
		try {
			if(empleado == null)
				throw new IllegalArgumentException("Debe proporcionar un empleado.");
			
			empleadoBO = new EmpleadoBL();
			
			if(empleadoBO.esDiaDescanso(empleado, fecha)) {
				log.info("El empleado {} {} {} tiene asignado su día de descanso.",
        				empleado.getNombre(), empleado.getPrimerApellido(), empleado.getSegundoApellido());
        		return;
			}
			
			asistenciaDAO = new AsistenciaDAO();
			if(asistenciaDAO.buscar(empleado, fecha).isPresent()) {
				log.error("El empleado ya cuenta con registro de asistencia. No se generará registro.");
				return;
			}
			
			asistenciaDAO = new AsistenciaDAO();
			statusAsistenciaDAO = new AsistenciaStatusDAO();
			statusAusencia = statusAsistenciaDAO.buscarPorCodigo("F");
			
			LocalTime lHoraEntrada = empleado.getDatoEmpresarial().getHoraEntrada();
			LocalTime lHoraSalida = empleado.getDatoEmpresarial().getHoraSalida();
			
			LocalDateTime lFechaHoraEntrada = fecha.atTime(lHoraEntrada);
			LocalDateTime lFechaHoraSalida = fecha.atTime(lHoraSalida);
			
			Asistencia ausencia = new Asistencia();
			
			ausencia.setEmpleado(empleado);
			ausencia.setStatus(statusAusencia);
			ausencia.setFecha(fecha);
			ausencia.setFechaEntrada(lFechaHoraEntrada);
			ausencia.setFechaSalida(lFechaHoraSalida);
			
			asistenciaDAO.guardar(ausencia);
			log.info("Registro de ausencia generado: {} - {}", empleado.getNumero(), fecha);
			
		} catch(Exception ex) {
			log.error("Problema para generar el registro de ausencia del empleado.");
		}
		
	}
}

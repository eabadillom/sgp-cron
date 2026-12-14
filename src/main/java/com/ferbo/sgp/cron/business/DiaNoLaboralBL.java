package com.ferbo.sgp.cron.business;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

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

public class DiaNoLaboralBL {
	
	private static final Logger log = LogManager.getLogger(DiaNoLaboralBL.class);
	
	public void generarDescansos(LocalDate fecha) throws SGPException {
		DiaNoLaboralDAO dnlDAO;
		PaisDAO paisDAO;
		Pais pais;
		
		try {
			paisDAO = new PaisDAO();
			dnlDAO = new DiaNoLaboralDAO();
			
			pais = paisDAO.buscarPorClave("MX");
			dnlDAO.buscar(pais, fecha).ifPresent(dnl -> {
				if(dnl.getObligatorio().booleanValue()) {
					this.generarDescansosObligatorios(dnl.getFecha()); //Se trata de un día OBLIGATORIO.
				} else {
					this.generarDescansosNoObligatorios(dnl.getFecha()); //Se trata de un día NO OBLIGATORIO.
				}
			});
			log.info("La fecha {} está registrada como día laboral. Fin del proceso.", fecha);
		} catch(Exception ex) {
			throw new SGPException("Problema con el registro de días de descanso...", ex);
		}
		
	}
	
	private void generarDescansosObligatorios(LocalDate fecha) {
		AsistenciaStatusDAO statusAsistenciaDAO;
		AsistenciaStatus statusObligatorio;
		EmpleadoBL empleadoBO;
		List<Empleado> empleados;
		
		try {
			statusAsistenciaDAO = new AsistenciaStatusDAO();
			statusObligatorio = statusAsistenciaDAO.buscarPorCodigo(AsistenciaStatus.ST_REG_DESCANSO_OBLIGATORIO);
			
			//Buscar los empleados activos en el sistema...
			empleadoBO = new EmpleadoBL();
			empleados = empleadoBO.buscarActivos(fecha);
			
			for(Empleado empleado : empleados) {
				
				this.generarDescanso(fecha, empleado, statusObligatorio);
			}
			
			
		} catch(Exception ex) {
			log.error("Problema para generar los registros de descanso en día obligatorio...", ex);
		}
		
	}
	
	private void generarDescansosNoObligatorios(LocalDate fecha) {
		
		AsistenciaStatusDAO statusAsistenciaDAO;
		AsistenciaStatus statusNoObligatorio;
		EmpleadoBL empleadoBO;
		List<Empleado> empleados;
		
		try {
			statusAsistenciaDAO = new AsistenciaStatusDAO();
			statusNoObligatorio = statusAsistenciaDAO.buscarPorCodigo(AsistenciaStatus.ST_REG_DESCANSO_NO_OBLIGATORIO);
			
			//Buscar los empleados activos en el sistema...
			empleadoBO = new EmpleadoBL();
			empleados = empleadoBO.buscarActivos(fecha);
			
			for(Empleado empleado : empleados) {
				
				this.generarDescanso(fecha, empleado, statusNoObligatorio);
				
			}
			
		} catch(Exception ex) {
			log.error("Problema para generar los registros de descanso en día NO obligatorio...", ex);
		}
	}
	
	private void generarDescanso(LocalDate fecha, Empleado empleado, AsistenciaStatus status) {
		AsistenciaDAO asistenciaDAO;
		
		try {
			asistenciaDAO = new AsistenciaDAO();
			Optional<Asistencia> registro = asistenciaDAO.buscar(empleado, fecha);
			if(registro.isPresent())
				throw new SGPException(String.format("El empleado ya cuenta con un registro de asistencia: %s, %s, %s",
						empleado.getNumero(), fecha, registro.get().getStatus().getDescripcion()));
			
			if(empleado.getDatoEmpresarial().getHoraEntrada() == null)
				throw new SGPException(String.format("El empleado %s debe tener configurada su hora de entrada.", empleado.getNumero()));
			
			if(empleado.getDatoEmpresarial().getHoraSalida() == null)
				throw new SGPException(String.format("El empleado %s debe tener configurada su hora de salida.", empleado.getNumero()));
			
			LocalTime lHoraEntrada = empleado.getDatoEmpresarial().getHoraEntrada();
			LocalTime lHoraSalida = empleado.getDatoEmpresarial().getHoraSalida();
			
			LocalDateTime lFechaHoraEntrada = fecha.atTime(lHoraEntrada);
			LocalDateTime lFechaHoraSalida = fecha.atTime(lHoraSalida);
			
			Asistencia asistencia = new Asistencia();
			asistencia.setEmpleado(empleado);
			asistencia.setStatus(status);
			asistencia.setFecha(fecha);
			asistencia.setFechaEntrada(lFechaHoraEntrada);
			asistencia.setFechaSalida(lFechaHoraSalida);
			
			asistenciaDAO.guardar(asistencia);
			
			log.info("Dia no laboral registrado: {} - {} - {}", empleado.getNumero(), fecha, status.getDescripcion());
			
		} catch(SGPException ex) {
			log.warn("{}", ex.getMessage());
		} catch(Exception ex) {
			log.error("Problema para generar el registro de descanso del empleado...", ex);
		}
	}
}

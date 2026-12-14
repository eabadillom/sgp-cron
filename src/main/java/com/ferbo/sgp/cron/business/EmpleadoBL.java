package com.ferbo.sgp.cron.business;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.ferbo.sgp.core.model.Empleado;
import com.ferbo.sgp.cron.dao.EmpleadoDAO;
import com.ferbo.sgp.tools.exceptions.SGPException;

public class EmpleadoBL {
	
	private static final Logger log = LogManager.getLogger(EmpleadoBL.class);
	
	public Boolean esDiaDescanso(Empleado empleado, LocalDate fecha) {
		Boolean esDiaDescanso = Boolean.FALSE;
		
		Set<DayOfWeek> diasDescanso = new HashSet<DayOfWeek>();
		
		if(empleado.getDatoEmpresarial().getDiaLunes() == false)
			diasDescanso.add(DayOfWeek.MONDAY);
		if(empleado.getDatoEmpresarial().getDiaMartes() == false)
			diasDescanso.add(DayOfWeek.TUESDAY);
		if(empleado.getDatoEmpresarial().getDiaMiercoles() == false)
			diasDescanso.add(DayOfWeek.WEDNESDAY);
		if(empleado.getDatoEmpresarial().getDiaJueves() == false)
			diasDescanso.add(DayOfWeek.THURSDAY);
		if(empleado.getDatoEmpresarial().getDiaViernes() == false)
			diasDescanso.add(DayOfWeek.FRIDAY);
		if(empleado.getDatoEmpresarial().getDiaSabado() == false)
			diasDescanso.add(DayOfWeek.SATURDAY);
		if(empleado.getDatoEmpresarial().getDiaDomingo() == false)
			diasDescanso.add(DayOfWeek.SUNDAY);
		
		if(diasDescanso.contains(fecha.getDayOfWeek()))
			esDiaDescanso = Boolean.TRUE;
		
		return esDiaDescanso;
	}
	
	public List<Empleado> buscarActivos(LocalDate fecha)
	throws SGPException {
		List<Empleado> empleados = null;
    	EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    	
    	if(fecha == null)
    		throw new IllegalArgumentException("Debe indicar una fecha");
    	
    	empleados = empleadoDAO.buscarActivos(fecha);
    	
    	return empleados;
	}
	
	public Empleado cargar(Integer id) throws SGPException {
		
		if(id == null)
			throw new IllegalArgumentException("Debe proporcionar el id del empleado");
		
		EmpleadoDAO empleadoDAO = new EmpleadoDAO();
		return empleadoDAO.cargar(id)
				.orElseThrow(() -> new SGPException("Empleado no encontrado."));
		
	}

	public void actualizar(Empleado empleado) {
		if(empleado == null)
			throw new IllegalArgumentException("Debe indicar un empleado.");
		
		EmpleadoDAO empleadoDAO = new EmpleadoDAO();
		try {
			empleadoDAO.actualizar(empleado);
		} catch (SGPException ex) {
			log.error("Problema para actualizar la información del empleado...", ex);
		}
		
	}

}

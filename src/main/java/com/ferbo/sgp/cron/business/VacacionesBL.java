package com.ferbo.sgp.cron.business;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.ferbo.sgp.core.dao.ParametroDAO;
import com.ferbo.sgp.core.model.Empleado;
import com.ferbo.sgp.core.model.Vacaciones;
import com.ferbo.sgp.tools.exceptions.SGPException;

public class VacacionesBL {
	
	private final int INCREMENTO_DIAS = 2;
	private final int LIMITE_INCREMENTO_ANUAL = 5;
	private final int INTERVALO_QUINQUENAL = 5;

	private static final Logger log = LogManager.getLogger(VacacionesBL.class);

	public void generarPeriodos(LocalDate fecha) {
		List<Empleado> empleados;
		EmpleadoBL empleadoBO;

		try {
			empleadoBO = new EmpleadoBL();
			empleados = empleadoBO.buscarActivos(fecha);

			for (Empleado empleado : empleados) {
				this.generarPeriodo(fecha, empleado.getId());
			}

		} catch (SGPException ex) {
			log.error("Problema para generar los periodos vacacionales...", ex);
		}

	}

	private void generarPeriodo(LocalDate fecha, Integer idEmpleado) throws SGPException {
		EmpleadoBL empleadoBO = new EmpleadoBL();
		Empleado empleado = empleadoBO.cargar(idEmpleado);
		String sDiasPorPeriodo;
		Integer diasPorPeriodo = 0;

		ParametroDAO parametroDAO;

		if (empleado == null)
			throw new IllegalArgumentException("Debe proporcionar un empleado.");

		if (empleado.getDatoEmpresarial() == null)
			throw new IllegalArgumentException("El empleado no cuenta con información empresarial");
		
		if (empleado.getVacaciones().isEmpty()) {

			parametroDAO = new ParametroDAO();
			sDiasPorPeriodo = parametroDAO.buscarPorClave("DIVAC")
					.orElseThrow(() -> new SGPException("El parámetro DIVAC no está registrado.")).getValor();
			
			diasPorPeriodo = Integer.parseInt(sDiasPorPeriodo);
			Vacaciones periodo = new Vacaciones();
			periodo.setEmpleado(empleado);
			periodo.setFechaInicio(empleado.getDatoEmpresarial().getFechaIngreso());
			periodo.setFechaFin(empleado.getDatoEmpresarial().getFechaIngreso().plusYears(1).minusDays(1));
			periodo.setDiasTotales(diasPorPeriodo);
			periodo.setPrimapagada(Boolean.FALSE);
			periodo.setDiasPagados(0);
			periodo.setDiasPendientesPagados(Boolean.FALSE);
			periodo.setDiasTomados(0);
			
			empleado.getVacaciones().add(periodo);
		} else {
			
			List<Vacaciones> periodosOrdenados = empleado.getVacaciones().stream()
					.sorted(Comparator.comparing(Vacaciones::getFechaInicio)).collect(Collectors.toList());
			int cuantosPeriodosHay = 0;
			Vacaciones ultimoPeriodo = null;
			
			for(Vacaciones periodo : periodosOrdenados) {
				diasPorPeriodo = periodo.getDiasTotales();
				ultimoPeriodo = periodo;
				cuantosPeriodosHay++;
			}
			
			//La fecha actual (fecha) está dentro del último periodo generado.
			//Ya no es necesario generar más periodos.
			if(fecha.compareTo(ultimoPeriodo.getFechaFin()) <= 0)
				return;
			
			while(ultimoPeriodo.getFechaFin().compareTo(fecha) <= 0) {
				cuantosPeriodosHay++;
				
				if(cuantosPeriodosHay <= LIMITE_INCREMENTO_ANUAL) {
					//Durante los primeros 5 años laborales del empleado, los días de vacaciones
					//se incrementan 2 días por año, empezando por 12 días el primer año, 14 días
					//el segundo año, y así sucesivamente hasta el quinto año.
					diasPorPeriodo += INCREMENTO_DIAS;
				} else {
					if(cuantosPeriodosHay % INTERVALO_QUINQUENAL == 0) {
						//Después de los primeros 5 aniversarios, cada 5 años se incrementan en 2
						//días las vacaciones del empleado.
						diasPorPeriodo += INCREMENTO_DIAS;
					}
				}
				
				LocalDate fechaInicio = ultimoPeriodo.getFechaInicio().plusYears(1);
				LocalDate fechaFin = ultimoPeriodo.getFechaFin().plusYears(1);
				
				Vacaciones periodo = new Vacaciones();
				periodo.setEmpleado(empleado);
				periodo.setFechaInicio(fechaInicio);
				periodo.setFechaFin(fechaFin);
				periodo.setDiasTotales(diasPorPeriodo);
				periodo.setPrimapagada(Boolean.FALSE);
				periodo.setDiasPagados(0);
				periodo.setDiasPendientesPagados(Boolean.FALSE);
				periodo.setDiasTomados(0);
				ultimoPeriodo = periodo;
				
				empleado.getVacaciones().add(periodo);
			}
			
			log.info("Ultimo periodo: {}, {} - Fecha actual: {}", ultimoPeriodo.getFechaInicio(), ultimoPeriodo.getFechaFin(), fecha );
		}
		
		empleadoBO.actualizar(empleado);
	}
}

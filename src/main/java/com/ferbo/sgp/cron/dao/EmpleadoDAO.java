package com.ferbo.sgp.cron.dao;

import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import com.ferbo.sgp.core.model.Empleado;

public class EmpleadoDAO extends com.ferbo.sgp.core.dao.EmpleadoDAO {
	
	/**<p>Este método está pensado para cargar la información completa de un sólo empleado.</p>
	 * <p>De momento, sólo está cargando las vacaciones (si las tiene) y la información
	 * empresarial, pero la idea es que se vaya incorporando progresivamente otra información
	 * que se requiera relacionada directamente al empleado.</p>
	 * @param id Identificador (llave primaria) del empleado.
	 * @return Empleado con la información requerida para otros procesos.
	 */
	public Optional<Empleado> cargar(Integer id) {
		EntityManager em = null;
		Empleado model = null;
		String sql = null;
		
		if(id == null)
			throw new IllegalArgumentException("Debe proporcionar un id de empleado.");
		
		try {
			em = this.getEntityManager();
			
			sql = "SELECT e FROM Empleado e "
			    + "JOIN FETCH e.vacaciones "
			    + "JOIN FETCH e.datoEmpresarial "
			    + "WHERE e.id = :id";
			model = em.createQuery(sql, this.modelClass)
					.setParameter("id", id)
					.getSingleResult();
			
			return Optional.of(model);
		} catch(NoResultException ex) {
			return Optional.empty();
		} finally {
			this.close(em);
		}
	}
}

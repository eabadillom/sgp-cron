# Changelog

Todos los cambios importantes en este proyecto serán documentados en este archivo.

Este proyecto sigue versionado semántico (SemVer) y el formato de [Keep a Changelog](https://keepachangelog.com/es-ES/1.0.0/).

---
## [1.3.0] - 2026-12-11
### Added
* Se agrega la clase `com.ferbo.sgp.cron.business.AusenciasBL` que contiene la lógica de negocio para generar las ausencias de los empleados.
* Se agrega la clase `com.ferbo.sgp.cron.business.DiaDescansoBL` que contiene la lógica de negocio para generar los días de descanso semanales de los empleados.
* Se agrega la clase `com.ferbo.sgp.cron.business.DiaNoLaboralBL` que contiene la lógica de negocio para generar los días de descanso (obligatorio y no obligatorio) de los empleados.
* Se agrega la clase `com.ferbo.sgp.cron.business.EmpleadoBL` que contiene la lógica de negocio para la búsqueda de empleados activos en el sistema SGP, determinación de sus días de descanso, entre otros métodos utilitarios.
* Se agrega la clase `com.ferbo.sgp.cron.business.VacacionesBL` que contiene la lógica de negocio para la generación de los periodos laborales y los días de vacaciones que cada empleado tiene derecho al término de cada periodo laboral.
* Se agrega la clase `com.ferbo.sgp.cron.dao.EmpleadoDAO`, que implementa un método personalizado para cargar información del empleado con la información de sus periodos anuales de vacaciones y su información empresarial.

### Changed
* Se actualiza la dependencia `sgp-core` de la versión 0.2.0 a la versión 1.0.0.
* Se elimina la lógica de negocio que se encontraba en la clase `com.ferbo.sgp.cron.jobs.JobAusencias` para trasladarla a la clase `com.ferbo.sgp.cron.business.AusenciasBL`.
* Se elimina la lógica de negocio que se encontraba en la clase `com.ferbo.sgp.cron.jobs.JobDiaDescanso` para trasladarla a la clase `com.ferbo.sgp.cron.business.DiaDescansoBL`.
* Se elimina la lógica de negocio que se encontraba en la clase `com.ferbo.sgp.cron.jobs.JobNoLaboral` para trasladarla a la clase `com.ferbo.sgp.cron.business.DiaNoLaboralBL`.
* Se elimina la lógica de negocio que se encontraba en la clase `com.ferbo.sgp.cron.jobs.JobVacaciones` para trasladarla a la clase `com.ferbo.sgp.cron.business.VacacionesBL`.


## [1.2.0] - 2026-11-17
### Added
* Se agrega JobNoLaboral, una clase encargada de verificar si el día siguiente corresponde a un día no laborable. Si se cumple esta condición, obtiene los empleados vigentes de la empresa y ejecuta, para cada uno, el proceso de generación del registro de asistencia correspondiente. Si no es un día no laborable, omite el proceso.
* Se agrega SchedulerNoLaboral, una clase encargada de programar y ejecutar diariamente, en un horario determinado, el proceso de verificación y generación de registros de asistencia para días no laborables.
* Se agrega JobDiaDescanso, una clase encargada de verificar si el día siguiente es laborable. Si se cumple esta condición, obtiene los empleados vigentes de la empresa y ejecuta, para cada uno, el proceso de generación del registro de asistencia correspondiente a sus días de descanso. Si el día siguiente es no laborable, omite el proceso.
* Se agrega SchedulerDiaDescanso, una clase encargada de programar y ejecutar diariamente, en un horario determinado, el proceso de verificación y generación de registros de asistencia correspondientes a los días de descanso de cada empleado.

## [1.0.1] - 2026-04-17

### Added
* Se agregan archivos de documentación del proyecto (README.md, CHANGELOG.md y LICENSE).

### Changed
* Se actualiza dependencia `sgp-core` a la versión `0.1.1`.

### Removed
* Se elimina dependencia con `sgp-tools` debido a que `sgp-core` ya cuenta con ella.

## Nota
Los cambios previos a esta versión (desde el inicio del proyecto) no están documentados por tratarse de la fase inicial de desarrollo.

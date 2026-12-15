/**
 * The batch job (META-INF/batch-jobs/legacy-import.xml) and
 * its artifacts: reader, processor, writer and listeners.
 * Like the REST resources of the ticket app, they are an
 * entry into the application from outside: they read the
 * CSV file and call the domain. ImportJobs starts and
 * observes the job.
 */
package de.schulung.imports.boundary.batch;

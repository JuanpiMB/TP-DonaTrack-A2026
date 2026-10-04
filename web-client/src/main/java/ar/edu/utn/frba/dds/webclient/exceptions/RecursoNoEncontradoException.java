package ar.edu.utn.frba.dds.webclient.exceptions;

public class RecursoNoEncontradoException extends ServicioException {

	private static final long serialVersionUID = 1L;

	public RecursoNoEncontradoException(String mensaje, Throwable causa) {
		super(mensaje, causa);
	}
}
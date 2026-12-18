package one.digitalinnovation.gof.exception;

/**
 * Lançada quando um recurso solicitado (cliente, CEP etc.) não existe.
 * Resulta em HTTP 404 (Not Found).
 */
public class RecursoNaoEncontradoException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public RecursoNaoEncontradoException(String mensagem) {
		super(mensagem);
	}
}

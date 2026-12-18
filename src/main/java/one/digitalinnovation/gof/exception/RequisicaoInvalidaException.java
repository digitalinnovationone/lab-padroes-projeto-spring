package one.digitalinnovation.gof.exception;

/**
 * Lançada quando os dados enviados pelo usuário são inválidos (ex.: CEP mal
 * formatado, nome vazio). Resulta em HTTP 400 (Bad Request).
 */
public class RequisicaoInvalidaException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public RequisicaoInvalidaException(String mensagem) {
		super(mensagem);
	}
}

package one.digitalinnovation.gof.exception;

/**
 * Lançada quando uma integração externa (ex.: ViaCEP) falha ou está fora do
 * ar. Resulta em HTTP 503 (Service Unavailable).
 */
public class ServicoExternoIndisponivelException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ServicoExternoIndisponivelException(String mensagem, Throwable causa) {
		super(mensagem, causa);
	}
}

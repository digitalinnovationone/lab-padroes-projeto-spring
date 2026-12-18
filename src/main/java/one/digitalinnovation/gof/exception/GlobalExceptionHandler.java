package one.digitalinnovation.gof.exception;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Centraliza o tratamento de erros da API, convertendo exceções em respostas
 * padronizadas ({@link ErroResposta}) com mensagens claras para o usuário.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(RecursoNaoEncontradoException.class)
	public ResponseEntity<ErroResposta> tratarNaoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
		return montar(HttpStatus.NOT_FOUND, ex.getMessage(), req);
	}

	@ExceptionHandler(RequisicaoInvalidaException.class)
	public ResponseEntity<ErroResposta> tratarRequisicaoInvalida(RequisicaoInvalidaException ex, HttpServletRequest req) {
		return montar(HttpStatus.BAD_REQUEST, ex.getMessage(), req);
	}

	@ExceptionHandler(ServicoExternoIndisponivelException.class)
	public ResponseEntity<ErroResposta> tratarServicoExterno(ServicoExternoIndisponivelException ex, HttpServletRequest req) {
		LOG.warn("Falha em serviço externo: {}", ex.getMessage(), ex.getCause());
		return montar(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), req);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErroResposta> tratarJsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest req) {
		return montar(HttpStatus.BAD_REQUEST,
				"O corpo da requisição está ausente ou não é um JSON válido. Verifique o formato dos dados enviados.", req);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErroResposta> tratarTipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
		String mensagem = String.format("O valor '%s' não é válido para o parâmetro '%s'. Informe um número inteiro.",
				ex.getValue(), ex.getName());
		return montar(HttpStatus.BAD_REQUEST, mensagem, req);
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ErroResposta> tratarMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
		return montar(HttpStatus.METHOD_NOT_ALLOWED,
				String.format("O método %s não é suportado para esta rota.", ex.getMethod()), req);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErroResposta> tratarErroInesperado(Exception ex, HttpServletRequest req) {
		LOG.error("Erro inesperado em {} {}", req.getMethod(), req.getRequestURI(), ex);
		return montar(HttpStatus.INTERNAL_SERVER_ERROR,
				"Ocorreu um erro inesperado. Tente novamente mais tarde.", req);
	}

	private ResponseEntity<ErroResposta> montar(HttpStatus status, String mensagem, HttpServletRequest req) {
		ErroResposta corpo = new ErroResposta(status.value(), status.getReasonPhrase(), mensagem, req.getRequestURI());
		return ResponseEntity.status(status).body(corpo);
	}
}

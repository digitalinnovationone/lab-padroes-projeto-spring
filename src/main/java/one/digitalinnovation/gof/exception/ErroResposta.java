package one.digitalinnovation.gof.exception;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * Corpo padrão retornado pela API em qualquer erro.
 */
public class ErroResposta {

	@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
	private final LocalDateTime timestamp = LocalDateTime.now();
	private final int status;
	private final String erro;
	private final String mensagem;
	private final String caminho;

	public ErroResposta(int status, String erro, String mensagem, String caminho) {
		this.status = status;
		this.erro = erro;
		this.mensagem = mensagem;
		this.caminho = caminho;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public int getStatus() {
		return status;
	}

	public String getErro() {
		return erro;
	}

	public String getMensagem() {
		return mensagem;
	}

	public String getCaminho() {
		return caminho;
	}
}

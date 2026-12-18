package one.digitalinnovation.gof.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de entrada para cadastro e atualização de clientes. Expõe apenas os
 * campos que o usuário precisa informar; o endereço completo é obtido pelo
 * ViaCEP a partir do CEP.
 */
@Schema(description = "Dados para cadastrar ou atualizar um cliente")
public class ClienteRequest {

	@Schema(description = "Nome do cliente", example = "Maria", required = true)
	private String nome;

	@Schema(description = "CEP com 8 dígitos, com ou sem hífen", example = "01001000", required = true)
	private String cep;

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCep() {
		return cep;
	}

	public void setCep(String cep) {
		this.cep = cep;
	}
}

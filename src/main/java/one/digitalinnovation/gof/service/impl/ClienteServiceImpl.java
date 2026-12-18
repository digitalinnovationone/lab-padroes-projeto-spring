package one.digitalinnovation.gof.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import feign.FeignException;
import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.exception.RecursoNaoEncontradoException;
import one.digitalinnovation.gof.exception.RequisicaoInvalidaException;
import one.digitalinnovation.gof.exception.ServicoExternoIndisponivelException;
import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.ClienteRepository;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.model.EnderecoRepository;
import one.digitalinnovation.gof.service.ClienteService;
import one.digitalinnovation.gof.service.ViaCepService;

/**
 * Implementação da <b>Strategy</b> {@link ClienteService}, a qual pode ser
 * injetada pelo Spring (via {@link Autowired}). Com isso, como essa classe é um
 * {@link Service}, ela será tratada como um <b>Singleton</b>.
 * 
 * @author falvojr
 */
@Service
public class ClienteServiceImpl implements ClienteService {

	// Singleton: Injetar os componentes do Spring com @Autowired.
	@Autowired
	private ClienteRepository clienteRepository;
	@Autowired
	private EnderecoRepository enderecoRepository;
	@Autowired
	private ViaCepService viaCepService;
	
	// Strategy: Implementar os métodos definidos na interface.
	// Facade: Abstrair integrações com subsistemas, provendo uma interface simples.

	@Override
	public Iterable<Cliente> buscarTodos() {
		// Buscar todos os Clientes.
		return clienteRepository.findAll();
	}

	@Override
	public Cliente buscarPorId(Long id) {
		// Buscar Cliente por ID; caso não exista, retornar 404 com mensagem clara.
		return clienteRepository.findById(id)
				.orElseThrow(() -> clienteNaoEncontrado(id));
	}

	@Override
	public Cliente inserir(ClienteRequest request) {
		validar(request);
		// Converter o DTO na entidade; o ID é sempre gerado pelo banco.
		Cliente cliente = new Cliente();
		cliente.setNome(request.getNome().trim());
		return salvarClienteComCep(cliente, request.getCep());
	}

	@Override
	public Cliente atualizar(Long id, ClienteRequest request) {
		// Buscar Cliente por ID; caso não exista, retornar 404.
		Cliente cliente = buscarPorId(id);
		validar(request);
		cliente.setNome(request.getNome().trim());
		return salvarClienteComCep(cliente, request.getCep());
	}

	@Override
	public void deletar(Long id) {
		// Deletar Cliente por ID; caso não exista, retornar 404.
		if (!clienteRepository.existsById(id)) {
			throw clienteNaoEncontrado(id);
		}
		clienteRepository.deleteById(id);
	}

	private Cliente salvarClienteComCep(Cliente cliente, String cepInformado) {
		// Normalizar o CEP no formato retornado pelo ViaCEP (00000-000).
		String cep = formatarCep(cepInformado);
		// Verificar se o Endereco do Cliente já existe (pelo CEP).
		Endereco endereco = enderecoRepository.findById(cep).orElseGet(() -> {
			// Caso não exista, integrar com o ViaCEP e persistir o retorno.
			Endereco novoEndereco = consultarViaCep(cep);
			enderecoRepository.save(novoEndereco);
			return novoEndereco;
		});
		cliente.setEndereco(endereco);
		// Inserir Cliente, vinculando o Endereco (novo ou existente).
		return clienteRepository.save(cliente);
	}

	private Endereco consultarViaCep(String cep) {
		Endereco endereco;
		try {
			endereco = viaCepService.consultarCep(cep.replace("-", ""));
		} catch (FeignException.BadRequest e) {
			throw new RequisicaoInvalidaException(
					String.format("O CEP '%s' é inválido. Informe 8 dígitos numéricos, ex.: 01001000 ou 01001-000.", cep));
		} catch (FeignException e) {
			throw new ServicoExternoIndisponivelException(
					"Não foi possível consultar o CEP no momento, pois o serviço ViaCEP está indisponível. Tente novamente mais tarde.", e);
		}
		// O ViaCEP responde 200 com {"erro": true} quando o CEP não existe.
		if (endereco == null || endereco.getCep() == null) {
			throw new RecursoNaoEncontradoException(
					String.format("O CEP '%s' não foi encontrado. Verifique se o número está correto.", cep));
		}
		return endereco;
	}

	private void validar(ClienteRequest request) {
		if (request.getNome() == null || request.getNome().trim().isEmpty()) {
			throw new RequisicaoInvalidaException("O campo 'nome' é obrigatório.");
		}
		if (request.getCep() == null || request.getCep().trim().isEmpty()) {
			throw new RequisicaoInvalidaException("O campo 'cep' é obrigatório.");
		}
	}

	private String formatarCep(String cep) {
		String digitos = cep.trim().replaceAll("[\\s.-]", "");
		if (!digitos.matches("\\d{8}")) {
			throw new RequisicaoInvalidaException(
					String.format("O CEP '%s' é inválido. Informe 8 dígitos numéricos, ex.: 01001000 ou 01001-000.", cep.trim()));
		}
		return digitos.substring(0, 5) + "-" + digitos.substring(5);
	}

	private RecursoNaoEncontradoException clienteNaoEncontrado(Long id) {
		return new RecursoNaoEncontradoException(String.format("Cliente com ID %d não encontrado.", id));
	}

}

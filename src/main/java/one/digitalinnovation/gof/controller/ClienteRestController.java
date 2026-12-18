package one.digitalinnovation.gof.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.service.ClienteService;

/**
 * Esse {@link RestController} representa nossa <b>Facade</b>, pois abstrai toda
 * a complexidade de integrações (Banco de Dados H2 e API do ViaCEP) em uma
 * interface simples e coesa (API REST).
 * 
 * @author falvojr
 */
@RestController
@RequestMapping("clientes")
public class ClienteRestController {

	private static final String EXEMPLO_CLIENTE = "{\n  \"nome\": \"\",\n  \"cep\": \"\"\n}";

	@Autowired
	private ClienteService clienteService;

	@GetMapping
	public ResponseEntity<Iterable<Cliente>> buscarTodos() {
		return ResponseEntity.ok(clienteService.buscarTodos());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Cliente> buscarPorId(@PathVariable Long id) {
		return ResponseEntity.ok(clienteService.buscarPorId(id));
	}

	@PostMapping
	@io.swagger.v3.oas.annotations.parameters.RequestBody(
			description = "Preencha o nome e o CEP (ex.: 01001000); o restante do endereço é preenchido pelo ViaCEP.",
			content = @Content(mediaType = "application/json",
					examples = @ExampleObject(name = "Cliente", value = EXEMPLO_CLIENTE)))
	public ResponseEntity<Cliente> inserir(@RequestBody ClienteRequest request) {
		return ResponseEntity.ok(clienteService.inserir(request));
	}

	@PutMapping("/{id}")
	@io.swagger.v3.oas.annotations.parameters.RequestBody(
			description = "Preencha o nome e o CEP (ex.: 01001000); o restante do endereço é preenchido pelo ViaCEP.",
			content = @Content(mediaType = "application/json",
					examples = @ExampleObject(name = "Cliente", value = EXEMPLO_CLIENTE)))
	public ResponseEntity<Cliente> atualizar(@PathVariable Long id, @RequestBody ClienteRequest request) {
		return ResponseEntity.ok(clienteService.atualizar(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletar(@PathVariable Long id) {
		clienteService.deletar(id);
		return ResponseEntity.ok().build();
	}
}

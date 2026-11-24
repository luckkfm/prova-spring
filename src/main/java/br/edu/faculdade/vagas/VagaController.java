package br.edu.faculdade.vagas;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/vagas")
public class VagaController {

    private final VagaService servico;

    public VagaController(VagaService servico) {
        this.servico = servico;
    }

    // Aula 08 · ?page=0&size=5&sort=titulo,asc. O Spring monta o Pageable a
    // partir desses três parâmetros; sem nenhum, vale o @PageableDefault.
    // O teto do size (20) está no application.properties.
    @GetMapping
    public Pagina<VagaResposta> listar(
            @PageableDefault(size = 5, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return servico.listar(pageable);
    }

    @GetMapping("/{id}")
    public VagaResposta porId(@PathVariable Long id) {
        return servico.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<VagaResposta> criar(@Valid @RequestBody VagaEntrada entrada) {
        VagaResposta salva = servico.criar(entrada);
        return ResponseEntity.created(URI.create("/vagas/" + salva.id())).body(salva);
    }

    @PutMapping("/{id}")
    public VagaResposta atualizar(@PathVariable Long id,
                                  @Valid @RequestBody VagaEntrada entrada) {
        return servico.atualizar(id, entrada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagar(@PathVariable Long id) {
        servico.apagar(id);
        return ResponseEntity.noContent().build();
    }
}

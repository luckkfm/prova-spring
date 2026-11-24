package br.edu.faculdade.vagas;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/** Frente 3 · a candidatura mora DENTRO da pessoa: /pessoas/{id}/candidaturas. */
@RestController
@RequestMapping("/pessoas/{pessoaId}/candidaturas")
public class CandidaturaController {

    private final CandidaturaService servico;

    public CandidaturaController(CandidaturaService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<CandidaturaResposta> listar(@PathVariable Long pessoaId) {
        return servico.listarDa(pessoaId);
    }

    @PostMapping
    public ResponseEntity<CandidaturaResposta> candidatar(@PathVariable Long pessoaId,
                                                          @Valid @RequestBody CandidaturaEntrada entrada) {
        CandidaturaResposta criada = servico.candidatar(pessoaId, entrada);
        return ResponseEntity
                .created(URI.create("/pessoas/" + pessoaId + "/candidaturas/" + criada.id()))
                .body(criada);
    }

    // Aula 08 · 201 sem Location: são várias criadas, e não há um endereço só.
    @PostMapping("/lote")
    public ResponseEntity<List<CandidaturaResposta>> candidatarEmLote(@PathVariable Long pessoaId,
                                                                      @Valid @RequestBody LoteDeCandidaturas lote) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servico.candidatarEmLote(pessoaId, lote));
    }

    @DeleteMapping("/{candidaturaId}")
    public ResponseEntity<Void> desistir(@PathVariable Long pessoaId, @PathVariable Long candidaturaId) {
        servico.desistir(pessoaId, candidaturaId);
        return ResponseEntity.noContent().build();
    }
}

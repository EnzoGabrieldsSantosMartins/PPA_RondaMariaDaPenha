package com.example.PPA_MDP.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.example.PPA_MDP.dto.DescumprimentoRequest;
import com.example.PPA_MDP.model.DescumprimentoMedida;
import com.example.PPA_MDP.model.MedidaProtetiva;
import com.example.PPA_MDP.model.enums.StatusMedida;
import com.example.PPA_MDP.service.DescumprimentoMedidaService;
import com.example.PPA_MDP.service.MedidaProtetivaService;

@RestController
@RequestMapping("/medidas-protetivas")
public class MedidaProtetivaController {

    @Autowired
    private MedidaProtetivaService medidaService;
    @Autowired
    private DescumprimentoMedidaService descumprimentoService;

    @GetMapping
    public List<MedidaProtetiva> listar() {
        return medidaService.buscarTodos();
    }

    @GetMapping("/{id}")
    public MedidaProtetiva buscarPorId(@PathVariable Long id) {
        return medidaService.buscarPorId(id);
    }

    @GetMapping("/vitima/{vitimaId}")
    public List<MedidaProtetiva> porVitima(@PathVariable Long vitimaId) {
        return medidaService.buscarPorVitima(vitimaId);
    }

    @GetMapping("/agressor/{agressorId}")
    public List<MedidaProtetiva> porAgressor(@PathVariable Long agressorId) {
        return medidaService.buscarPorAgressor(agressorId);
    }

    // Validação: a medida está ATIVA e dentro do prazo?
    @GetMapping("/{id}/vigente")
    public Map<String, Boolean> vigente(@PathVariable Long id) {
        return Map.of("vigente", medidaService.estaVigente(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedidaProtetiva salvar(@Valid @RequestBody MedidaProtetiva medida) {
        return medidaService.salvar(medida);
    }

    @PutMapping("/{id}")
    public MedidaProtetiva atualizar(@PathVariable Long id, @Valid @RequestBody MedidaProtetiva medida) {
        return medidaService.atualizar(id, medida);
    }

    // PATCH /medidas-protetivas/1/status?valor=REVOGADA
    @PatchMapping("/{id}/status")
    public MedidaProtetiva atualizarStatus(@PathVariable Long id, @RequestParam("valor") StatusMedida valor) {
        return medidaService.atualizarStatus(id, valor);
    }

    // Marca como VENCIDA as medidas ATIVAS com data fim já passada
    @PostMapping("/atualizar-vencidas")
    public Map<String, Integer> atualizarVencidas() {
        return Map.of("medidasAtualizadas", medidaService.atualizarMedidasVencidas());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        medidaService.excluir(id);
    }

    // ---- Histórico de descumprimento ----

    @GetMapping("/{id}/descumprimentos")
    public List<DescumprimentoMedida> descumprimentos(@PathVariable Long id) {
        return descumprimentoService.buscarPorMedida(id);
    }

    @PostMapping("/descumprimentos")
    @ResponseStatus(HttpStatus.CREATED)
    public DescumprimentoMedida registrarDescumprimento(@Valid @RequestBody DescumprimentoRequest req) {
        return descumprimentoService.registrar(req);
    }
}

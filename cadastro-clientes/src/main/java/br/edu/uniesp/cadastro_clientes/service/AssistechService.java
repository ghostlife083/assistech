package br.edu.uniesp.cadastro_clientes.service;

import br.edu.uniesp.cadastro_clientes.entity.*;
import br.edu.uniesp.cadastro_clientes.dto.*;
import br.edu.uniesp.cadastro_clientes.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class AssistechService {
    private final ClienteRepository clientes;
    private final EquipamentoRepository equipamentos;
    private final OrdemServicoRepository ordens;
    public AssistechService(ClienteRepository clientes, EquipamentoRepository equipamentos, OrdemServicoRepository ordens) {
        this.clientes = clientes; this.equipamentos = equipamentos; this.ordens = ordens;
    }
    public List<Cliente> listarClientes() { return clientes.findAll(); }
    public Cliente cliente(Long id) { return clientes.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Cliente não encontrado")); }
    public Cliente salvarCliente(Long id, ClienteRequest dados) {
        Cliente c = id == null ? new Cliente() : cliente(id);
        c.setNome(dados.nome()); c.setEmail(dados.email()); c.setTelefone(dados.telefone());
        return clientes.save(c);
    }
    public void excluirCliente(Long id) {
        Cliente c = cliente(id);
        if (equipamentos.existsByClienteId(id)) throw new ResponseStatusException(CONFLICT, "Cliente possui equipamentos cadastrados");
        clientes.delete(c);
    }
    public List<Equipamento> listarEquipamentos() { return equipamentos.findAll(); }
    public Equipamento equipamento(Long id) { return equipamentos.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Equipamento não encontrado")); }
    public Equipamento salvarEquipamento(Long id, EquipamentoRequest dados) {
        Equipamento e = id == null ? new Equipamento() : equipamento(id);
        Cliente c = cliente(dados.clienteId());
        if (id != null && !e.getCliente().getId().equals(c.getId()) && ordens.existsByEquipamentoId(id))
            throw new ResponseStatusException(CONFLICT, "Não é possível trocar o proprietário de equipamento com ordens");
        e.setTipo(dados.tipo()); e.setMarca(dados.marca()); e.setModelo(dados.modelo()); e.setCliente(c);
        return equipamentos.save(e);
    }
    public void excluirEquipamento(Long id) {
        Equipamento e = equipamento(id);
        if (ordens.existsByEquipamentoId(id)) throw new ResponseStatusException(CONFLICT, "Equipamento possui ordens de serviço");
        equipamentos.delete(e);
    }
    public OrdemServico ordem(Long id) { return ordens.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Ordem não encontrada")); }
    public List<OrdemServico> listarOrdens(Long clienteId, StatusOrdem status) {
        if (clienteId != null && status != null) return ordens.findByEquipamentoClienteIdAndStatus(clienteId, status);
        if (clienteId != null) return ordens.findByEquipamentoClienteId(clienteId);
        if (status != null) return ordens.findByStatus(status);
        return ordens.findAll();
    }
    public OrdemServico salvarOrdem(Long id, OrdemRequest dados) {
        OrdemServico o = id == null ? new OrdemServico() : ordem(id);
        if (o.getStatus() == StatusOrdem.FINALIZADO) throw new ResponseStatusException(CONFLICT, "Ordem finalizada não pode ser alterada");
        o.setEquipamento(equipamento(dados.equipamentoId())); o.setDefeito(dados.defeito()); o.setValor(dados.valor());
        if (id == null) { o.setStatus(StatusOrdem.RECEBIDO); o.setDataEntrada(LocalDate.now()); }
        return ordens.save(o);
    }
    public OrdemServico alterarStatus(Long id, StatusRequest dados) {
        OrdemServico o = ordem(id);
        if (o.getStatus() == dados.status()) return o;
        if (o.getStatus() == StatusOrdem.FINALIZADO) throw new ResponseStatusException(CONFLICT, "Ordem finalizada não pode ser reaberta");
        if (dados.status().ordinal() != o.getStatus().ordinal() + 1)
            throw new ResponseStatusException(CONFLICT, "Siga a sequência: RECEBIDO, EM_ANALISE, AGUARDANDO_APROVACAO, EM_MANUTENCAO, FINALIZADO");
        o.setStatus(dados.status());
        if (dados.status() == StatusOrdem.FINALIZADO) o.setDataConclusao(LocalDate.now());
        return ordens.save(o);
    }
    public void excluirOrdem(Long id) {
        OrdemServico o = ordem(id);
        if (o.getStatus() != StatusOrdem.RECEBIDO) throw new ResponseStatusException(CONFLICT, "Só é possível excluir ordens ainda recebidas");
        ordens.delete(o);
    }
}

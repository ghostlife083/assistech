package br.edu.uniesp.cadastro_clientes;
import br.edu.uniesp.cadastro_clientes.dto.*;
import br.edu.uniesp.cadastro_clientes.entity.*;
import br.edu.uniesp.cadastro_clientes.service.AssistechService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:assistech-tests", "spring.jpa.hibernate.ddl-auto=create-drop"})
@Transactional
class AssistechServiceTests {
    @Autowired AssistechService service;
    private Equipamento equipamento() {
        var c = service.salvarCliente(null, new ClienteRequest("Bruno", "bruno@example.com", "83999999999"));
        return service.salvarEquipamento(null, new EquipamentoRequest("Notebook", "Acer", "Nitro", c.getId()));
    }
    @Test void concluiReparoEFiltraPorClienteEStatus() {
        var e = equipamento();
        var o = service.salvarOrdem(null, new OrdemRequest(e.getId(), "Não liga", new BigDecimal("150.00")));
        assertEquals(StatusOrdem.RECEBIDO, o.getStatus());
        assertNull(o.getDataConclusao());
        for (var status : new StatusOrdem[]{StatusOrdem.EM_ANALISE, StatusOrdem.AGUARDANDO_APROVACAO, StatusOrdem.EM_MANUTENCAO, StatusOrdem.FINALIZADO})
            service.alterarStatus(o.getId(), new StatusRequest(status));
        assertNotNull(service.ordem(o.getId()).getDataConclusao());
        assertEquals(1, service.listarOrdens(e.getCliente().getId(), StatusOrdem.FINALIZADO).size());
        assertTrue(service.listarOrdens(e.getCliente().getId(), StatusOrdem.RECEBIDO).isEmpty());
        assertThrows(ResponseStatusException.class, () -> service.alterarStatus(o.getId(), new StatusRequest(StatusOrdem.RECEBIDO)));
    }
    @Test void protegeVinculosEImpedePularEtapas() {
        var e = equipamento();
        var o = service.salvarOrdem(null, new OrdemRequest(e.getId(), "Tela quebrada", BigDecimal.ZERO));
        assertThrows(ResponseStatusException.class, () -> service.excluirCliente(e.getCliente().getId()));
        assertThrows(ResponseStatusException.class, () -> service.excluirEquipamento(e.getId()));
        assertThrows(ResponseStatusException.class, () -> service.alterarStatus(o.getId(), new StatusRequest(StatusOrdem.FINALIZADO)));
        service.excluirOrdem(o.getId());
        service.excluirEquipamento(e.getId());
        service.excluirCliente(e.getCliente().getId());
        assertThrows(ResponseStatusException.class, () -> service.cliente(e.getCliente().getId()));
    }
}

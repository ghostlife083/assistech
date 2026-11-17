package br.edu.uniesp.cadastro_clientes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.uniesp.cadastro_clientes.entity.OrdemServico;
public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {
    boolean existsByEquipamentoId(Long equipamentoId);
    java.util.List<OrdemServico> findByStatus(br.edu.uniesp.cadastro_clientes.entity.StatusOrdem status);
    java.util.List<OrdemServico> findByEquipamentoClienteId(Long clienteId);
    java.util.List<OrdemServico> findByEquipamentoClienteIdAndStatus(Long clienteId, br.edu.uniesp.cadastro_clientes.entity.StatusOrdem status);
}

package br.edu.uniesp.cadastro_clientes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.uniesp.cadastro_clientes.entity.Equipamento;
public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {
    boolean existsByClienteId(Long clienteId);
}

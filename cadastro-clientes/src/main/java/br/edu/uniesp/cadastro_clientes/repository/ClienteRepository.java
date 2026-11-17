package br.edu.uniesp.cadastro_clientes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.uniesp.cadastro_clientes.entity.Cliente;
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

}

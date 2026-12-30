package br.com.analisecredito.repository;

import br.com.analisecredito.entity.PropostaAnalisada;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PropostaAnalisadaRepository extends JpaRepository<PropostaAnalisada, Long> {

    Optional<PropostaAnalisada> findByPropostaId(Long propostaId);
}

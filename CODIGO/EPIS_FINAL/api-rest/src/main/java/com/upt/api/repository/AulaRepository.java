package com.upt.api.repository;

import com.upt.api.model.Aula;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AulaRepository extends JpaRepository<Aula, Long> {
    List<Aula> findAllByOrderByCodigoAulaAsc();
}

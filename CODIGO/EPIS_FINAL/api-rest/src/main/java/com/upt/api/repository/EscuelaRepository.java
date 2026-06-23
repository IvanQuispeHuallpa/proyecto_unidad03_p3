package com.upt.api.repository;

import com.upt.api.model.Escuela;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EscuelaRepository extends JpaRepository<Escuela, Long> {
    List<Escuela> findAllByOrderByNombreEscuelaAsc();
}

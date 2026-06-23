package com.upt.api.repository;

import com.upt.api.model.AmbienteGeneral;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AmbienteGeneralRepository extends JpaRepository<AmbienteGeneral, Long> {
    List<AmbienteGeneral> findAllByOrderByTipoAmbienteAscNombreAmbienteAsc();
}

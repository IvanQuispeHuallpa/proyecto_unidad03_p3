package com.upt.api.repository;

import com.upt.api.model.Laboratorio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LaboratorioRepository extends JpaRepository<Laboratorio, Long> {
    List<Laboratorio> findAllByOrderByCodigoLaboratorioAsc();
}

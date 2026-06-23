package com.upt.api.repository;

import com.upt.api.model.ClaseObjeto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaseObjetoRepository extends JpaRepository<ClaseObjeto, Long> {
    List<ClaseObjeto> findAllByOrderByNombreClaseAsc();
}

package com.autoflow.repository;

import com.autoflow.domain.Espacio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EspacioRepository extends JpaRepository<Espacio, Integer> {

    boolean existsByCodigoIgnoreCaseAndIdEspacioNot(String codigo, Integer idEspacio);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from Espacio e where e.idEspacio = :id")
    java.util.Optional<Espacio> bloquearPorId(@org.springframework.data.repository.query.Param("id") Integer id);

    public List<Espacio> findAllByOrderByCodigoAsc();

    public List<Espacio> findByActivoTrueOrderByCodigoAsc();
}

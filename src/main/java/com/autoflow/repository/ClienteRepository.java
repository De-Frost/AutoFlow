package com.autoflow.repository;

import com.autoflow.domain.Cliente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    public List<Cliente> findAllByOrderByNombreAsc();

    public List<Cliente> findByIdentificacionContainingIgnoreCaseOrNombreContainingIgnoreCaseOrderByNombreAsc(
            String identificacion, String nombre);

    //HU-R07: cliente asociado a la cuenta del usuario que inicio sesion
    public Optional<Cliente> findByUsuarioUsername(String username);
}
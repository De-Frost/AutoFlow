package com.autoflow.repository;

import com.autoflow.domain.Cliente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    public List<Cliente> findAllByOrderByNombreAsc();

    public List<Cliente> findByIdentificacionContainingIgnoreCaseOrNombreContainingIgnoreCaseOrderByNombreAsc(
            String identificacion, String nombre);

    //Clientes que todavia no tienen una cuenta de usuario
    @Query("SELECT c FROM Cliente c WHERE c.usuario IS NULL ORDER BY c.nombre ASC")
    public List<Cliente> consultaClientesSinCuenta();

    //El cliente al que pertenece una cuenta de usuario
    @Query("SELECT c FROM Cliente c WHERE c.usuario.idUsuario = :idUsuario")
    public Optional<Cliente> consultaClienteDeUsuario(@Param("idUsuario") Integer idUsuario);

    //HU-R07: cliente asociado a la cuenta del usuario que inicio sesion
    public Optional<Cliente> findByUsuarioUsername(String username);
}

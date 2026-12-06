package com.autoflow.repository;

import com.autoflow.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    public Optional<Usuario> findByUsername(String username);
    
    public List<Usuario> findByRolNombreAndActivoTrueOrderByNombreAsc(String rol);

    public List<Usuario> findByRolNombreOrderByNombreAsc(String rol);

    public List<Usuario> findAllByOrderByNombreAsc();

    public boolean existsByUsername(String username);

    //Busca por nombre de usuario o por nombre completo, sin distinguir mayusculas
    @Query("SELECT u FROM Usuario u WHERE LOWER(u.username) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(u.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) ORDER BY u.nombre ASC")
    public List<Usuario> consultaPorTexto(@Param("texto") String texto);

    //Cuenta cuantos usuarios tienen ese correo, sin contar al que se esta editando
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.correo = :correo "
            + "AND (:idUsuario IS NULL OR u.idUsuario <> :idUsuario)")
    public long contarCorreo(@Param("correo") String correo, @Param("idUsuario") Integer idUsuario);

    //Cuenta los usuarios activos que tienen un rol
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.rol.nombre = :rol AND u.activo = true")
    public long contarActivosPorRol(@Param("rol") String rol);
}

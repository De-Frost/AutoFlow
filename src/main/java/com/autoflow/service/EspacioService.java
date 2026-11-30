package com.autoflow.service;

import com.autoflow.domain.Espacio;
import com.autoflow.repository.*;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class EspacioService {
    private final EspacioRepository espacios;
    private final ReservaRepository reservas;
    private final int apertura;
    private final int cierre;
    public EspacioService(EspacioRepository espacios, ReservaRepository reservas,
            @Value("${autoflow.horario.apertura:8}") int apertura,
            @Value("${autoflow.horario.cierre:17}") int cierre) {
        if (apertura < 0 || cierre > 23 || apertura >= cierre) throw new IllegalArgumentException("Horario del taller inválido");
        this.espacios = espacios; this.reservas = reservas; this.apertura = apertura; this.cierre = cierre;
    }
    public List<Espacio> listar() { return espacios.findAllByOrderByCodigoAsc(); }
    public Espacio obtener(Integer id) {
        return espacios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Espacio no encontrado"));
    }
    @Transactional
    public void guardar(Espacio datos) {
        if (datos.getCodigo() == null || datos.getCodigo().isBlank() || datos.getCodigo().length() > 10
                || datos.getNombre() == null || datos.getNombre().isBlank() || datos.getNombre().length() > 50
                || datos.getTipo() == null || !List.of("Bahía", "Elevador").contains(datos.getTipo())) {
            throw new IllegalArgumentException("Revise el código, nombre y tipo del espacio.");
        }
        String codigo = datos.getCodigo().strip().toUpperCase(Locale.ROOT);
        if (espacios.existsByCodigoIgnoreCaseAndIdEspacioNot(codigo, datos.getIdEspacio() == null ? 0 : datos.getIdEspacio())) {
            throw new IllegalArgumentException("Ya existe un espacio con ese código.");
        }
        var espacio = datos.getIdEspacio() == null ? new Espacio() : espacios.bloquearPorId(datos.getIdEspacio())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        espacio.setCodigo(codigo); espacio.setNombre(datos.getNombre().strip()); espacio.setTipo(datos.getTipo());
        espacios.saveAndFlush(espacio);
    }
    @Transactional
    public void cambiarEstado(Integer id, boolean activo) {
        var espacio = espacios.bloquearPorId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        espacio.setActivo(activo);
        espacios.save(espacio);
    }
    public record Franja(LocalTime inicio, LocalTime fin) { }
    public record Celda(Franja franja, String estado) { }
    public record Fila(Espacio espacio, List<Celda> celdas) { }
    public List<Franja> franjas() {
        var resultado = new ArrayList<Franja>();
        for (int h = apertura; h < cierre; h++) resultado.add(new Franja(LocalTime.of(h, 0), LocalTime.of(h + 1, 0)));
        return resultado;
    }
    public List<Fila> disponibilidad(LocalDate fecha) {
        var ocupaciones = reservas.findByFechaAndEstadoNotOrderByHoraInicioAsc(fecha, "Cancelada");
        var ahora = LocalDateTime.now(ZoneId.of("America/Costa_Rica"));
        return listar().stream().map(e -> new Fila(e, franjas().stream().map(f -> {
            boolean ocupado = ocupaciones.stream().anyMatch(r -> r.getEspacio().getIdEspacio().equals(e.getIdEspacio())
                    && r.getHoraInicio().isBefore(f.fin()) && r.getHoraFin().isAfter(f.inicio()));
            String estado = ocupado ? "Reservado" : (!e.isActivo() || fecha.atTime(f.inicio()).isBefore(ahora)
                    ? "No disponible" : "Disponible");
            return new Celda(f, estado);
        }).toList())).toList();
    }
}

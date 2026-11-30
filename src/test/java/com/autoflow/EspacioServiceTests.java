package com.autoflow;
import com.autoflow.domain.*;
import com.autoflow.repository.*;
import com.autoflow.service.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EspacioServiceTests {
    final EspacioRepository espacios = mock(EspacioRepository.class);
    final ReservaRepository reservas = mock(ReservaRepository.class);
    final EspacioService servicio = new EspacioService(espacios, reservas, 8, 17);
    Espacio espacio() {
        var e = new Espacio(); e.setIdEspacio(1); e.setCodigo("E-01"); e.setNombre("Elevador 01"); e.setTipo("Elevador");
        return e;
    }
    @Test void normalizaCodigoYGuarda() {
        var e = espacio(); e.setIdEspacio(null); e.setCodigo(" e-02 ");
        servicio.guardar(e);
        verify(espacios).saveAndFlush(argThat(s -> s.getCodigo().equals("E-02") && s.isActivo()));
    }
    @Test void rechazaTipoAusenteOSinSoporte() {
        var e = espacio(); e.setTipo(null);
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(e));
        e.setTipo("Otro");
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(e));
        verify(espacios, never()).saveAndFlush(any());
    }
    @Test void rechazaCodigoDuplicado() {
        when(espacios.existsByCodigoIgnoreCaseAndIdEspacioNot("E-01", 1)).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(espacio()));
        verify(espacios, never()).saveAndFlush(any());
    }
    @Test void editarConservaEstadoInactivo() {
        var existente = espacio(); existente.setActivo(false);
        when(espacios.bloquearPorId(1)).thenReturn(Optional.of(existente));
        var datos = espacio(); datos.setNombre("Nombre editado");
        servicio.guardar(datos);
        assertFalse(existente.isActivo()); assertEquals("Nombre editado", existente.getNombre());
    }
    @Test void desactivarNoEliminaReservas() {
        var e = espacio(); when(espacios.bloquearPorId(1)).thenReturn(Optional.of(e));
        servicio.cambiarEstado(1, false);
        assertFalse(e.isActivo()); verifyNoInteractions(reservas);
    }
    @Test void reservaParcialOcupaAmbasFranjasYRespetaLimiteFinal() {
        var e = espacio(); var fecha = LocalDate.now().plusDays(2);
        var r = new Reserva(); r.setEspacio(e); r.setHoraInicio(LocalTime.of(8,30)); r.setHoraFin(LocalTime.of(10,0));
        when(espacios.findAllByOrderByCodigoAsc()).thenReturn(List.of(e));
        when(reservas.findByFechaAndEstadoNotOrderByHoraInicioAsc(fecha,"Cancelada")).thenReturn(List.of(r));
        var celdas = servicio.disponibilidad(fecha).getFirst().celdas();
        assertEquals("Reservado", celdas.get(0).estado()); assertEquals("Reservado", celdas.get(1).estado());
        assertEquals("Disponible", celdas.get(2).estado());
    }
    @Test void espacioInactivoYFechasPasadasNoDisponibles() {
        var e = espacio(); e.setActivo(false);
        when(espacios.findAllByOrderByCodigoAsc()).thenReturn(List.of(e));
        assertTrue(servicio.disponibilidad(LocalDate.now().plusDays(2)).getFirst().celdas().stream().allMatch(c -> c.estado().equals("No disponible")));
        e.setActivo(true);
        assertTrue(servicio.disponibilidad(LocalDate.now().minusDays(1)).getFirst().celdas().stream().allMatch(c -> c.estado().equals("No disponible")));
    }
    @Test void crearReservaRechazaEspacioInactivo() {
        var vehiculos = mock(VehiculoRepository.class); var recepciones = mock(RecepcionRepository.class);
        var servicioReservas = new ReservaService(reservas, vehiculos, espacios, recepciones);
        var e = espacio(); e.setActivo(false); var v = new Vehiculo(); v.setIdVehiculo(2);
        when(vehiculos.findById(2)).thenReturn(Optional.of(v)); when(espacios.bloquearPorId(1)).thenReturn(Optional.of(e));
        var r = new Reserva(); r.setFecha(LocalDate.now().plusDays(2)); r.setHoraInicio(LocalTime.of(9,0)); r.setHoraFin(LocalTime.of(10,0)); r.setEspacio(e); r.setVehiculo(v);
        assertThrows(IllegalArgumentException.class, () -> servicioReservas.registrar(r));
        verify(reservas, never()).save(any());
    }
}

package com.autoflow.service;

import com.autoflow.domain.Cliente;
import com.autoflow.domain.Espacio;
import com.autoflow.domain.Reserva;
import com.autoflow.domain.Vehiculo;
import com.autoflow.repository.ClienteRepository;
import com.autoflow.repository.EspacioRepository;
import com.autoflow.repository.ReservaRepository;
import com.autoflow.repository.VehiculoRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//HU-R07: el cliente solicita una reserva en linea desde su cuenta
@Service
@RequiredArgsConstructor
public class SolicitudReservaService {

    private final ReservaRepository reservaRepository;
    private final ClienteRepository clienteRepository;
    private final VehiculoRepository vehiculoRepository;
    private final EspacioRepository espacioRepository;

    //Cliente asociado al usuario que inicio sesion
    @Transactional(readOnly = true)
    public Optional<Cliente> getCliente(String username) {
        return clienteRepository.findByUsuarioUsername(username);
    }

    //Solo los vehiculos que pertenecen al cliente
    @Transactional(readOnly = true)
    public List<Vehiculo> getVehiculos(Cliente cliente) {
        return vehiculoRepository.findByClienteIdClienteOrderByPlacaAsc(cliente.getIdCliente());
    }

    //Registra la reserva y asigna automaticamente el primer espacio libre en ese horario
    //Cada excepcion lleva la llave del mensaje de error (messages.properties)
    @Transactional
    public Reserva solicitar(Reserva reserva, String username) {
        Cliente cliente = getCliente(username)
                .orElseThrow(() -> new IllegalArgumentException("solicitud.error01"));
        if (reserva.getVehiculo() == null || reserva.getVehiculo().getIdVehiculo() == null) {
            throw new IllegalArgumentException("reserva.error01");
        }
        Vehiculo vehiculo = vehiculoRepository.findById(reserva.getVehiculo().getIdVehiculo())
                .orElseThrow(() -> new IllegalArgumentException("reserva.error01"));
        //El cliente solo puede reservar para sus propios vehiculos
        if (!vehiculo.getCliente().getIdCliente().equals(cliente.getIdCliente())) {
            throw new IllegalArgumentException("solicitud.error02");
        }
        if (!reserva.getHoraFin().isAfter(reserva.getHoraInicio())) {
            throw new IllegalArgumentException("reserva.error02");
        }
        LocalDateTime inicio = LocalDateTime.of(reserva.getFecha(), reserva.getHoraInicio());
        if (inicio.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("reserva.error03");
        }
        Espacio espacio = buscarEspacioDisponible(reserva.getFecha(),
                reserva.getHoraInicio(), reserva.getHoraFin());
        if (espacio == null) {
            //No hay espacio libre: la reserva no se registra
            throw new IllegalArgumentException("solicitud.error03");
        }
        reserva.setIdReserva(null);
        reserva.setVehiculo(vehiculo);
        reserva.setCliente(cliente);
        reserva.setEspacio(espacio);
        reserva.setMotivo(reserva.getMotivo().trim());
        reserva.setEstado("Confirmada");
        reserva.setMotivoCancelacion(null);
        return reservaRepository.save(reserva);
    }

    //Recorre los espacios activos y devuelve el primero sin conflicto de horario
    private Espacio buscarEspacioDisponible(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        for (Espacio espacio : espacioRepository.findByActivoTrueOrderByCodigoAsc()) {
            //El 0 indica que es una reserva nueva (no hay ninguna que excluir)
            if (!reservaRepository.existeConflicto(espacio.getIdEspacio(), fecha, horaInicio, horaFin, 0)) {
                return espacio;
            }
        }
        return null;
    }

    //La reserva solo se muestra si pertenece al cliente que inicio sesion
    @Transactional(readOnly = true)
    public Optional<Reserva> getReservaDelCliente(Integer idReserva, String username) {
        return reservaRepository.findById(idReserva)
                .filter(r -> r.getCliente().getUsuario() != null
                && username.equals(r.getCliente().getUsuario().getUsername()));
    }
}

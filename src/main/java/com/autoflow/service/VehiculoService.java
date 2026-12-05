package com.autoflow.service;

import com.autoflow.domain.Cliente;
import com.autoflow.domain.Vehiculo;
import com.autoflow.repository.ClienteRepository;
import com.autoflow.repository.VehiculoRepository;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//HU-R13: Registrar vehiculo
@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final ClienteRepository clienteRepository;

    //Vehiculos filtrados por placa o nombre del propietario
    @Transactional(readOnly = true)
    public List<Vehiculo> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return vehiculoRepository.findAllByOrderByPlacaAsc();
        }
        return vehiculoRepository
                .findByPlacaContainingIgnoreCaseOrClienteNombreContainingIgnoreCaseOrderByPlacaAsc(
                        texto.trim(), texto.trim());
    }

    //El cliente que inicio sesion solo ve sus propios vehiculos (filtro por placa)
    @Transactional(readOnly = true)
    public List<Vehiculo> buscarDelCliente(String username, String texto) {
        var cliente = clienteRepository.findByUsuarioUsername(username);
        List<Vehiculo> resultado = new ArrayList<>();
        if (cliente.isEmpty()) {
            return resultado; //Usuario sin cliente asociado: no ve vehiculos
        }
        for (Vehiculo v : vehiculoRepository.findByClienteIdClienteOrderByPlacaAsc(cliente.get().getIdCliente())) {
            boolean coincide = texto == null || texto.isBlank()
                    || v.getPlaca().toUpperCase().contains(texto.trim().toUpperCase());
            if (coincide) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public List<Vehiculo> getVehiculosCliente(Integer idCliente) {
        return vehiculoRepository.findByClienteIdClienteOrderByPlacaAsc(idCliente);
    }

    //Todo vehiculo queda asociado a un cliente registrado y la placa no se repite
    //Cada excepcion lleva la llave del mensaje de error (messages.properties)
    @Transactional
    public void registrar(Vehiculo vehiculo, Integer idCliente) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new IllegalArgumentException("vehiculo.error01"));
        String placa = vehiculo.getPlaca().trim().toUpperCase();
        if (vehiculoRepository.existsByPlacaIgnoreCase(placa)) {
            throw new IllegalArgumentException("vehiculo.error02");
        }
        //Se acepta hasta el modelo del proximo anno
        if (vehiculo.getAnio() > Year.now().getValue() + 1) {
            throw new IllegalArgumentException("vehiculo.error03");
        }
        vehiculo.setIdVehiculo(null); //Siempre es un registro nuevo
        vehiculo.setPlaca(placa);
        vehiculo.setMarca(vehiculo.getMarca().trim());
        vehiculo.setModelo(vehiculo.getModelo().trim());
        vehiculo.setCliente(cliente);
        vehiculoRepository.save(vehiculo);
        vehiculoRepository.flush();
    }
}

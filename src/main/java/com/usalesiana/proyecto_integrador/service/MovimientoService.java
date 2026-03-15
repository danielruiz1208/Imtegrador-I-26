package com.usalesiana.proyecto_integrador.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.usalesiana.proyecto_integrador.model.MovimientoBancario;
import com.usalesiana.proyecto_integrador.model.Usuario;
import com.usalesiana.proyecto_integrador.repository.MovimientoRepository;
import com.usalesiana.proyecto_integrador.repository.UsuarioRepository;

@Service
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final UsuarioRepository usuarioRepository;

    public MovimientoService(MovimientoRepository movimientoRepository, UsuarioRepository usuarioRepository) {
        this.movimientoRepository = movimientoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<MovimientoBancario> obtenerMovimientosPorUsuario(Long usuarioId) {
        return movimientoRepository.findByUsuarioIdOrderByFechaMovimientoDesc(usuarioId);
    }

    @Transactional
    public MovimientoBancario realizarDeposito(Long usuarioId, BigDecimal monto) {
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        BigDecimal saldoAnterior = usuario.getSaldo();
        BigDecimal saldoNuevo = saldoAnterior.add(monto);
        usuario.setSaldo(saldoNuevo);
        usuarioRepository.save(usuario);

        MovimientoBancario movimiento = new MovimientoBancario();
        movimiento.setUsuario(usuario);
        movimiento.setTipo("DEPOSITO");
        movimiento.setMonto(monto);
        movimiento.setSaldoAnterior(saldoAnterior);
        movimiento.setSaldoNuevo(saldoNuevo);
        movimiento.setFechaMovimiento(LocalDateTime.now());

        return movimientoRepository.save(movimiento);
    }

    @Transactional
    public MovimientoBancario realizarRetiro(Long usuarioId, BigDecimal monto) {
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        BigDecimal saldoAnterior = usuario.getSaldo();

        if (saldoAnterior.compareTo(monto) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente");
        }

        BigDecimal saldoNuevo = saldoAnterior.subtract(monto);
        usuario.setSaldo(saldoNuevo);
        usuarioRepository.save(usuario);

        MovimientoBancario movimiento = new MovimientoBancario();
        movimiento.setUsuario(usuario);
        movimiento.setTipo("RETIRO");
        movimiento.setMonto(monto);
        movimiento.setSaldoAnterior(saldoAnterior);
        movimiento.setSaldoNuevo(saldoNuevo);
        movimiento.setFechaMovimiento(LocalDateTime.now());

        return movimientoRepository.save(movimiento);
    }
}

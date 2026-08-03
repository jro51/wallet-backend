package com.example.wallet.repositories;

import com.example.wallet.entities.Transaccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {

    // Buscar todas las transacciones de un usuario ordenadas por fecha reciente
    List<Transaccion> findByUsuarioEmailOrderByFechaDesc(String email);

    List<Transaccion> findByGrupoIdOrderByFechaDesc(Long grupoId);

    // Método para calcular el resumen de ingresos y gastos del usuario autenticado
    @Query("SELECT " +
            "COALESCE(SUM(CASE WHEN t.tipo = 'INGRESO' THEN t.monto ELSE 0 END), 0) AS ingresos, " +
            "COALESCE(SUM(CASE WHEN t.tipo = 'GASTO' THEN t.monto ELSE 0 END), 0) AS gastos " +
            "FROM Transaccion t WHERE t.usuario.email = :email")
    Object[] obtenerResumenFinancieroPorEmail(@Param("email") String email);
}

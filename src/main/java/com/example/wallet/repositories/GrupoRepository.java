package com.example.wallet.repositories;

import com.example.wallet.entities.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    // Obtener los grupos en los que participa un usuario
    @Query("SELECT g FROM Grupo g JOIN g.usuarios u WHERE u.email = :email")
    List<Grupo> findByUsuarioEmail(@Param("email") String email);
}

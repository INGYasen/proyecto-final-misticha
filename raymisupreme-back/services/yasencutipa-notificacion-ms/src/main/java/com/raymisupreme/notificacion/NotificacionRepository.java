package com.raymisupreme.notificacion;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    boolean existsByReferencia(String referencia);
}

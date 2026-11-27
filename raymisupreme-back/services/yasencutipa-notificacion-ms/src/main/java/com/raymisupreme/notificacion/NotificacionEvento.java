package com.raymisupreme.notificacion;

import lombok.Data;

@Data
public class NotificacionEvento {
    private String tipo;
    private String referencia;
    private String destinatario;
    private String canal;
    private String mensaje;
}

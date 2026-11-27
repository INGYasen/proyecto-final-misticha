package com.raymisupreme.notificacion;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notificaciones")
public class NotificacionController {

    private final NotificacionProducer producer;
    private final NotificacionRepository repository;

    public NotificacionController(NotificacionProducer producer, NotificacionRepository repository) {
        this.producer = producer;
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void crear(@RequestBody NotificacionEvento body) {
        producer.publicar("notificacion.solicitada", body.getReferencia(), body.getDestinatario(),
                body.getCanal(), body.getMensaje());
    }

    @GetMapping
    public List<Notificacion> listar() {
        return repository.findAll();
    }
}

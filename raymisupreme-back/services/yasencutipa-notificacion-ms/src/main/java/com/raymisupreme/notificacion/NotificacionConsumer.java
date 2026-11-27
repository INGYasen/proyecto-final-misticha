package com.raymisupreme.notificacion;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class NotificacionConsumer {

    private final NotificacionRepository repository;
    private final NotificacionProducer producer;

    public NotificacionConsumer(NotificacionRepository repository, NotificacionProducer producer) {
        this.repository = repository;
        this.producer = producer;
    }

    @Transactional
    @KafkaListener(topics = "${app.kafka.topic.eventos}", groupId = "${spring.kafka.consumer.group-id}")
    public void recibir(NotificacionEvento evento) {
        if (evento == null || evento.getTipo() == null || evento.getReferencia() == null) {
            return;
        }
        if (!"notificacion.solicitada".equals(evento.getTipo())) {
            return;
        }
        if (repository.existsByReferencia(evento.getReferencia())) {
            return;
        }

        Notificacion fila = new Notificacion();
        fila.setReferencia(evento.getReferencia());
        fila.setDestinatario(evento.getDestinatario());
        fila.setCanal(evento.getCanal());
        fila.setMensaje(evento.getMensaje());
        fila.setEstado("PENDIENTE");
        fila.setCreadoEn(LocalDateTime.now());
        repository.saveAndFlush(fila);

        if ("INVALIDO".equals(evento.getDestinatario())) {
            fila.setEstado("CANCELADA");
            repository.save(fila);
            producer.publicar("notificacion.fallida", evento.getReferencia(), evento.getDestinatario(),
                    evento.getCanal(), evento.getMensaje());
            return;
        }

        fila.setEstado("ENVIADA");
        repository.save(fila);
        producer.publicar("notificacion.enviada", evento.getReferencia(), evento.getDestinatario(),
                evento.getCanal(), evento.getMensaje());
    }
}

package com.raymisupreme.notificacion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class NotificacionProducer {

    private final KafkaTemplate<String, NotificacionEvento> kafka;
    private final String topic;

    public NotificacionProducer(KafkaTemplate<String, NotificacionEvento> kafka,
                                @Value("${app.kafka.topic.eventos}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    public void publicar(String tipo, String referencia, String destinatario, String canal, String mensaje) {
        NotificacionEvento evento = new NotificacionEvento();
        evento.setTipo(tipo);
        evento.setReferencia(referencia);
        evento.setDestinatario(destinatario);
        evento.setCanal(canal);
        evento.setMensaje(mensaje);
        kafka.send(topic, referencia, evento);
    }
}

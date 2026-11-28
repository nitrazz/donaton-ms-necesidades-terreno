package com.gestionDonaton.gestion_necesidades_terreno.consumer;

import com.gestionDonaton.gestion_necesidades_terreno.dto.NecesidadEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NecesidadKafkaConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(NecesidadKafkaConsumer.class);

    @KafkaListener(
            topics = "${app.kafka.topics.terreno}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumirEvento(
            ConsumerRecord<String, NecesidadEvent> registro) {

        NecesidadEvent evento = registro.value();

        if (evento == null
                || evento.idNecesidad() == null
                || evento.recursoNecesitado() == null
                || evento.recursoNecesitado().isBlank()
                || evento.cantidad() == null
                || !Double.isFinite(evento.cantidad().doubleValue())
                || evento.cantidad().doubleValue() <= 0
                || evento.ubicacionGeografica() == null
                || evento.ubicacionGeografica().isBlank()
                || evento.estado() == null
                || evento.estado().isBlank()) {

            log.warn(
                    "Evento Kafka invalido: topic={}, particion={}, offset={}",
                    registro.topic(),
                    registro.partition(),
                    registro.offset()
            );

            return;
        }

        log.info("Evento de terreno recibido desde Kafka");

        log.info(
                "Topic: {} | Particion: {} | Offset: {} | Key: {}",
                registro.topic(),
                registro.partition(),
                registro.offset(),
                registro.key()
        );

        log.info(
                "Necesidad ID: {} | Recurso: {} | Cantidad: {} | Ubicacion: {} | Estado: {}",
                evento.idNecesidad(),
                evento.recursoNecesitado(),
                evento.cantidad(),
                evento.ubicacionGeografica(),
                evento.estado()
        );

        log.info("Evento Kafka de terreno procesado correctamente");
    }
}
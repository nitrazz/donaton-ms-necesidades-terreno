package com.gestionDonaton.gestion_necesidades_terreno.producer;

import com.gestionDonaton.gestion_necesidades_terreno.dto.NecesidadEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class NecesidadKafkaProducer {

    private static final Logger log =
            LoggerFactory.getLogger(NecesidadKafkaProducer.class);

    private final KafkaTemplate<String, NecesidadEvent> kafkaTemplate;

    @Value("${app.kafka.topics.terreno}")
    private String topicTerreno;

    public NecesidadKafkaProducer(
            KafkaTemplate<String, NecesidadEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publicarEvento(NecesidadEvent evento) {

        String key = String.valueOf(evento.idNecesidad());

        kafkaTemplate.send(topicTerreno, key, evento)
                .whenComplete((resultado, error) -> {

                    if (error != null) {
                        log.error(
                                "Error publicando necesidad {} en Kafka",
                                key, error
                        );
                    } else {
                        log.info(
                                "Evento Kafka publicado: necesidad={}, topic={}, particion={}, offset={}",
                                key,
                                resultado.getRecordMetadata().topic(),
                                resultado.getRecordMetadata().partition(),
                                resultado.getRecordMetadata().offset()
                        );
                    }
                });
    }
}
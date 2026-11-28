package com.gestionDonaton.gestion_necesidades_terreno.service;

import com.gestionDonaton.gestion_necesidades_terreno.dto.NecesidadEvent;
import com.gestionDonaton.gestion_necesidades_terreno.dto.NecesidadRequestDTO;
import com.gestionDonaton.gestion_necesidades_terreno.dto.NecesidadResponseDTO;
import com.gestionDonaton.gestion_necesidades_terreno.entity.Necesidad;
import com.gestionDonaton.gestion_necesidades_terreno.producer.NecesidadKafkaProducer;
import com.gestionDonaton.gestion_necesidades_terreno.repository.NecesidadRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NecesidadService {

    private static final Logger log =
            LoggerFactory.getLogger(NecesidadService.class);

    private final NecesidadRepository necesidadRepository;
    private final NecesidadKafkaProducer necesidadKafkaProducer;

    public NecesidadService(
            NecesidadRepository necesidadRepository,
            NecesidadKafkaProducer necesidadKafkaProducer) {

        this.necesidadRepository = necesidadRepository;
        this.necesidadKafkaProducer = necesidadKafkaProducer;
    }

    public NecesidadResponseDTO reportarNecesidad(
            NecesidadRequestDTO request) {

        Necesidad nuevaNecesidad = new Necesidad(
                request.getRecursoNecesitado(),
                request.getCantidad(),
                request.getUbicacionGeografica()
        );

        Necesidad necesidadGuardada =
                necesidadRepository.save(nuevaNecesidad);

        publicarEvento(necesidadGuardada);

        return mapToResponseDTO(necesidadGuardada);
    }

    public List<NecesidadResponseDTO> listarTodas() {

        return necesidadRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public NecesidadResponseDTO atenderNecesidad(Long id) {

        Necesidad necesidad = necesidadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "No se encontró la necesidad con ID: " + id
                ));

        necesidad.setEstado("ATENDIDA");

        Necesidad actualizada =
                necesidadRepository.save(necesidad);

        publicarEvento(actualizada);

        return mapToResponseDTO(actualizada);
    }

    private void publicarEvento(Necesidad necesidad) {

        NecesidadEvent evento = new NecesidadEvent(
                necesidad.getId(),
                necesidad.getRecursoNecesitado(),
                necesidad.getCantidad(),
                necesidad.getUbicacionGeografica(),
                necesidad.getEstado()
        );

        try {

            necesidadKafkaProducer.publicarEvento(evento);

        } catch (Exception e) {

            log.error(
                    "Error publicando necesidad {} en Kafka",
                    necesidad.getId(),
                    e
            );
        }
    }

    private NecesidadResponseDTO mapToResponseDTO(
            Necesidad necesidad) {

        return new NecesidadResponseDTO(
                necesidad.getId(),
                necesidad.getRecursoNecesitado(),
                necesidad.getCantidad(),
                necesidad.getUbicacionGeografica(),
                necesidad.getEstado(),
                necesidad.getFechaReporte()
        );
    }
}
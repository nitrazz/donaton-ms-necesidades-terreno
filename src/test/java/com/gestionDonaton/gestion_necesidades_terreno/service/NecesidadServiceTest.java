package com.gestionDonaton.gestion_necesidades_terreno.service;

import com.gestionDonaton.gestion_necesidades_terreno.dto.NecesidadEvent;
import com.gestionDonaton.gestion_necesidades_terreno.dto.NecesidadRequestDTO;
import com.gestionDonaton.gestion_necesidades_terreno.dto.NecesidadResponseDTO;
import com.gestionDonaton.gestion_necesidades_terreno.entity.Necesidad;
import com.gestionDonaton.gestion_necesidades_terreno.producer.NecesidadKafkaProducer;
import com.gestionDonaton.gestion_necesidades_terreno.repository.NecesidadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NecesidadServiceTest {

    @Mock
    private NecesidadRepository necesidadRepository;

    @Mock
    private NecesidadKafkaProducer necesidadKafkaProducer;

    @InjectMocks
    private NecesidadService necesidadService;

    private NecesidadRequestDTO requestDTO;
    private Necesidad necesidadGuardada;

    @BeforeEach
    void setUp() {

        requestDTO = new NecesidadRequestDTO();
        requestDTO.setRecursoNecesitado("Agua Potable");
        requestDTO.setCantidad(100);
        requestDTO.setUbicacionGeografica(
                "Plaza Central, Comuna X"
        );

        necesidadGuardada = new Necesidad(
                "Agua Potable",
                100,
                "Plaza Central, Comuna X"
        );

        necesidadGuardada.setId(1L);
        necesidadGuardada.setEstado("PENDIENTE");
        necesidadGuardada.setFechaReporte(LocalDateTime.now());
    }

    @Test
    void testReportarNecesidad_Exito() {

        when(necesidadRepository.save(any(Necesidad.class)))
                .thenReturn(necesidadGuardada);

        NecesidadResponseDTO response =
                necesidadService.reportarNecesidad(requestDTO);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Agua Potable", response.getRecursoNecesitado());
        assertEquals("PENDIENTE", response.getEstado());

        verify(necesidadRepository, times(1))
                .save(any(Necesidad.class));

        verify(necesidadKafkaProducer, times(1))
                .publicarEvento(new NecesidadEvent(
                        1L,
                        "Agua Potable",
                        100,
                        "Plaza Central, Comuna X",
                        "PENDIENTE"
                ));
    }

    @Test
    void testListarTodas_Exito() {

        when(necesidadRepository.findAll())
                .thenReturn(List.of(necesidadGuardada));

        List<NecesidadResponseDTO> resultado =
                necesidadService.listarTodas();

        assertFalse(resultado.isEmpty());
        assertEquals(1, resultado.size());
        assertEquals(
                "Agua Potable",
                resultado.get(0).getRecursoNecesitado()
        );

        verify(necesidadRepository, times(1)).findAll();

        verifyNoInteractions(necesidadKafkaProducer);
    }

    @Test
    void testAtenderNecesidad_Exito() {

        when(necesidadRepository.findById(1L))
                .thenReturn(Optional.of(necesidadGuardada));

        when(necesidadRepository.save(any(Necesidad.class)))
                .thenReturn(necesidadGuardada);

        NecesidadResponseDTO response =
                necesidadService.atenderNecesidad(1L);

        assertNotNull(response);
        assertEquals("ATENDIDA", response.getEstado());

        verify(necesidadKafkaProducer, times(1))
                .publicarEvento(new NecesidadEvent(
                        1L,
                        "Agua Potable",
                        100,
                        "Plaza Central, Comuna X",
                        "ATENDIDA"
                ));
    }

    @Test
    void testAtenderNecesidad_NoEncontrada() {

        when(necesidadRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> necesidadService.atenderNecesidad(99L)
        );

        verifyNoInteractions(necesidadKafkaProducer);

        verify(necesidadRepository, never())
                .save(any(Necesidad.class));
    }

    @Test
    void testReportarNecesidad_ErrorKafka() {

        when(necesidadRepository.save(any(Necesidad.class)))
                .thenReturn(necesidadGuardada);

        doThrow(new RuntimeException("Error simulado Kafka"))
                .when(necesidadKafkaProducer)
                .publicarEvento(any(NecesidadEvent.class));

        NecesidadResponseDTO response =
                necesidadService.reportarNecesidad(requestDTO);

        assertNotNull(response);
        assertEquals(1L, response.getId());

        verify(necesidadRepository, times(1))
                .save(any(Necesidad.class));

        verify(necesidadKafkaProducer, times(1))
                .publicarEvento(any(NecesidadEvent.class));
    }
}
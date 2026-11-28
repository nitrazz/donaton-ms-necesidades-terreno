package com.gestionDonaton.gestion_necesidades_terreno.controller;

import com.gestionDonaton.gestion_necesidades_terreno.dto.NecesidadRequestDTO;
import com.gestionDonaton.gestion_necesidades_terreno.dto.NecesidadResponseDTO;
import com.gestionDonaton.gestion_necesidades_terreno.service.NecesidadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class NecesidadControllerTest {

    private MockMvc mockMvc;

    @Mock
    private NecesidadService necesidadService;

    private NecesidadResponseDTO responseDTO;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new NecesidadController(necesidadService)
                )
                .build();

        responseDTO = new NecesidadResponseDTO(
                1L,
                "Agua Potable",
                100,
                "Plaza Central",
                "PENDIENTE",
                LocalDateTime.now()
        );
    }

    @Test
    void testReportarNecesidad_Exito() throws Exception {

        when(necesidadService.reportarNecesidad(
                any(NecesidadRequestDTO.class)
        )).thenReturn(responseDTO);

        mockMvc.perform(
                        post("/api/v1/necesidades")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                {
                                    "recursoNecesitado": "Agua Potable",
                                    "cantidad": 100,
                                    "ubicacionGeografica": "Plaza Central"
                                }
                                """)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.recursoNecesitado")
                        .value("Agua Potable"))
                .andExpect(jsonPath("$.cantidad").value(100))
                .andExpect(jsonPath("$.estado")
                        .value("PENDIENTE"));

        verify(necesidadService, times(1))
                .reportarNecesidad(any(NecesidadRequestDTO.class));
    }

    @Test
    void testListarNecesidades_Exito() throws Exception {

        NecesidadResponseDTO segundaNecesidad =
                new NecesidadResponseDTO(
                        2L,
                        "Alimentos",
                        50,
                        "Sector Norte",
                        "PENDIENTE",
                        LocalDateTime.now()
                );

        when(necesidadService.listarTodas())
                .thenReturn(List.of(
                        responseDTO,
                        segundaNecesidad
                ));

        mockMvc.perform(get("/api/v1/necesidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].recursoNecesitado")
                        .value("Agua Potable"))
                .andExpect(jsonPath("$[1].recursoNecesitado")
                        .value("Alimentos"));

        verify(necesidadService, times(1))
                .listarTodas();
    }

    @Test
    void testAtenderNecesidad_Exito() throws Exception {

        NecesidadResponseDTO necesidadAtendida =
                new NecesidadResponseDTO(
                        1L,
                        "Agua Potable",
                        100,
                        "Plaza Central",
                        "ATENDIDA",
                        LocalDateTime.now()
                );

        when(necesidadService.atenderNecesidad(1L))
                .thenReturn(necesidadAtendida);

        mockMvc.perform(
                        patch("/api/v1/necesidades/1/atender")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.estado")
                        .value("ATENDIDA"));

        verify(necesidadService, times(1))
                .atenderNecesidad(1L);
    }
}
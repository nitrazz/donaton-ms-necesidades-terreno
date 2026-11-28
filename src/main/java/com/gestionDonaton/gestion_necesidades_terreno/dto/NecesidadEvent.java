package com.gestionDonaton.gestion_necesidades_terreno.dto;

public record NecesidadEvent(
        Long idNecesidad,
        String recursoNecesitado,
        Integer cantidad,
        String ubicacionGeografica,
        String estado
) {
}
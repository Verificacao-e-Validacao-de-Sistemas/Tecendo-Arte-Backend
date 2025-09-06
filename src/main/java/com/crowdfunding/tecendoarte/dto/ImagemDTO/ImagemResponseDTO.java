package com.crowdfunding.tecendoarte.dto.ImagemDTO;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagemResponseDTO {
    
    @JsonProperty("idImagem")
    private Long idImagem;

    @JsonProperty("dadosImagemBase64")
    private String dadosImagemBase64;

    @JsonProperty("descricao")
    private String descricao;

    @JsonProperty("tipoMime")
    private String tipoMime;
}
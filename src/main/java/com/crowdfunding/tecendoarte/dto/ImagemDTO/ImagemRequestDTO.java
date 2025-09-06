package com.crowdfunding.tecendoarte.dto.ImagemDTO;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagemRequestDTO {

    @JsonProperty("dadosImagemBase64")
    @NotBlank(message = "O conteúdo da imagem é obrigatório")
    private String dadosImagemBase64;

    @JsonProperty("descricao")
    private String descricao; 

    @JsonProperty("tipoMime")
    private String tipoMime; 
}
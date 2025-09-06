package com.crowdfunding.tecendoarte.services.implementations;

import com.crowdfunding.tecendoarte.dto.ImagemDTO.ImagemRequestDTO;
import com.crowdfunding.tecendoarte.dto.ImagemDTO.ImagemResponseDTO;
import com.crowdfunding.tecendoarte.dto.ProjetoDTO.ProjetoRequestDTO;
import com.crowdfunding.tecendoarte.dto.ProjetoDTO.ProjetoResponseDTO;
import com.crowdfunding.tecendoarte.models.Artista;
import com.crowdfunding.tecendoarte.models.Imagem;
import com.crowdfunding.tecendoarte.models.Projeto;
import com.crowdfunding.tecendoarte.models.enums.StatusProjeto;
import com.crowdfunding.tecendoarte.repositories.ArtistaRepository;
import com.crowdfunding.tecendoarte.repositories.ProjetoRepository;
import com.crowdfunding.tecendoarte.services.interfaces.ProjetoServiceInterface;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjetoService implements ProjetoServiceInterface {

    private final ProjetoRepository projetoRepository;
    private final ArtistaRepository artistaRepository;

    @Transactional
    public ProjetoResponseDTO cadastraProjeto(ProjetoRequestDTO dto, Long idArtistaAutenticado) {
        Artista artista = artistaRepository.findById(idArtistaAutenticado)
                .orElseThrow(() -> new EntityNotFoundException("Artista não encontrado."));

        Projeto projeto = Projeto.builder()
                .titulo(dto.getTitulo())
                .descricaoProjeto(dto.getDescricaoProjeto())
                .meta(dto.getMeta())
                .tipoArte(dto.getTipoArte())
                .artista(artista)
                .status(StatusProjeto.AGUARDANDO_AVALIACAO)
                .dataCriacao(LocalDate.now())
                .valorArrecadado(0.0)
                .build();

        if (dto.getImagens() != null && !dto.getImagens().isEmpty()) {
            List<Imagem> imagens = dto.getImagens().stream()
                .map(imgDto -> Imagem.builder()
                    .dadosImagem(Base64.getDecoder().decode(imgDto.getDadosImagemBase64()))
                    .descricao(imgDto.getDescricao())
                    .tipoMime(imgDto.getTipoMime())
                    .projeto(projeto)
                    .build())
                .collect(Collectors.toList());
            projeto.setImagens(imagens);
        }

        Projeto projetoSalvo = projetoRepository.save(projeto);
        return toResponseDTO(projetoSalvo);
    }

    @Transactional
    public ProjetoResponseDTO deletaProjeto(Long idProjeto, Long idArtistaAutenticado) {
        Projeto projeto = buscarProjetoPorId(idProjeto);

        if (!projeto.getArtista().getId().equals(idArtistaAutenticado)) {
            throw new AccessDeniedException("Você não tem permissão para modificar este projeto.");
        }

        projetoRepository.delete(projeto);
        return toResponseDTO(projeto);
    }

    @Transactional
    public ProjetoResponseDTO atualizaProjeto(Long idProjeto, ProjetoRequestDTO dto, Long idArtistaAutenticado) {
        Projeto projeto = buscarProjetoPorId(idProjeto);

        if (!projeto.getArtista().getId().equals(idArtistaAutenticado)) {
            throw new AccessDeniedException("Você não tem permissão para modificar este projeto.");
        }

        projeto.setTitulo(dto.getTitulo());
        projeto.setDescricaoProjeto(dto.getDescricaoProjeto());
        projeto.setMeta(dto.getMeta());
        projeto.setTipoArte(dto.getTipoArte());

        projeto = projetoRepository.save(projeto);
        return toResponseDTO(projeto);
    }

    @Transactional(readOnly = true)
    public ProjetoResponseDTO buscarPorId(Long idProjeto) {
        Projeto projeto = buscarProjetoPorId(idProjeto);
        return toResponseDTO(projeto);
    }

    public List<ProjetoResponseDTO> listarProjetos() {
        List<Projeto> projetos = projetoRepository.findAll();

        if (projetos.isEmpty()) {
            throw new EntityNotFoundException("Nenhum projeto encontrado.");
        }
        
        return projetos.stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private Projeto buscarProjetoPorId(Long idProjeto) {
        return projetoRepository.findById(idProjeto)
                .orElseThrow(() -> new EntityNotFoundException("Projeto não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<ProjetoResponseDTO> consultarProjetosPorArtista(String nomeArtista) {
        Artista artista = artistaRepository.findByContaNomeContainingIgnoreCase(nomeArtista)
                .orElseThrow(() -> new EntityNotFoundException("Artista não encontrado."));
        return projetoRepository.findByArtistaId(artista.getId()).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProjetoResponseDTO adicionarImagensAoProjeto(Long idProjeto, List<ImagemRequestDTO> imagensDto, Long idArtistaAutenticado) {
        Projeto projeto = buscarProjetoPorId(idProjeto);

        if (!projeto.getArtista().getId().equals(idArtistaAutenticado)) {
            throw new AccessDeniedException("Você não tem permissão para modificar este projeto.");
        }

        for (ImagemRequestDTO dto : imagensDto) {
            byte[] dadosImagem = Base64.getDecoder().decode(dto.getDadosImagemBase64());
            Imagem imagem = Imagem.builder()
                .dadosImagem(dadosImagem)
                .descricao(dto.getDescricao())
                .projeto(projeto)
                .build();
            projeto.getImagens().add(imagem);
        }
        projeto = projetoRepository.save(projeto);
        return toResponseDTO(projeto);
    }

    public Long getIdArtistaAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = (String) authentication.getPrincipal();
        return artistaRepository.findByContaEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Artista não encontrado."))
                .getId();
    }

    private ProjetoResponseDTO toResponseDTO(Projeto projeto) {
        List<ImagemResponseDTO> imagensDTO = projeto.getImagens().stream()
        .map(imagem -> ImagemResponseDTO.builder()
            .idImagem(imagem.getIdImagem())
            .dadosImagemBase64(Base64.getEncoder().encodeToString(imagem.getDadosImagem()))
            .descricao(imagem.getDescricao())
            .tipoMime(imagem.getTipoMime())
            .build())
        .toList();
        
        return ProjetoResponseDTO.builder()
                .idProjeto(projeto.getIdProjeto())
                .titulo(projeto.getTitulo())
                .descricaoProjeto(projeto.getDescricaoProjeto())
                .meta(projeto.getMeta())
                .valorArrecadado(projeto.getValorArrecadado())
                .dataCriacao(projeto.getDataCriacao())
                .status(projeto.getStatus())
                .tipoArte(projeto.getTipoArte())
                .nomeArtista(projeto.getArtista().getConta().getNome())
                .imagens(imagensDTO)
                .build();
    }
}
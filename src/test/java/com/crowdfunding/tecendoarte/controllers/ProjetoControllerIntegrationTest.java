package com.crowdfunding.tecendoarte.controllers;

import com.crowdfunding.tecendoarte.models.Artista;
import com.crowdfunding.tecendoarte.models.Conta;
import com.crowdfunding.tecendoarte.models.Projeto;
import com.crowdfunding.tecendoarte.models.enums.TipoArte;
import com.crowdfunding.tecendoarte.models.enums.TipoConta;
import com.crowdfunding.tecendoarte.models.enums.StatusProjeto;
import com.crowdfunding.tecendoarte.repositories.ArtistaRepository;
import com.crowdfunding.tecendoarte.repositories.ContaRepository;
import com.crowdfunding.tecendoarte.repositories.ProjetoRepository;
import com.crowdfunding.tecendoarte.repositories.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProjetoControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ArtistaRepository artistaRepository;

    @Autowired
    private ProjetoRepository projetoRepository;

    @Autowired
    private ContaRepository contaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    private Artista artista;

    @BeforeEach
    void setUp() {

        projetoRepository.deleteAll();
        artistaRepository.deleteAll();
        usuarioRepository.deleteAll();
        contaRepository.deleteAll();

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        Conta conta = Conta.builder()
                .nome("Artista Teste")
                .email("artista@exemplo.com")
                .senha(passwordEncoder.encode("senha123"))
                .tipoConta(TipoConta.ARTISTA)
                .build();
        conta = contaRepository.save(conta);

        artista = Artista.builder()
                .conta(conta)
                .descricao("Artista de pintura")
                .categorias(List.of(TipoArte.PINTURA))
                .build();
        artista = artistaRepository.save(artista);
    }


    private String buildProjetoRequestJson(String titulo, String descricao, double meta, String tipoArte) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "titulo", titulo,
                "descricaoProjeto", descricao,
                "meta", meta,
                "tipoArte", tipoArte
        ));
    }

    @Test
    void deveCadastrarProjetoComSucesso() throws Exception {
        String payload = buildProjetoRequestJson("Projeto 1", "Descrição do projeto", 1000.0, "PINTURA");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(artista.getConta().getEmail(), null, List.of())
        );

        mockMvc.perform(post("/projetos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Projeto 1"))
                .andExpect(jsonPath("$.descricaoProjeto").value("Descrição do projeto"))
                .andExpect(jsonPath("$.meta").value(1000.0))
                .andExpect(jsonPath("$.tipoArte").value("PINTURA"));
    }

    @Test
    void deveBuscarProjetoPorIdComSucesso() throws Exception {
        Projeto projeto = Projeto.builder()
                .titulo("Projeto 2")
                .descricaoProjeto("Desc")
                .meta(500.0)
                .tipoArte(TipoArte.PINTURA)
                .artista(artista)
                .dataCriacao(LocalDate.now())
                .status(StatusProjeto.AGUARDANDO_AVALIACAO)
                .valorArrecadado(0.0)
                .build();
        projeto = projetoRepository.save(projeto);

        mockMvc.perform(get("/projetos/" + projeto.getIdProjeto()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProjeto").value(projeto.getIdProjeto()))
                .andExpect(jsonPath("$.titulo").value("Projeto 2"));
    }

    @Test
    void deveRetornarNotFoundAoBuscarProjetoInexistente() throws Exception {
        mockMvc.perform(get("/projetos/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveListarProjetosComSucesso() throws Exception {
        Projeto projeto = Projeto.builder()
                .titulo("Projeto Teste")
                .descricaoProjeto("Descrição teste")
                .meta(1000.0)
                .tipoArte(TipoArte.DESENHO)
                .artista(artista)
                .dataCriacao(LocalDate.now())
                .status(StatusProjeto.AGUARDANDO_AVALIACAO)
                .valorArrecadado(0.0)
                .build();

        projeto = projetoRepository.save(projeto);

        mockMvc.perform(get("/projetos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idProjeto").value(projeto.getIdProjeto()))
                .andExpect(jsonPath("$[0].titulo").value("Projeto Teste"));
    }

    @Test
    void deveRetornar404QuandoNaoExistirProjetosParaListar() throws Exception {
        projetoRepository.deleteAll();

        mockMvc.perform(get("/projetos"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Nenhum projeto encontrado."));
    }

    @Test
    void deveAtualizarProjetoComSucesso() throws Exception {
        Projeto projeto = Projeto.builder()
                .titulo("Projeto Antigo")
                .descricaoProjeto("Desc")
                .meta(500.0)
                .tipoArte(TipoArte.PINTURA)
                .artista(artista)
                .dataCriacao(LocalDate.now())
                .status(StatusProjeto.AGUARDANDO_AVALIACAO)
                .valorArrecadado(0.0)
                .build();
        projeto = projetoRepository.save(projeto);

        String payload = buildProjetoRequestJson("Projeto Atualizado", "Nova descrição", 1500.0, "PINTURA");

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(artista.getConta().getEmail(), null, List.of())
        );

        mockMvc.perform(put("/projetos/" + projeto.getIdProjeto())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Projeto Atualizado"))
                .andExpect(jsonPath("$.descricaoProjeto").value("Nova descrição"))
                .andExpect(jsonPath("$.meta").value(1500.0));
    }

    @Test
    void deveDeletarProjetoComSucesso() throws Exception {
        Projeto projeto = Projeto.builder()
                .titulo("Projeto Deletar")
                .descricaoProjeto("Desc")
                .meta(500.0)
                .tipoArte(TipoArte.PINTURA)
                .artista(artista)
                .dataCriacao(LocalDate.now())
                .status(StatusProjeto.AGUARDANDO_AVALIACAO)
                .valorArrecadado(0.0)
                .build();
        projeto = projetoRepository.save(projeto);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(artista.getConta().getEmail(), null, List.of())
        );

        mockMvc.perform(delete("/projetos/" + projeto.getIdProjeto()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Projeto deletado com sucesso."))
                .andExpect(jsonPath("$.idProjeto").value(projeto.getIdProjeto()));
    }

    @Test
    void deveConsultarProjetosPorArtista() throws Exception {
        Projeto projeto1 = Projeto.builder()
                .titulo("Projeto A")
                .descricaoProjeto("Desc A")
                .meta(100.0)
                .tipoArte(TipoArte.PINTURA)
                .artista(artista)
                .dataCriacao(LocalDate.now())
                .status(StatusProjeto.AGUARDANDO_AVALIACAO)
                .valorArrecadado(0.0)
                .build();
        Projeto projeto2 = Projeto.builder()
                .titulo("Projeto B")
                .descricaoProjeto("Desc B")
                .meta(200.0)
                .tipoArte(TipoArte.ESCULTURA)
                .artista(artista)
                .dataCriacao(LocalDate.now())
                .status(StatusProjeto.AGUARDANDO_AVALIACAO)
                .valorArrecadado(0.0)
                .build();
        projetoRepository.saveAll(List.of(projeto1, projeto2));

        mockMvc.perform(get("/projetos/consultar-por-artista")
                        .param("nomeArtista", artista.getConta().getNome()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Projeto A"))
                .andExpect(jsonPath("$[1].titulo").value("Projeto B"));
    }

    @Test
    void deveRetornarNotFoundAoConsultarProjetosPorArtistaInexistente() throws Exception {
        mockMvc.perform(get("/projetos/consultar-por-artista")
                        .param("nomeArtista", "Inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Artista não encontrado"));
    }
    
    @Test
    void deveAdicionarImagensAoProjetoComSucesso() throws Exception {
        Projeto projeto = Projeto.builder()
                .titulo("Projeto Imagem")
                .descricaoProjeto("Desc")
                .meta(500.0)
                .tipoArte(TipoArte.PINTURA)
                .artista(artista)
                .dataCriacao(LocalDate.now())
                .status(StatusProjeto.AGUARDANDO_AVALIACAO)
                .valorArrecadado(0.0)
                .build();
        projeto = projetoRepository.save(projeto);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(artista.getConta().getEmail(), null, List.of())
        );

        String imagensJson = "[{\"dadosImagemBase64\":\"iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/wIAAgMBApUAAAAASUVORK5CYII=\",\"descricao\":\"Imagem de teste\"}]";

        mockMvc.perform(post("/projetos/" + projeto.getIdProjeto() + "/imagens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(imagensJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imagens[0].descricao").value("Imagem de teste"))
                .andExpect(jsonPath("$.imagens[0].idImagem").exists());
        }

    @Test
    void deveRetornarNotFoundAoAdicionarImagensEmProjetoInexistente() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(artista.getConta().getEmail(), null, List.of())
        );

        String imagensJson = "[{\"dadosImagemBase64\":\"iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/wIAAgMBApUAAAAASUVORK5CYII=\",\"descricao\":\"Imagem de teste\"}]";

        mockMvc.perform(post("/projetos/99999/imagens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(imagensJson))
                .andExpect(status().isNotFound());
        }

    @Test
    void deveRetornarForbiddenAoAdicionarImagensEmProjetoDeOutroArtista() throws Exception {
        // Cria outro artista e projeto
        Conta outraConta = Conta.builder()
                .nome("Outro Artista")
                .email("outro@exemplo.com")
                .senha(passwordEncoder.encode("senha123"))
                .tipoConta(TipoConta.ARTISTA)
                .build();
        outraConta = contaRepository.save(outraConta);

        Artista outroArtista = Artista.builder()
                .conta(outraConta)
                .descricao("Outro artista")
                .categorias(List.of(TipoArte.PINTURA))
                .build();
        outroArtista = artistaRepository.save(outroArtista);

        Projeto projetoDeOutro = Projeto.builder()
                .titulo("Projeto Outro")
                .descricaoProjeto("Desc")
                .meta(500.0)
                .tipoArte(TipoArte.PINTURA)
                .artista(outroArtista)
                .dataCriacao(LocalDate.now())
                .status(StatusProjeto.AGUARDANDO_AVALIACAO)
                .valorArrecadado(0.0)
                .build();
        projetoDeOutro = projetoRepository.save(projetoDeOutro);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(artista.getConta().getEmail(), null, List.of())
        );

        String imagensJson = "[{\"dadosImagemBase64\":\"iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/wIAAgMBApUAAAAASUVORK5CYII=\",\"descricao\":\"Imagem de teste\"}]";

        mockMvc.perform(post("/projetos/" + projetoDeOutro.getIdProjeto() + "/imagens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(imagensJson))
                .andExpect(status().isForbidden());
        }

    @Test
    void deveRetornarErroAoAdicionarImagemComBase64Invalido() throws Exception {
        Projeto projeto = Projeto.builder()
                .titulo("Projeto Base64")
                .descricaoProjeto("Desc")
                .meta(500.0)
                .tipoArte(TipoArte.PINTURA)
                .artista(artista)
                .dataCriacao(LocalDate.now())
                .status(StatusProjeto.AGUARDANDO_AVALIACAO)
                .valorArrecadado(0.0)
                .build();
        projeto = projetoRepository.save(projeto);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(artista.getConta().getEmail(), null, List.of())
        );

        String imagensJson = "[{\"dadosImagemBase64\":\"base64_invalido\",\"descricao\":\"Imagem inválida\"}]";

        mockMvc.perform(post("/projetos/" + projeto.getIdProjeto() + "/imagens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(imagensJson))
                .andExpect(status().isBadRequest());
        }

    @Test
    void deveRetornarForbiddenAoAdicionarImagensSemAutenticacao() throws Exception {
        Projeto projeto = Projeto.builder()
                .titulo("Projeto Sem Auth")
                .descricaoProjeto("Desc")
                .meta(500.0)
                .tipoArte(TipoArte.PINTURA)
                .artista(artista)
                .dataCriacao(LocalDate.now())
                .status(StatusProjeto.AGUARDANDO_AVALIACAO)
                .valorArrecadado(0.0)
                .build();
        projeto = projetoRepository.save(projeto);

        String imagensJson = "[{\"dadosImagemBase64\":\"iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/wIAAgMBApUAAAAASUVORK5CYII=\",\"descricao\":\"Imagem de teste\"}]";

        mockMvc.perform(post("/projetos/" + projeto.getIdProjeto() + "/imagens")
                .contentType(MediaType.APPLICATION_JSON)
                .content(imagensJson))
                .andExpect(status().isForbidden()); // ou .isUnauthorized() dependendo da config
        }
}
package cesar.edu.cesaredu.ui.backend.demonstracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import cesar.edu.cesaredu.BackendAplicacao;

/**
 * Exercita, com os dados de demonstração, os endpoints e os parâmetros que as telas do professor usam, e confere os
 * campos do JSON que o frontend lê. Protege o contrato entre `professor-api.ts` e o backend.
 */
@SpringBootTest(classes = BackendAplicacao.class, properties = "cesaredu.demonstracao.professor.ativa=true")
class TelasDoProfessorApiTest {
	@Autowired
	private WebApplicationContext contexto;
	@Autowired
	private JdbcTemplate jdbc;

	private MockMvc mvc;

	@BeforeEach
	void preparar() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
	}

	private String get(String caminho, String usuario) throws Exception {
		var resposta = mvc.perform(MockMvcRequestBuilders.get(caminho).with(httpBasic(usuario, usuario))).andReturn()
				.getResponse();
		var corpo = resposta.getContentAsString(StandardCharsets.UTF_8);
		assertEquals(200, resposta.getStatus(), caminho + " -> " + corpo);
		return corpo;
	}

	private void contem(String corpo, String... trechos) {
		for (var trecho : trechos) {
			assertTrue(corpo.contains(trecho), "Faltou " + trecho + " em " + corpo);
		}
	}

	private long id(String sql) {
		return jdbc.queryForObject(sql, Long.class);
	}

	@Test
	void cursosDoProfessorTrazContagensECargaHorariaEFiltraPorIdentificador() throws Exception {
		var cursos = get("/backend/cursos/pesquisa?ordenacao=TITULO&tamanhoPagina=1000", "professor");
		contem(cursos, "\"titulo\":\"Atendimento ao Cidadão\"", "\"quantidadeModulos\":3", "\"quantidadeAulas\":9",
				"\"duracaoMinutos\":", "\"quantidadeAlunos\":1", "\"situacao\":\"ARQUIVADO\"",
				"\"professorResponsavel\":\"professor\"");

		var atendimento = id("select CUR_ID from CUR_CURSO where CUR_TITULO = 'Atendimento ao Cidadão'");
		var filtrado = get("/backend/cursos/pesquisa?identificador=" + atendimento, "professor");
		contem(filtrado, "Atendimento ao Cidadão");
		assertTrue(!filtrado.contains("Licitações"), filtrado);
	}

	@Test
	void modulosEAulasSeguemAOrdemEFiltramAsAulasAtivas() throws Exception {
		var atendimento = id("select CUR_ID from CUR_CURSO where CUR_TITULO = 'Atendimento ao Cidadão'");
		var modulos = get("/backend/modulos/pesquisa?curso=" + atendimento + "&ordenacao=POSICAO&tamanhoPagina=1000",
				"professor");
		contem(modulos, "\"titulo\":\"Fundamentos do atendimento\"", "\"posicao\":1", "\"quantidadeAulas\":3",
				"\"duracaoMinutos\":45");

		var modulo = id("select MOD_ID from MOD_MODULO where MOD_TITULO = 'Fundamentos do atendimento'");
		var aulas = get("/backend/aulas/pesquisa?modulo=" + modulo + "&ordenacao=POSICAO&situacao=ATIVA&tamanhoPagina=1000",
				"professor");
		contem(aulas, "\"titulo\":\"O servidor e o cidadão\"", "\"duracaoMinutos\":12", "\"situacao\":\"ATIVA\"",
				"\"conteudo\":\"https://");
	}

	@Test
	void materiaisTrazemNomeETamanhoDoArquivo() throws Exception {
		var aula = id("select AUL_ID from AUL_AULA where AUL_TITULO = 'Princípios do atendimento público'");
		var materiais = get("/backend/materiais/pesquisa?aula=" + aula + "&ordenacao=TITULO&tamanhoPagina=1000",
				"professor");
		contem(materiais, "\"nomeArquivo\":\"guia-de-atendimento.pdf\"", "\"tamanhoBytes\":", "\"tipo\":\"ARQUIVO\"",
				"\"tipo\":\"LINK_EXTERNO\"", "\"nomeArquivo\":null");
	}

	@Test
	void provaDoCursoEDesempenhoDoProfessorResponsavel() throws Exception {
		var atendimento = id("select CUR_ID from CUR_CURSO where CUR_TITULO = 'Atendimento ao Cidadão'");
		var provas = get("/backend/cesaredu/prova/pesquisa?curso=" + atendimento, "professor");
		contem(provas, "\"notaCorte\":70", "\"quantidadeQuestoes\":2", "\"cursoTitulo\":\"Atendimento ao Cidadão\"");

		var prova = id("select PRO_ID from PRO_PROVA where CUR_ID = " + atendimento);
		var completa = get("/backend/cesaredu/prova/" + prova + "/alteracao", "professor");
		contem(completa, "\"agregado\"", "\"questoes\"", "\"alternativas\"", "\"correta\":true", "Impessoalidade");
		var desempenho = get("/backend/cesaredu/prova/" + prova + "/desempenho", "professor");
		contem(desempenho, "\"alunosQueFizeram\":0", "\"aprovacaoPrimeiraTentativa\":0", "\"mediaNotas\":0");
	}

	@Test
	void comentariosEMensagensDaAulaTrazemARespostaDoProfessor() throws Exception {
		var aula = id("select AUL_ID from AUL_AULA where AUL_TITULO = 'Princípios do atendimento público'");
		var comentarios = get("/backend/cesaredu/comentario/pesquisa?aula=" + aula + "&ordenacao=INSTANTE&tamanhoPagina=1000",
				"professor");
		contem(comentarios, "\"autor\":\"servidor\"", "\"quantidadeRespostas\":1", "\"professor\":false",
				"\"comentarioPai\":null");

		var pai = id("select min(COM_ID) from COM_COMENTARIO");
		var respostas = get("/backend/cesaredu/comentario/pesquisa?aula=" + aula + "&pai=" + pai
				+ "&ordenacao=INSTANTE&tamanhoPagina=1000", "professor");
		contem(respostas, "\"autor\":\"professor\"", "\"professor\":true", "Boa pergunta");
	}

	@Test
	void autenticacaoDoProfessorTrazOPapel() throws Exception {
		var autenticacao = get("/backend/autenticacao", "professor");
		contem(autenticacao, "\"usuario\":\"professor\"", "PROFESSOR");
	}
}

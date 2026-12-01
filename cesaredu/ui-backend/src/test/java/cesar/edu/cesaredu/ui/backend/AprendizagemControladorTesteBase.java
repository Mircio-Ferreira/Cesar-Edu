package cesar.edu.cesaredu.ui.backend;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import cesar.edu.cesaredu.BackendAplicacao;

/**
 * Base dos testes de ponta a ponta da aprendizagem do aluno (AMANDA-F2): segurança real, JSON, serviços,
 * repositórios e banco em memória. Cada teste cria o próprio curso, com título único.
 */
@SpringBootTest(classes = BackendAplicacao.class)
public abstract class AprendizagemControladorTesteBase {
	private static final AtomicInteger SEQUENCIA = new AtomicInteger();

	@Autowired
	private WebApplicationContext contexto;

	@Autowired
	private JdbcTemplate jdbc;

	private final Map<String, String> alunosDaTrilha = new HashMap<>();
	private String trilhaDeTeste;
	private String professorDeTeste;
	private String gestorDeTeste;

	protected MockMvc mvc;

	protected record Resposta(int status, String corpo) {
	}

	/** Curso de teste com um módulo e as aulas informadas, em ordem. */
	protected record CursoDeTeste(String identificador, String titulo, List<String> aulas) {
	}

	@BeforeEach
	void prepararMvc() {
		mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
	}

	/**
	 * Usuário em memória cuja senha é igual ao nome (professor, gestor). O `servidor` é um aluno da trilha de teste, porque
	 * a matrícula no curso exige matrícula ativa na trilha do professor do curso (AMANDA-F2 RN5).
	 */
	protected RequestPostProcessor basico(String usuario) {
		return "servidor".equals(usuario) ? aluno("servidor") : httpBasic(usuario, usuario);
	}

	/** Aluno com matrícula ativa na trilha de teste, sem precisar de um usuário novo na configuração de segurança. */
	protected RequestPostProcessor aluno(String login) {
		var identificador = alunosDaTrilha.computeIfAbsent(login, chave -> {
			var aluno = inserirUsuario("SERVIDOR");
			jdbc.update("insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA) values (?, ?, true)",
					Long.valueOf(aluno), Long.valueOf(trilhaDeTeste()));
			return aluno;
		});
		return user(identificador).authorities(new SimpleGrantedAuthority("SERVIDOR"));
	}

	/** Aluno com matrícula ativa em outra trilha, de outro professor: não vê os cursos da trilha de teste. */
	protected RequestPostProcessor alunoDeOutraTrilha() {
		var gestor = inserirUsuario("GESTOR");
		jdbc.update("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values ('Outra trilha de teste', ?)",
				Long.valueOf(gestor));
		var trilha = jdbc.queryForObject("select max(TDA_ID) from TDA_TRILHA_APRENDIZAGEM", Long.class);
		var aluno = inserirUsuario("SERVIDOR");
		jdbc.update("insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA) values (?, ?, true)",
				Long.valueOf(aluno), trilha);
		return user(aluno).authorities(new SimpleGrantedAuthority("SERVIDOR"));
	}

	/** O gestor responsável pela trilha de teste. */
	protected RequestPostProcessor gestorDaTrilha() {
		trilhaDeTeste();
		return user(gestorDeTeste).authorities(new SimpleGrantedAuthority("GESTOR"));
	}

	/** Identificador da trilha de teste. */
	protected String trilhaDeTesteId() {
		return trilhaDeTeste();
	}

	/** Servidor sem matrícula em nenhuma trilha. */
	protected RequestPostProcessor alunoSemTrilha() {
		return user(inserirUsuario("SERVIDOR")).authorities(new SimpleGrantedAuthority("SERVIDOR"));
	}

	private String inserirUsuario(String perfil) {
		var numero = SEQUENCIA.incrementAndGet();
		jdbc.update("insert into USU_USUARIO (USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, USU_ATIVO, "
				+ "USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE) values (?, ?, ?, ?, true, 'x', false)",
				"Usuário de teste " + numero, String.format("8%010d", numero), "teste-" + numero + "@teste.org", perfil);
		return jdbc.queryForObject("select max(USU_ID) from USU_USUARIO", String.class);
	}

	/** Trilha de teste, com o gestor e o professor dos cursos criados por `criarCurso`. */
	private String trilhaDeTeste() {
		if (trilhaDeTeste == null) {
			gestorDeTeste = inserirUsuario("GESTOR");
			jdbc.update("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values ('Trilha de teste', ?)",
					Long.valueOf(gestorDeTeste));
			trilhaDeTeste = jdbc.queryForObject("select max(TDA_ID) from TDA_TRILHA_APRENDIZAGEM", String.class);
			professorDeTeste = inserirUsuario("PROFESSOR");
			jdbc.update("insert into VPT_VINCULO_PROFESSOR_TRILHA (USU_ID, TDA_ID) values (?, ?)",
					Long.valueOf(professorDeTeste), Long.valueOf(trilhaDeTeste));
		}
		return trilhaDeTeste;
	}

	/** Identificador do professor responsável pelos cursos de teste, que pertence à trilha de teste. */
	protected String professorDeTeste() {
		trilhaDeTeste();
		return professorDeTeste;
	}

	protected Resposta chamar(String metodo, String caminho, RequestPostProcessor autenticacao) throws Exception {
		var requisicao = MockMvcRequestBuilders.request(HttpMethod.valueOf(metodo), caminho).with(autenticacao);
		if (!"GET".equals(metodo)) {
			requisicao = requisicao.with(csrf());
		}
		var resposta = mvc.perform(requisicao).andReturn().getResponse();
		return new Resposta(resposta.getStatus(), resposta.getContentAsString(StandardCharsets.UTF_8));
	}

	protected Resposta get(String caminho, RequestPostProcessor autenticacao) throws Exception {
		return chamar("GET", caminho, autenticacao);
	}

	protected Resposta post(String caminho, RequestPostProcessor autenticacao) throws Exception {
		return chamar("POST", caminho, autenticacao);
	}

	/** POST com corpo JSON, para os pedidos que levam dados (por exemplo, a avaliação do curso). */
	protected Resposta postJson(String caminho, String json, RequestPostProcessor autenticacao) throws Exception {
		var resposta = mvc.perform(MockMvcRequestBuilders.post(caminho).contentType(MediaType.APPLICATION_JSON)
				.content(json).with(autenticacao).with(csrf())).andReturn().getResponse();
		return new Resposta(resposta.getStatus(), resposta.getContentAsString(StandardCharsets.UTF_8));
	}

	protected CursoDeTeste criarCurso(String situacao, int totalAulas) {
		var titulo = "Curso-de-aprendizagem-" + SEQUENCIA.incrementAndGet();
		jdbc.update("insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values (?, 'Descrição', ?, ?)",
				titulo, situacao, professorDeTeste());
		var curso = jdbc.queryForObject("select max(CUR_ID) from CUR_CURSO", String.class);
		jdbc.update("insert into MOD_MODULO (CUR_ID, MOD_TITULO, MOD_DESCRICAO, MOD_POSICAO) values (?, 'Módulo', 'Descrição', 1)",
				Long.valueOf(curso));
		var modulo = jdbc.queryForObject("select max(MOD_ID) from MOD_MODULO", Long.class);
		var aulas = new ArrayList<String>();
		for (var posicao = 1; posicao <= totalAulas; posicao++) {
			jdbc.update("insert into AUL_AULA (MOD_ID, AUL_TITULO, AUL_DESCRICAO, AUL_DURACAO_MINUTOS, AUL_CONTEUDO, AUL_POSICAO, AUL_SITUACAO) "
					+ "values (?, ?, 'Descrição', 10, 'https://exemplo.com/aula', ?, 'ATIVA')", modulo,
					"Aula " + posicao + " de " + titulo, posicao);
			aulas.add(jdbc.queryForObject("select max(AUL_ID) from AUL_AULA", String.class));
		}
		return new CursoDeTeste(curso, titulo, aulas);
	}

	protected Resposta matricular(CursoDeTeste curso, RequestPostProcessor autenticacao) throws Exception {
		return post("/backend/cesaredu/matricula-curso/cursos/" + curso.identificador() + "/matricular", autenticacao);
	}

	protected Resposta concluir(CursoDeTeste curso, int numeroDaAula, RequestPostProcessor autenticacao)
			throws Exception {
		return post("/backend/cesaredu/progresso-aula/cursos/" + curso.identificador() + "/aulas/"
				+ curso.aulas().get(numeroDaAula - 1) + "/concluir", autenticacao);
	}

	protected Resposta meusCursos(CursoDeTeste curso, RequestPostProcessor autenticacao) throws Exception {
		return get("/backend/cesaredu/matricula-curso/pesquisa?cursoTitulo=" + curso.titulo(), autenticacao);
	}
}

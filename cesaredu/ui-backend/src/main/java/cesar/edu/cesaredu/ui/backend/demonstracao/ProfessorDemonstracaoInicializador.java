package cesar.edu.cesaredu.ui.backend.demonstracao;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import cesar.edu.cesaredu.aplicacao.cesaredu.material.ArquivoMaterialConteudo;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.spi.IArquivoMaterialArmazenamento;
import cesar.edu.cesaredu.dominio.cesaredu.aula.Aula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.spi.IAulaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.Comentario;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.spi.IComentarioRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.spi.ICursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.material.Material;
import cesar.edu.cesaredu.dominio.cesaredu.material.TipoMaterial;
import cesar.edu.cesaredu.dominio.cesaredu.material.spi.IMaterialRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.Modulo;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.spi.IModuloRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Alternativa;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Questao;
import cesar.edu.cesaredu.dominio.cesaredu.prova.spi.IProvaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

/**
 * Cria, para a conta de demonstração `professor`, os cursos do protótipo de telas (`docs/prototipo-telas`) com módulos,
 * aulas, materiais, prova e comentários, para que as telas do professor não abram vazias.
 *
 * <p>Usa os construtores dos agregados, que validam seus invariantes, e os repositórios de domínio. Não usa os serviços
 * porque eles conferem o usuário autenticado e, na partida da aplicação, não há ninguém autenticado. Só roda quando a
 * chave `cesaredu.demonstracao.professor.ativa` é verdadeira e o professor ainda não tem cursos, então reiniciar a
 * aplicação não duplica nada.
 */
@Component
public final class ProfessorDemonstracaoInicializador implements ApplicationRunner {
	static final String PROFESSOR = "professor";
	static final String SERVIDOR = "servidor";

	private final boolean ativa;
	private final JdbcTemplate jdbc;
	private final TransactionTemplate transacao;
	private final ICursoRepositorio cursos;
	private final IModuloRepositorio modulos;
	private final IAulaRepositorio aulas;
	private final IMaterialRepositorio materiais;
	private final IArquivoMaterialArmazenamento arquivos;
	private final IProvaRepositorio provas;
	private final IComentarioRepositorio comentarios;
	private final IMatriculaCursoRepositorio matriculas;

	public ProfessorDemonstracaoInicializador(@Value("${cesaredu.demonstracao.professor.ativa:false}") boolean ativa,
			JdbcTemplate jdbc, TransactionTemplate transacao, ICursoRepositorio cursos, IModuloRepositorio modulos,
			IAulaRepositorio aulas, IMaterialRepositorio materiais, IArquivoMaterialArmazenamento arquivos,
			IProvaRepositorio provas, IComentarioRepositorio comentarios, IMatriculaCursoRepositorio matriculas) {
		this.ativa = ativa;
		this.jdbc = Objects.requireNonNull(jdbc);
		this.transacao = Objects.requireNonNull(transacao);
		this.cursos = Objects.requireNonNull(cursos);
		this.modulos = Objects.requireNonNull(modulos);
		this.aulas = Objects.requireNonNull(aulas);
		this.materiais = Objects.requireNonNull(materiais);
		this.arquivos = Objects.requireNonNull(arquivos);
		this.provas = Objects.requireNonNull(provas);
		this.comentarios = Objects.requireNonNull(comentarios);
		this.matriculas = Objects.requireNonNull(matriculas);
	}

	@Override
	public void run(ApplicationArguments argumentos) {
		if (ativa && !professorPossuiCursos()) {
			transacao.executeWithoutResult(status -> criar());
		}
	}

	private boolean professorPossuiCursos() {
		var total = jdbc.queryForObject("select count(*) from CUR_CURSO where CUR_PROFESSOR = ?", Integer.class,
				PROFESSOR);
		return total != null && total > 0;
	}

	private void criar() {
		var atendimento = curso("Atendimento ao Cidadão",
				"Boas práticas de atendimento presencial, digital e telefônico nos serviços da Prefeitura.",
				SituacaoCurso.PUBLICADO);
		var fundamentos = modulo(atendimento, 1, "Fundamentos do atendimento",
				"Conceitos básicos do atendimento ao cidadão.");
		aula(fundamentos, 1, "O servidor e o cidadão", "O papel do servidor no atendimento.", 12);
		var principios = aula(fundamentos, 2, "Princípios do atendimento público",
				"Eficiência, impessoalidade e respeito ao cidadão.", 18);
		aula(fundamentos, 3, "Canais de atendimento", "Presencial, telefone, e-mail e portal.", 15);
		var comunicacao = modulo(atendimento, 2, "Comunicação clara", "Linguagem simples nas respostas ao cidadão.");
		aula(comunicacao, 1, "Linguagem simples", "Como escrever de forma direta e acessível.", 20);
		aula(comunicacao, 2, "Escuta ativa", "Entender a demanda antes de responder.", 25);
		var especificos = modulo(atendimento, 3, "Atendimento a públicos específicos",
				"Atendimento a pessoas com deficiência, idosos e estrangeiros.");
		aula(especificos, 1, "Atendimento a pessoas com deficiência", "Acessibilidade e Libras.", 25);
		aula(especificos, 2, "Atendimento a idosos", "Prioridade e comunicação adequada.", 20);
		aula(especificos, 3, "Atendimento a estrangeiros", "Orientação a quem não domina o idioma.", 20);
		aula(especificos, 4, "Situações de conflito", "Como conduzir atendimentos difíceis.", 25);

		arquivo(principios, "Guia de atendimento ao cidadão", "Guia completo de atendimento.", "guia-de-atendimento.pdf",
				"application/pdf");
		arquivo(principios, "Slides da aula 1.2", "Slides usados na aula.", "slides-aula-1-2.ppt",
				"application/vnd.ms-powerpoint");
		link(principios, "Portal da Transparência do Recife", "Dados abertos da Prefeitura.",
				TipoMaterial.LINK_EXTERNO, "https://transparencia.recife.pe.gov.br");
		arquivo(principios, "Lista de verificação do atendimento", "Checklist para o dia a dia.",
				"lista-de-verificacao.doc", "application/msword");

		provas.incluir(new Prova(Optional.empty(), atendimento, 70, List.of(
				new Questao("Qual princípio da administração pública exige tratamento igual a todos os cidadãos?",
						List.of(new Alternativa("Publicidade", false), new Alternativa("Impessoalidade", true),
								new Alternativa("Eficiência", false), new Alternativa("Moralidade", false))),
				new Questao("Qual canal permite o registro formal de reclamações do cidadão?",
						List.of(new Alternativa("Ouvidoria", true), new Alternativa("Mural de avisos", false),
								new Alternativa("Intranet", false), new Alternativa("Protocolo interno", false))))));

		// O servidor de demonstração se matricula para que a discussão da aula tenha um participante válido (RN1).
		matriculas.incluir(MatriculaCurso.nova(new UsuarioIdentificador(SERVIDOR), atendimento));
		var duvida = comentario(principios, SERVIDOR, Optional.empty(),
				"Professor, na seção de atendimento a pessoas com deficiência, a Libras é obrigatória em todos os setores ou só nos de atendimento direto?",
				180);
		comentario(principios, PROFESSOR, Optional.of(duvida),
				"Boa pergunta. Apenas nos setores com atendimento direto ao público, mas recomendamos que toda a equipe conheça o básico. Veja o material complementar da aula.",
				60);
		comentario(principios, SERVIDOR, Optional.empty(),
				"Existe certificado ao final do curso? Preciso comprovar a carga horária na minha secretaria.", 30);

		var processos = curso("Gestão de Processos",
				"Mapeamento, melhoria e acompanhamento de processos nas secretarias.", SituacaoCurso.PUBLICADO);
		var mapeamento = modulo(processos, 1, "Mapeamento de processos", "Como desenhar e documentar um processo.");
		aula(mapeamento, 1, "O que é um processo", "Entradas, saídas e responsáveis.", 15);
		aula(mapeamento, 2, "Fluxogramas", "Representação gráfica do fluxo de trabalho.", 20);

		var licitacoes = curso("Licitações e Contratos",
				"Fundamentos da Lei 14.133/2021 aplicados à rotina das secretarias municipais.", SituacaoCurso.RASCUNHO);
		var fundamentosLicitacao = modulo(licitacoes, 1, "Fundamentos das licitações",
				"Princípios e modalidades da Lei 14.133/2021.");
		aula(fundamentosLicitacao, 1, "Visão geral da Lei 14.133/2021", "Estrutura e princípios da lei.", 20);
		var preparatoria = modulo(licitacoes, 2, "Fase preparatória", "Planejamento da contratação.");
		aula(preparatoria, 1, "Estudo técnico preliminar", "Como justificar a necessidade.", 25);
		var fiscalizacao = modulo(licitacoes, 3, "Contratos e fiscalização", "Gestão e fiscalização contratual.");
		aula(fiscalizacao, 1, "Fiscal de contrato", "Atribuições e responsabilidades.", 20);

		var redacao = curso("Redação Oficial (2024)", "Padrões do Manual de Redação da Presidência da República.",
				SituacaoCurso.PUBLICADO);
		var modeloOficial = modulo(redacao, 1, "Padrão oficial", "Estrutura dos documentos oficiais.");
		aula(modeloOficial, 1, "Ofício e memorando", "Diferenças e quando usar cada um.", 20);
		// O curso é arquivado como o domínio faz quando há histórico de matrículas (F01-RN04).
		matriculas.incluir(MatriculaCurso.nova(new UsuarioIdentificador("servidor-historico"), redacao));
		cursos.alterar(cursos.buscarPorIdentificador(redacao).arquivar());
	}

	private CursoIdentificador curso(String titulo, String descricao, SituacaoCurso situacao) {
		return cursos.incluir(new Curso(Optional.empty(), titulo, descricao, situacao,
				new ProfessorIdentificador(PROFESSOR))).getIdentificador().orElseThrow();
	}

	private cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador modulo(CursoIdentificador curso, int posicao,
			String titulo, String descricao) {
		return modulos.incluir(new Modulo(Optional.empty(), curso, titulo, descricao, posicao)).getIdentificador()
				.orElseThrow();
	}

	private cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador aula(
			cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador modulo, int posicao, String titulo,
			String descricao, int minutos) {
		return aulas.incluir(new Aula(Optional.empty(), modulo, titulo, descricao, minutos,
				"https://video.recife.pe.gov.br/atendimento/" + slug(titulo), posicao, SituacaoAula.ATIVA))
				.getIdentificador().orElseThrow();
	}

	private void arquivo(cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador aula, String titulo,
			String descricao, String nome, String tipoMidia) {
		var conteudo = ("Conteúdo de demonstração de " + nome).getBytes(StandardCharsets.UTF_8);
		var referencia = arquivos.armazenar(new ArquivoMaterialConteudo(nome, tipoMidia, conteudo));
		materiais.incluir(new Material(Optional.empty(), aula, titulo, descricao, TipoMaterial.ARQUIVO, referencia));
	}

	private void link(cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador aula, String titulo, String descricao,
			TipoMaterial tipo, String url) {
		materiais.incluir(new Material(Optional.empty(), aula, titulo, descricao, tipo, url));
	}

	private ComentarioIdentificador comentario(cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador aula,
			String autor, Optional<ComentarioIdentificador> pai, String conteudo, int minutosAtras) {
		return comentarios.incluir(new Comentario(Optional.empty(), aula, new UsuarioIdentificador(autor), pai, conteudo,
				false, Optional.of(Instant.now().minusSeconds(minutosAtras * 60L)))).getIdentificador().orElseThrow();
	}

	private static String slug(String titulo) {
		return java.text.Normalizer.normalize(titulo, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "")
				.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
	}
}

	package cesar.edu.cesaredu.ui.backend.demonstracao;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import cesar.edu.cesaredu.dominio.cesaredu.aula.Aula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.spi.IAulaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.spi.IAvaliacaoCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.spi.IAvisoRepositorio;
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
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.spi.IModuloRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAula;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.spi.IProgressoAulaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Alternativa;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Questao;
import cesar.edu.cesaredu.dominio.cesaredu.prova.spi.IProvaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

/**
 * Cria cursos de demonstração na trilha `atendimento` (AMANDA-UI), para que `professor-atendimento` e
 * `servidor-atendimento` não entrem em telas vazias: dois cursos publicados com módulos, aulas, material e prova, a
 * matrícula do servidor com parte das aulas concluídas, uma avaliação, uma dúvida respondida na aula e um aviso do
 * gestor.
 *
 * <p>Complementa `ServidoresDemonstracaoInicializador`, que cria só as contas e as trilhas. Roda quando a aplicação já
 * está pronta (depois de todos os `ApplicationRunner`) para que a trilha já exista, e só quando o professor da trilha
 * ainda não tem cursos, então reiniciar a aplicação não duplica nada. A chave
 * `cesaredu.demonstracao.trilha-atendimento.ativa` a desliga.
 */
@Component
public final class TrilhaAtendimentoCursosDemonstracaoInicializador {
	static final String TRILHA = "atendimento";
	static final String PROFESSOR = "professor-atendimento";
	static final String SERVIDOR = "servidor-atendimento";
	static final String GESTOR = "gestor-atendimento";

	private final boolean ativa;
	private final JdbcTemplate jdbc;
	private final TransactionTemplate transacao;
	private final ICursoRepositorio cursos;
	private final IModuloRepositorio modulos;
	private final IAulaRepositorio aulas;
	private final IMaterialRepositorio materiais;
	private final IProvaRepositorio provas;
	private final IComentarioRepositorio comentarios;
	private final IMatriculaCursoRepositorio matriculas;
	private final IProgressoAulaRepositorio progressos;
	private final IAvaliacaoCursoRepositorio avaliacoes;
	private final IAvisoRepositorio avisos;

	public TrilhaAtendimentoCursosDemonstracaoInicializador(
			@Value("${cesaredu.demonstracao.trilha-atendimento.ativa:false}") boolean ativa, JdbcTemplate jdbc,
			TransactionTemplate transacao, ICursoRepositorio cursos, IModuloRepositorio modulos,
			IAulaRepositorio aulas, IMaterialRepositorio materiais, IProvaRepositorio provas,
			IComentarioRepositorio comentarios, IMatriculaCursoRepositorio matriculas,
			IProgressoAulaRepositorio progressos, IAvaliacaoCursoRepositorio avaliacoes, IAvisoRepositorio avisos) {
		this.ativa = ativa;
		this.jdbc = Objects.requireNonNull(jdbc);
		this.transacao = Objects.requireNonNull(transacao);
		this.cursos = Objects.requireNonNull(cursos);
		this.modulos = Objects.requireNonNull(modulos);
		this.aulas = Objects.requireNonNull(aulas);
		this.materiais = Objects.requireNonNull(materiais);
		this.provas = Objects.requireNonNull(provas);
		this.comentarios = Objects.requireNonNull(comentarios);
		this.matriculas = Objects.requireNonNull(matriculas);
		this.progressos = Objects.requireNonNull(progressos);
		this.avaliacoes = Objects.requireNonNull(avaliacoes);
		this.avisos = Objects.requireNonNull(avisos);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void aoFicarPronta() {
		if (ativa && trilhaExiste() && !professorPossuiCursos()) {
			transacao.executeWithoutResult(status -> criar());
		}
	}

	private boolean trilhaExiste() {
		return !identificadoresDaTrilha().isEmpty();
	}

	private List<String> identificadoresDaTrilha() {
		return jdbc.query("select TDA_ID from TDA_TRILHA_APRENDIZAGEM where TDA_NOME = ?",
				(resultado, linha) -> String.valueOf(resultado.getObject(1)), TRILHA);
	}

	private boolean professorPossuiCursos() {
		var total = jdbc.queryForObject("select count(*) from CUR_CURSO where CUR_PROFESSOR = ?", Integer.class,
				PROFESSOR);
		return total != null && total > 0;
	}

	private void criar() {
		var humanizado = curso("Atendimento Humanizado",
				"Como acolher, orientar e resolver a demanda do cidadão com empatia e clareza.");
		var acolhimento = modulo(humanizado, 1, "Acolhimento", "Primeiro contato com o cidadão.");
		var aula1 = aula(acolhimento, 1, "Receber bem o cidadão", "Postura e linguagem na primeira abordagem.", 12);
		var aula2 = aula(acolhimento, 2, "Escuta atenta", "Entender a demanda antes de responder.", 15);
		var aula3 = aula(acolhimento, 3, "Registro do atendimento", "O que anotar e por quê.", 10);
		var resolucao = modulo(humanizado, 2, "Resolução de demandas", "Encaminhar e acompanhar solicitações.");
		aula(resolucao, 1, "Encaminhamento correto", "Para quem e como encaminhar.", 18);
		aula(resolucao, 2, "Retorno ao cidadão", "Comunicar prazos e resultados.", 14);

		materiais.incluir(new Material(Optional.empty(), aula1, "Carta de Serviços ao Cidadão",
				"Serviços e canais da Prefeitura.", TipoMaterial.LINK_EXTERNO, "https://transparencia.recife.pe.gov.br"));
		provas.incluir(new Prova(Optional.empty(), humanizado, 70, List.of(
				new Questao("O que fazer antes de responder a demanda do cidadão?",
						List.of(new Alternativa("Entender o pedido com escuta atenta", true),
								new Alternativa("Encaminhar para outro setor", false),
								new Alternativa("Pedir que volte outro dia", false))),
				new Questao("Por que registrar o atendimento?",
						List.of(new Alternativa("Para dar rastreabilidade e continuidade", true),
								new Alternativa("Só por formalidade", false))))));

		var comunicacao = curso("Comunicação no Serviço Público",
				"Linguagem simples e canais de comunicação com quem usa os serviços da Prefeitura.");
		var linguagem = modulo(comunicacao, 1, "Linguagem simples", "Escrever para ser entendido.");
		aula(linguagem, 1, "Por que simplificar", "Impacto da clareza no acesso a serviços.", 12);
		aula(linguagem, 2, "Reescrevendo um comunicado", "Exercício prático.", 20);

		// O servidor da trilha se matricula, conclui três das cinco aulas (60%) e avalia o primeiro curso.
		var matricula = matriculas.incluir(MatriculaCurso.nova(new UsuarioIdentificador(SERVIDOR), humanizado));
		var identificadorMatricula = matricula.getIdentificador().orElseThrow();
		var hoje = LocalDate.now();
		progressos.incluir(ProgressoAula.concluir(identificadorMatricula, aula1, hoje.minusDays(3)));
		progressos.incluir(ProgressoAula.concluir(identificadorMatricula, aula2, hoje.minusDays(2)));
		progressos.incluir(ProgressoAula.concluir(identificadorMatricula, aula3, hoje.minusDays(1)));
		matriculas.alterar(matricula.atualizarProgresso(3, 5));
		avaliacoes.incluir(AvaliacaoCurso.nova(identificadorMatricula, 5,
				"Conteúdo direto e fácil de aplicar no balcão de atendimento."));
		matriculas.incluir(MatriculaCurso.nova(new UsuarioIdentificador(SERVIDOR), comunicacao));

		var duvida = comentario(aula1, SERVIDOR, Optional.empty(),
				"Professor, existe um roteiro de fala para a primeira abordagem?", 120);
		comentario(aula1, PROFESSOR, Optional.of(duvida),
				"Sim, o material da aula traz um roteiro que pode ser adaptado ao seu setor.", 45);

		avisos.incluir(new Aviso(Optional.empty(), new TrilhaDeAprendizagemIdentificador(identificadoresDaTrilha().getFirst()),
				new UsuarioIdentificador(GESTOR),
				"Bem-vindos à trilha de Atendimento! O primeiro curso já está disponível; concluam o módulo de acolhimento até o fim do mês.",
				Optional.empty(), Optional.empty()).publicadoEm(Instant.now().minusSeconds(86400)));
	}

	private CursoIdentificador curso(String titulo, String descricao) {
		return cursos.incluir(new Curso(Optional.empty(), titulo, descricao, SituacaoCurso.PUBLICADO,
				new ProfessorIdentificador(PROFESSOR))).getIdentificador().orElseThrow();
	}

	private ModuloIdentificador modulo(CursoIdentificador curso, int posicao, String titulo, String descricao) {
		return modulos.incluir(new Modulo(Optional.empty(), curso, titulo, descricao, posicao)).getIdentificador()
				.orElseThrow();
	}

	private AulaIdentificador aula(ModuloIdentificador modulo, int posicao, String titulo, String descricao,
			int minutos) {
		return aulas.incluir(new Aula(Optional.empty(), modulo, titulo, descricao, minutos,
				"https://video.recife.pe.gov.br/atendimento/aula-" + posicao, posicao, SituacaoAula.ATIVA))
				.getIdentificador().orElseThrow();
	}

	private ComentarioIdentificador comentario(AulaIdentificador aula, String autor,
			Optional<ComentarioIdentificador> pai, String conteudo, int minutosAtras) {
		return comentarios.incluir(new Comentario(Optional.empty(), aula, new UsuarioIdentificador(autor), pai, conteudo,
				false, Optional.of(Instant.now().minusSeconds(minutosAtras * 60L)))).getIdentificador().orElseThrow();
	}
}

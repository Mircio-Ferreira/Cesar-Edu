package cesar.edu.cesaredu.dominio.cesaredu.matriculacurso;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.AvaliacaoCursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.spi.IAvaliacaoCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.RecalculadorDeMediaDoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.ResumoAvaliacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.ResumoAvaliacaoCursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.resumoavaliacaocurso.spi.IResumoAvaliacaoCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.spi.ICursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.evento.PublicadorDeEventos;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.LogEstudo;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.LogEstudoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.RegistradorDeLogDeEstudo;
import cesar.edu.cesaredu.dominio.cesaredu.logestudo.spi.ILogEstudoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAula;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAulaServico;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.RecalculadorDeProgresso;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.spi.IProgressoAulaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.spi.IMatriculaTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.professor.Professor;
import cesar.edu.cesaredu.dominio.cesaredu.professor.spi.IProfessorRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Estado compartilhado pelas step definitions do aluno (AMANDA-F2 e F3). O PicoContainer cria uma instância por
 * cenário e a injeta em cada classe de steps, de modo que as frases comuns ficam em uma única step definition.
 * Os repositórios são simulados com Mockito e guardam os dados em mapas em memória. Os observadores reais são
 * ligados ao publicador, para que os cenários testem o Observer de ponta a ponta.
 */
public class ContextoAluno {
	public static final LocalDate DATA_PADRAO = LocalDate.of(2026, 3, 10);
	public static final String PROFESSOR_PADRAO = "professor1";
	public static final String TRILHA_PADRAO = "Trilha padrão";

	/** Relógio cuja data os cenários escolhem. */
	public static final class RelogioDeTeste extends Clock {
		private LocalDate data = DATA_PADRAO;

		public void definir(LocalDate novaData) {
			this.data = novaData;
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zona) {
			return this;
		}

		@Override
		public Instant instant() {
			return data.atStartOfDay(ZoneOffset.UTC).toInstant();
		}
	}

	public final Map<String, Curso> cursos = new HashMap<>();
	public final Map<String, CursoIdentificador> cursoPorTitulo = new HashMap<>();
	public final Map<CursoIdentificador, List<AulaIdentificador>> aulasPorCurso = new HashMap<>();
	public final Map<String, MatriculaCurso> matriculas = new HashMap<>();
	public final Map<String, ProgressoAula> progressos = new HashMap<>();
	public final List<LogEstudo> logs = new ArrayList<>();
	public final Map<String, AvaliacaoCurso> avaliacoes = new HashMap<>();
	public final Map<String, ResumoAvaliacaoCurso> resumos = new HashMap<>();
	/** Trilha de cada professor. O professor padrão dos cursos pertence à trilha padrão. */
	public final Map<String, String> trilhaDoProfessor = new HashMap<>(Map.of(PROFESSOR_PADRAO, TRILHA_PADRAO));
	/** Matrículas ativas em trilhas, no formato `servidor|trilha`. Na trilha padrão todo servidor tem matrícula ativa. */
	public final Set<String> trilhasAtivas = new HashSet<>();

	public final RelogioDeTeste relogio = new RelogioDeTeste();
	public final MatriculaCursoServico matriculaServico;
	public final ProgressoAulaServico progressoServico;
	public final AvaliacaoCursoServico avaliacaoServico;
	public final IAvaliacaoCursoRepositorio avaliacaoRepositorio = mock(IAvaliacaoCursoRepositorio.class);
	public final IResumoAvaliacaoCursoRepositorio resumoRepositorio = mock(IResumoAvaliacaoCursoRepositorio.class);
	public final IMatriculaCursoRepositorio matriculaRepositorio = mock(IMatriculaCursoRepositorio.class);
	public final IProgressoAulaRepositorio progressoRepositorio = mock(IProgressoAulaRepositorio.class);
	public final ILogEstudoRepositorio logRepositorio = mock(ILogEstudoRepositorio.class);

	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final ICursoRepositorio cursoRepositorio = mock(ICursoRepositorio.class);
	private final IProfessorRepositorio professorRepositorio = mock(IProfessorRepositorio.class);
	private final IMatriculaTrilhaRepositorio matriculaTrilhaRepositorio = mock(IMatriculaTrilhaRepositorio.class);
	private int proximoCurso = 1;
	private int proximaMatricula = 1;
	private int proximoProgresso = 1;
	private int proximoLog = 1;
	private int proximaAvaliacao = 1;
	private int proximoResumo = 1;

	public String usuario = "";
	public CursoIdentificador cursoAtual = new CursoIdentificador("0");
	public RuntimeException excecao;

	public ContextoAluno() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuario);
		when(segurancaServico.possuiAutorizacao(any())).thenAnswer(chamada -> "SERVIDOR".equals(chamada.getArgument(0)));
		simularCursos();
		simularTrilhas();
		simularMatriculas();
		simularProgressos();
		simularLogs();
		simularAvaliacoes();

		var publicador = new PublicadorDeEventos(List.of(
				new RecalculadorDeProgresso(matriculaRepositorio, progressoRepositorio),
				new RegistradorDeLogDeEstudo(matriculaRepositorio, logRepositorio),
				new RecalculadorDeMediaDoCurso(avaliacaoRepositorio, resumoRepositorio)));
		matriculaServico = new MatriculaCursoServico(segurancaServico, matriculaRepositorio, cursoRepositorio,
				professorRepositorio, matriculaTrilhaRepositorio);
		progressoServico = new ProgressoAulaServico(segurancaServico, progressoRepositorio, matriculaRepositorio,
				publicador, relogio);
		avaliacaoServico = new AvaliacaoCursoServico(segurancaServico, avaliacaoRepositorio, matriculaRepositorio,
				publicador);
	}

	private void simularCursos() {
		when(cursoRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> cursos.containsKey(chamada.getArgument(0).toString()));
		when(cursoRepositorio.buscarPorIdentificador(any()))
				.thenAnswer(chamada -> cursos.get(chamada.getArgument(0).toString()));
	}

	private void simularTrilhas() {
		when(professorRepositorio.existePorUsuario(any(), any()))
				.thenAnswer(chamada -> trilhaDoProfessor.containsKey(chamada.getArgument(0).toString()));
		when(professorRepositorio.buscarPorUsuario(any())).thenAnswer(chamada -> {
			UsuarioIdentificador professor = chamada.getArgument(0);
			return new Professor(Optional.of(new ProfessorIdentificador(professor.toString())), professor,
					new TrilhaDeAprendizagemIdentificador(trilhaDoProfessor.get(professor.toString())));
		});
		when(matriculaTrilhaRepositorio.existeAtivaPorServidorETrilha(any(), any())).thenAnswer(chamada -> {
			var servidor = chamada.getArgument(0).toString();
			var trilha = chamada.getArgument(1).toString();
			return TRILHA_PADRAO.equals(trilha) || trilhasAtivas.contains(servidor + "|" + trilha);
		});
	}

	private void simularMatriculas() {
		when(matriculaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> matriculas.containsKey(chamada.getArgument(0).toString()));
		when(matriculaRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			MatriculaCursoIdentificador identificador = chamada.getArgument(0);
			var matricula = matriculas.get(identificador.toString());
			if (matricula == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(MatriculaCursoServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return matricula;
		});
		when(matriculaRepositorio.incluir(any())).thenAnswer(chamada -> {
			MatriculaCurso matricula = chamada.getArgument(0);
			return guardarMatricula(matricula);
		});
		org.mockito.Mockito.doAnswer(chamada -> {
			MatriculaCurso matricula = chamada.getArgument(0);
			matriculas.put(matricula.getIdentificador().orElseThrow().toString(), matricula);
			return null;
		}).when(matriculaRepositorio).alterar(any());
		when(matriculaRepositorio.existePorServidorECurso(any(), any())).thenAnswer(chamada -> buscarMatricula(
				chamada.getArgument(0), chamada.getArgument(1)) != null);
		when(matriculaRepositorio.buscarPorServidorECurso(any(), any())).thenAnswer(chamada -> {
			var matricula = buscarMatricula(chamada.getArgument(0), chamada.getArgument(1));
			if (matricula == null) {
				throw new AgregadoInexistenteExcecao("Matrícula inexistente");
			}
			return matricula;
		});
	}

	private void simularProgressos() {
		when(progressoRepositorio.incluir(any())).thenAnswer(chamada -> {
			ProgressoAula progresso = chamada.getArgument(0);
			return guardarProgresso(progresso);
		});
		when(progressoRepositorio.existeConcluida(any(), any())).thenAnswer(chamada -> progressos.values().stream()
				.anyMatch(p -> p.isConcluida() && p.getMatricula().equals(chamada.getArgument(0))
						&& p.getAula().equals(chamada.getArgument(1))));
		when(progressoRepositorio.contarConcluidas(any())).thenAnswer(chamada -> (int) progressos.values().stream()
				.filter(p -> p.isConcluida() && p.getMatricula().equals(chamada.getArgument(0))).count());
		when(progressoRepositorio.contarAulasDoCurso(any())).thenAnswer(
				chamada -> aulasPorCurso.getOrDefault(chamada.getArgument(0), List.of()).size());
		when(progressoRepositorio.aulaPertenceAoCurso(any(), any())).thenAnswer(chamada -> aulasPorCurso
				.getOrDefault(chamada.getArgument(1), List.of()).contains(chamada.getArgument(0)));
	}

	private void simularAvaliacoes() {
		when(avaliacaoRepositorio.incluir(any())).thenAnswer(chamada -> {
			AvaliacaoCurso avaliacao = chamada.getArgument(0);
			var identificador = new AvaliacaoCursoIdentificador(String.valueOf(proximaAvaliacao++));
			var incluida = new AvaliacaoCurso(Optional.of(identificador), avaliacao.getMatricula(), avaliacao.getNota(),
					avaliacao.getComentario());
			avaliacoes.put(identificador.toString(), incluida);
			return incluida;
		});
		org.mockito.Mockito.doAnswer(chamada -> {
			AvaliacaoCurso avaliacao = chamada.getArgument(0);
			avaliacoes.put(avaliacao.getIdentificador().orElseThrow().toString(), avaliacao);
			return null;
		}).when(avaliacaoRepositorio).alterar(any());
		when(avaliacaoRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> avaliacoes.containsKey(chamada.getArgument(0).toString()));
		when(avaliacaoRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			var avaliacao = avaliacoes.get(chamada.getArgument(0).toString());
			if (avaliacao == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(AvaliacaoCursoServico.IDENTIFICADOR_INEXISTENTE_MODELO, chamada.getArgument(0)));
			}
			return avaliacao;
		});
		when(avaliacaoRepositorio.existePorMatricula(any())).thenAnswer(
				chamada -> avaliacoes.values().stream().anyMatch(a -> a.getMatricula().equals(chamada.getArgument(0))));
		when(avaliacaoRepositorio.buscarPorMatricula(any())).thenAnswer(chamada -> avaliacoes.values().stream()
				.filter(a -> a.getMatricula().equals(chamada.getArgument(0))).findFirst()
				.orElseThrow(() -> new AgregadoInexistenteExcecao("Matrícula sem avaliação")));
		when(avaliacaoRepositorio.somarNotasDoCurso(any())).thenAnswer(chamada -> avaliacoesDoCurso(chamada.getArgument(0))
				.stream().mapToInt(AvaliacaoCurso::getNota).sum());
		when(avaliacaoRepositorio.contarDoCurso(any()))
				.thenAnswer(chamada -> avaliacoesDoCurso(chamada.getArgument(0)).size());

		when(resumoRepositorio.incluir(any())).thenAnswer(chamada -> {
			ResumoAvaliacaoCurso resumo = chamada.getArgument(0);
			var identificador = new ResumoAvaliacaoCursoIdentificador(String.valueOf(proximoResumo++));
			var incluido = new ResumoAvaliacaoCurso(Optional.of(identificador), resumo.getCurso(), resumo.getMedia(),
					resumo.getTotal());
			resumos.put(resumo.getCurso().toString(), incluido);
			return incluido;
		});
		org.mockito.Mockito.doAnswer(chamada -> {
			ResumoAvaliacaoCurso resumo = chamada.getArgument(0);
			resumos.put(resumo.getCurso().toString(), resumo);
			return null;
		}).when(resumoRepositorio).alterar(any());
		when(resumoRepositorio.existePorCurso(any()))
				.thenAnswer(chamada -> resumos.containsKey(chamada.getArgument(0).toString()));
		when(resumoRepositorio.buscarPorCurso(any())).thenAnswer(chamada -> {
			var resumo = resumos.get(chamada.getArgument(0).toString());
			if (resumo == null) {
				throw new AgregadoInexistenteExcecao("Curso sem resumo de avaliações");
			}
			return resumo;
		});
	}

	private List<AvaliacaoCurso> avaliacoesDoCurso(CursoIdentificador curso) {
		return avaliacoes.values().stream()
				.filter(a -> matriculas.get(a.getMatricula().toString()).getCurso().equals(curso)).toList();
	}

	private void simularLogs() {
		when(logRepositorio.incluir(any())).thenAnswer(chamada -> {
			LogEstudo log = chamada.getArgument(0);
			var incluido = new LogEstudo(Optional.of(new LogEstudoIdentificador(String.valueOf(proximoLog++))),
					log.getServidor(), log.getData());
			logs.add(incluido);
			return incluido;
		});
		when(logRepositorio.existePorServidorEData(any(), any())).thenAnswer(chamada -> logs.stream()
				.anyMatch(l -> l.getServidor().equals(chamada.getArgument(0)) && l.getData().equals(chamada.getArgument(1))));
		when(logRepositorio.listarDatas(any())).thenAnswer(chamada -> logs.stream()
				.filter(l -> l.getServidor().equals(chamada.getArgument(0))).map(LogEstudo::getData).toList());
	}

	private MatriculaCurso buscarMatricula(UsuarioIdentificador servidor, CursoIdentificador curso) {
		return matriculas.values().stream()
				.filter(m -> m.getServidor().equals(servidor) && m.getCurso().equals(curso)).findFirst().orElse(null);
	}

	private MatriculaCurso guardarMatricula(MatriculaCurso matricula) {
		var identificador = new MatriculaCursoIdentificador(String.valueOf(proximaMatricula++));
		var guardada = new MatriculaCurso(Optional.of(identificador), matricula.getServidor(), matricula.getCurso(),
				matricula.getSituacao(), matricula.getPercentualConclusao());
		matriculas.put(identificador.toString(), guardada);
		return guardada;
	}

	private ProgressoAula guardarProgresso(ProgressoAula progresso) {
		var identificador = new ProgressoAulaIdentificador(String.valueOf(proximoProgresso++));
		var guardado = new ProgressoAula(Optional.of(identificador), progresso.getMatricula(), progresso.getAula(),
				progresso.isConcluida(), progresso.getDataConclusao().orElse(null));
		progressos.put(identificador.toString(), guardado);
		return guardado;
	}

	// ----- apoio aos steps -----

	/** A avaliação do servidor para o curso, ou `null` se ele ainda não avaliou. */
	public AvaliacaoCurso avaliacaoDe(String servidor, CursoIdentificador curso) {
		var matricula = matriculaDe(servidor, curso);
		if (matricula == null) {
			return null;
		}
		return avaliacoes.values().stream().filter(a -> a.getMatricula().equals(matricula.getIdentificador().orElseThrow()))
				.findFirst().orElse(null);
	}

	public UsuarioIdentificador usuarioAtual() {
		return new UsuarioIdentificador(usuario);
	}

	public CursoIdentificador cadastrarCurso(String titulo, SituacaoCurso situacao, int totalAulas) {
		return cadastrarCurso(titulo, situacao, totalAulas, PROFESSOR_PADRAO);
	}

	public CursoIdentificador cadastrarCurso(String titulo, SituacaoCurso situacao, int totalAulas,
			String professor) {
		var identificador = new CursoIdentificador(String.valueOf(proximoCurso++));
		cursos.put(identificador.toString(), new Curso(Optional.of(identificador), titulo, "Descrição de " + titulo,
				situacao, new ProfessorIdentificador(professor)));
		cursoPorTitulo.put(titulo, identificador);
		var aulas = new ArrayList<AulaIdentificador>();
		for (var numero = 1; numero <= totalAulas; numero++) {
			aulas.add(new AulaIdentificador(identificador + "-" + numero));
		}
		aulasPorCurso.put(identificador, aulas);
		return identificador;
	}

	/** Seleciona o curso pelo título e o torna o curso atual dos cenários. */
	public CursoIdentificador curso(String titulo) {
		var curso = cursoPorTitulo.get(titulo);
		if (curso == null) {
			throw new IllegalStateException("Curso não cadastrado no cenário: " + titulo);
		}
		cursoAtual = curso;
		return curso;
	}

	public AulaIdentificador aula(CursoIdentificador curso, int numero) {
		return aulasPorCurso.get(curso).get(numero - 1);
	}

	/** Cria a matrícula diretamente no repositório, sem passar pelo serviço. */
	public MatriculaCurso criarMatricula(String servidor, CursoIdentificador curso, SituacaoMatricula situacao,
			int percentual) {
		return guardarMatricula(new MatriculaCurso(Optional.empty(), new UsuarioIdentificador(servidor), curso,
				situacao, percentual));
	}

	public MatriculaCurso matriculaDe(String servidor, CursoIdentificador curso) {
		return buscarMatricula(new UsuarioIdentificador(servidor), curso);
	}

	/** Marca a aula como concluída diretamente no repositório, sem passar pelo serviço. */
	public void concluirDireto(MatriculaCurso matricula, AulaIdentificador aula) {
		guardarProgresso(ProgressoAula.concluir(matricula.getIdentificador().orElseThrow(), aula, DATA_PADRAO));
	}

	/** Executa a operação guardando a exceção lançada, para o passo de verificação. */
	public void tentar(Runnable operacao) {
		excecao = null;
		try {
			operacao.run();
		} catch (RuntimeException e) {
			excecao = e;
		}
	}
}

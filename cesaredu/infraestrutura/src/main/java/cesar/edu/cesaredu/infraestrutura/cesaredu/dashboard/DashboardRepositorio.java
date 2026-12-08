package cesar.edu.cesaredu.infraestrutura.cesaredu.dashboard;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardAuditoria;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao.ComparativoTrilha;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao.Indicadores;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao.OpcaoCurso;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao.OpcaoTrilha;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao.ResumoCurso;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao.ResumoServidor;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao.SerieMensal;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao.SolicitacaoPendente;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardSalvarVisualizacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardVisualizacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.spi.IDashboardAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SituacaoSolicitacaoAcessoTrilha;
import jakarta.persistence.EntityManager;

@Component
public class DashboardRepositorio implements IDashboardAplicacaoRepositorio {
	private static final int DIAS_PARA_ESTAGNACAO = 15;
	private static final ZoneId FUSO_HORARIO = ZoneId.of("America/Recife");

	private final EntityManager entityManager;
	private final DashboardConfiguracaoJpaRepositorio configuracoes;
	private final DashboardLogConsultaJpaRepositorio logs;
	public DashboardRepositorio(EntityManager entityManager, DashboardConfiguracaoJpaRepositorio configuracoes,
			DashboardLogConsultaJpaRepositorio logs) {
		this.entityManager = Objects.requireNonNull(entityManager);
		this.configuracoes = Objects.requireNonNull(configuracoes);
		this.logs = Objects.requireNonNull(logs);
	}

	@Override
	@Transactional
	public DashboardProjecao consultar(String gestor, DashboardConsulta consulta) {
		long inicio = System.nanoTime();
		var gestorId = Long.valueOf(gestor);
		var trilhas = consultarTrilhas(gestorId);
		var trilhaSelecionada = consulta.trilha();
		var cursos = consultarCursos(gestorId);

		var membros = consultarMembros(gestorId);
		var matriculas = consultarMatriculas(gestorId);
		var conclusoes = consultarConclusoes(gestorId);
		var tentativas = consultarTentativas(gestorId);
		var avaliacoes = consultarAvaliacoes(gestorId);
		var pedidos = consultarSolicitacoes(gestorId);

		var dataInicio = dataInicio(consulta.periodo());
		var matriculasSelecionadas = matriculas.stream()
				.filter(matricula -> correspondeTrilha(matricula.trilhaId(), trilhaSelecionada))
				.filter(matricula -> correspondeCurso(matricula.cursoId(), consulta.curso()))
				.filter(matricula -> dataInicio == null || !matricula.dataMatricula().atZone(FUSO_HORARIO)
						.toLocalDate().isBefore(dataInicio))
				.filter(matricula -> correspondeStatus(matricula, consulta.status()))
				.toList();
		var matriculasHistoricas = matriculas.stream()
				.filter(matricula -> correspondeTrilha(matricula.trilhaId(), trilhaSelecionada))
				.filter(matricula -> correspondeCurso(matricula.cursoId(), consulta.curso()))
				.toList();
		var conclusoesHistoricas = conclusoes.stream()
				.filter(conclusao -> correspondeTrilha(conclusao.trilhaId(), trilhaSelecionada))
				.filter(conclusao -> correspondeCurso(conclusao.cursoId(), consulta.curso()))
				.toList();
		var conclusoesSelecionadas = conclusoes.stream()
				.filter(conclusao -> correspondeTrilha(conclusao.trilhaId(), trilhaSelecionada))
				.filter(conclusao -> correspondeCurso(conclusao.cursoId(), consulta.curso()))
				.filter(conclusao -> dataInicio == null || !conclusao.data().isBefore(dataInicio))
				.toList();
		var tentativasSelecionadas = tentativas.stream()
				.filter(tentativa -> correspondeTrilha(tentativa.trilhaId(), trilhaSelecionada))
				.filter(tentativa -> correspondeCurso(tentativa.cursoId(), consulta.curso()))
				.filter(tentativa -> dataInicio == null || tentativa.instante() != null
						&& !tentativa.instante().atZone(FUSO_HORARIO).toLocalDate().isBefore(dataInicio))
				.toList();
		var avaliacoesSelecionadas = avaliacoes.stream()
				.filter(avaliacao -> correspondeTrilha(avaliacao.trilhaId(), trilhaSelecionada))
				.filter(avaliacao -> correspondeCurso(avaliacao.cursoId(), consulta.curso()))
				.filter(avaliacao -> dataInicio == null || avaliacao.atualizadoEm() != null
						&& !avaliacao.atualizadoEm().atZone(FUSO_HORARIO).toLocalDate().isBefore(dataInicio))
				.toList();
		var matriculasPorServidor = agruparMatriculas(matriculasSelecionadas);
		var tentativasPorServidorECurso = agruparTentativas(tentativasSelecionadas);
		var tentativasFinais = agruparTentativasFinaisPorServidor(tentativasFinais(tentativasPorServidorECurso));
		var ultimoAcessoPorServidor = new HashMap<String, LocalDate>();
		membros.forEach(membro -> {
			if (membro.ultimoAcesso() != null) {
				ultimoAcessoPorServidor.merge(membro.identificador(), membro.ultimoAcesso(),
						(dataAtual, dataNova) -> dataNova.isAfter(dataAtual) ? dataNova : dataAtual);
			}
		});

		var servidores = construirServidores(membros, matriculasPorServidor, tentativasFinais,
				ultimoAcessoPorServidor, trilhaSelecionada, consulta.status());
		var resumoCursos = construirResumoCursos(matriculasSelecionadas, tentativasSelecionadas);
		var notasFinais = tentativasFinais(tentativasPorServidorECurso).stream().map(Tentativa::nota).toList();
		var matriculasComparativas = matriculas.stream()
				.filter(matricula -> correspondeCurso(matricula.cursoId(), consulta.curso()))
				.filter(matricula -> dataInicio == null || !matricula.dataMatricula().atZone(FUSO_HORARIO)
						.toLocalDate().isBefore(dataInicio))
				.filter(matricula -> correspondeStatus(matricula, consulta.status()))
				.toList();
		var servidoresComparativos = matriculasComparativas.stream().map(Matricula::servidorId)
				.collect(Collectors.toSet());
		var tentativasComparativas = tentativas.stream()
				.filter(tentativa -> correspondeCurso(tentativa.cursoId(), consulta.curso()))
				.filter(tentativa -> servidoresComparativos.contains(tentativa.servidorId()))
				.filter(tentativa -> dataInicio == null || tentativa.instante() != null
						&& !tentativa.instante().atZone(FUSO_HORARIO).toLocalDate().isBefore(dataInicio))
				.toList();
		var avaliacoesComparativas = avaliacoes.stream()
				.filter(avaliacao -> correspondeCurso(avaliacao.cursoId(), consulta.curso()))
				.filter(avaliacao -> servidoresComparativos.contains(avaliacao.servidorId()))
				.filter(avaliacao -> dataInicio == null || avaliacao.atualizadoEm() != null
						&& !avaliacao.atualizadoEm().atZone(FUSO_HORARIO).toLocalDate().isBefore(dataInicio))
				.toList();
		var comparativos = construirComparativos(trilhas, matriculasComparativas, tentativasComparativas,
				avaliacoesComparativas);
		var solicitacoes = pedidos.stream()
				.filter(pedido -> correspondeTrilha(pedido.trilhaId(), trilhaSelecionada))
				.map(pedido -> new SolicitacaoPendente(pedido.identificador(), pedido.servidor(), pedido.trilha(),
						pedido.justificativa()))
				.toList();

		var hoje = LocalDate.now(FUSO_HORARIO);
		var inicioMes = YearMonth.from(hoje);
		var horasMes = conclusoesSelecionadas.stream()
				.filter(conclusao -> YearMonth.from(conclusao.data()).equals(inicioMes))
				.mapToInt(Conclusao::duracaoMinutos).sum() / 60;
		var metaHoras = configuracoes.findFirstByGestorOrderByAtualizadoEmDesc(gestorId)
				.map(DashboardConfiguracaoJpa::getMetaHorasMensais).orElse(0);
		var matriculasConcluidas = matriculasSelecionadas.stream()
				.filter(Matricula::concluida).count();
		var aprovadasNaPrimeira = tentativasSelecionadas.stream().filter(tentativa -> tentativa.numero() == 1
				&& tentativa.nota() >= tentativa.notaCorte()).count();
		var primeirasTentativas = tentativasSelecionadas.stream().filter(tentativa -> tentativa.numero() == 1).count();
		var evasoes = matriculasSelecionadas.stream()
				.filter(matricula -> matricula.situacao().equals("ATIVA"))
				.filter(matricula -> {
					var ultimoAcesso = ultimoAcessoPorServidor.get(matricula.servidorId());
					return ultimoAcesso == null || ultimoAcesso.isBefore(hoje.minusDays(DIAS_PARA_ESTAGNACAO));
				}).count();
		var serie = construirSerie(matriculasHistoricas, conclusoesHistoricas, hoje);
		var resposta = new DashboardProjecao(
				trilhas,
				cursos.stream().filter(curso -> correspondeTrilha(trilhaId(curso), trilhaSelecionada)).toList(),
				new Indicadores(servidores.size(), percentual(matriculasConcluidas, matriculasSelecionadas.size()),
						percentual(aprovadasNaPrimeira, primeirasTentativas),
						percentual(evasoes, matriculasSelecionadas.size())),
				horasMes, metaHoras, serie, resumoCursos, notasFinais, servidores, solicitacoes, comparativos,
				visualizacoes(gestor));
		gravarAuditoria(gestor, serializar(consulta), milissegundos(inicio));
		return resposta;
	}

	@Override
	@Transactional(readOnly = true)
	public List<DashboardVisualizacao> visualizacoes(String gestor) {
		return configuracoes.findAllByGestorOrderByNome(Long.valueOf(gestor)).stream().map(this::paraVisualizacao)
				.toList();
	}

	@Override
	@Transactional
	public DashboardVisualizacao salvar(String gestor, DashboardSalvarVisualizacao visualizacao) {
		var gestorId = Long.valueOf(gestor);
		var existente = configuracoes.findByGestorAndNome(gestorId, visualizacao.nome());
		var entidade = existente
				.map(configuracao -> new DashboardConfiguracaoJpa(configuracao.getIdentificador(), gestorId,
						visualizacao.nome(), visualizacao.filtros().trilha(), visualizacao.filtros().curso(),
						visualizacao.filtros().periodo(), visualizacao.filtros().status(), visualizacao.layout(),
						visualizacao.metaHorasMensais(), Instant.now()))
				.orElseGet(() -> new DashboardConfiguracaoJpa(null, gestorId, visualizacao.nome(),
						visualizacao.filtros().trilha(), visualizacao.filtros().curso(),
						visualizacao.filtros().periodo(), visualizacao.filtros().status(), visualizacao.layout(),
						visualizacao.metaHorasMensais(), Instant.now()));
		var salva = configuracoes.save(entidade);
		gravarAuditoria(gestorId, "acao=salvar_visualizacao&nome=" + codificar(visualizacao.nome()) + "&"
				+ serializar(visualizacao.filtros()) + "&metaHorasMensais=" + visualizacao.metaHorasMensais(), 0);
		return paraVisualizacao(salva);
	}

	@Override
	@Transactional(readOnly = true)
	public List<DashboardAuditoria> auditoria(String gestor) {
		return logs.findTop100ByGestorOrderByInstanteDesc(Long.valueOf(gestor)).stream()
				.map(log -> new DashboardAuditoria(log.getInstante(), log.getParametros(),
						log.getTempoRespostaMilissegundos()))
				.toList();
	}

	private List<OpcaoTrilha> consultarTrilhas(Long gestor) {
		return linhas("""
				select t.TDA_ID, t.TDA_NOME
				  from TDA_TRILHA_APRENDIZAGEM t
				 where t.USU_ID = :gestor
				 order by t.TDA_NOME
				""", gestor).stream().map(linha -> new OpcaoTrilha(texto(linha[0]), texto(linha[1]))).toList();
	}

	private List<OpcaoCurso> consultarCursos(Long gestor) {
		return linhas("""
				select c.CUR_ID, c.CUR_TITULO, t.TDA_ID, t.TDA_NOME
				  from TDA_TRILHA_APRENDIZAGEM t
				  join VPT_VINCULO_PROFESSOR_TRILHA v on v.TDA_ID = t.TDA_ID
				  join CUR_CURSO c on c.CUR_PROFESSOR = cast(v.USU_ID as varchar)
				 where t.USU_ID = :gestor
				 order by c.CUR_TITULO
				""", gestor).stream()
				.map(linha -> new OpcaoCurso(texto(linha[0]), texto(linha[1]), texto(linha[2]), texto(linha[3])))
				.toList();
	}

	private List<Membro> consultarMembros(Long gestor) {
		return linhas("""
				select u.USU_ID, u.USU_NOME, t.TDA_ID, t.TDA_NOME, max(l.LES_DATA)
				  from MTR_MATRICULA_TRILHA m
				  join USU_USUARIO u on u.USU_ID = m.USU_ID
				  join TDA_TRILHA_APRENDIZAGEM t on t.TDA_ID = m.TDA_ID
				  left join LES_LOG_ESTUDO l on l.LES_SERVIDOR = cast(u.USU_ID as varchar)
				 where t.USU_ID = :gestor
				   and m.MTR_ATIVA = true
				   and u.USU_ATIVO = true
				   and u.USU_PERFIL = :perfil
				 group by u.USU_ID, u.USU_NOME, t.TDA_ID, t.TDA_NOME
				 order by u.USU_NOME
				""", Map.of("gestor", gestor, "perfil", Autorizacao.SERVIDOR.name())).stream()
				.map(linha -> new Membro(texto(linha[0]), texto(linha[1]), texto(linha[2]), texto(linha[3]),
						data(linha[4])))
				.toList();
	}

	private List<Matricula> consultarMatriculas(Long gestor) {
		return linhas("""
				select m.MTC_ID, m.MTC_SERVIDOR, m.MTC_SITUACAO, m.MTC_PERCENTUAL_CONCLUSAO,
				       c.CUR_ID, c.CUR_TITULO, t.TDA_ID, t.TDA_NOME, m.MTC_DATA_MATRICULA
				  from MTC_MATRICULA_CURSO m
				  join CUR_CURSO c on c.CUR_ID = m.CUR_ID
				  join VPT_VINCULO_PROFESSOR_TRILHA v on c.CUR_PROFESSOR = cast(v.USU_ID as varchar)
				  join TDA_TRILHA_APRENDIZAGEM t on t.TDA_ID = v.TDA_ID
				 where t.USU_ID = :gestor
				""", gestor).stream()
				.map(linha -> new Matricula(texto(linha[0]), texto(linha[1]), texto(linha[2]),
						numero(linha[3]), texto(linha[4]), texto(linha[5]), texto(linha[6]), texto(linha[7]),
						Objects.requireNonNull(instante(linha[8]))))
				.toList();
	}

	private List<Conclusao> consultarConclusoes(Long gestor) {
		return linhas("""
				select m.MTC_SERVIDOR, c.CUR_ID, t.TDA_ID, p.PRA_DATA_CONCLUSAO, a.AUL_DURACAO_MINUTOS
				  from PRA_PROGRESSO_AULA p
				  join MTC_MATRICULA_CURSO m on m.MTC_ID = p.MTC_ID
				  join AUL_AULA a on a.AUL_ID = p.AUL_ID
				  join MOD_MODULO mo on mo.MOD_ID = a.MOD_ID
				  join CUR_CURSO c on c.CUR_ID = mo.CUR_ID
				  join VPT_VINCULO_PROFESSOR_TRILHA v on c.CUR_PROFESSOR = cast(v.USU_ID as varchar)
				  join TDA_TRILHA_APRENDIZAGEM t on t.TDA_ID = v.TDA_ID
				 where t.USU_ID = :gestor
				   and p.PRA_CONCLUIDA = true
				   and p.PRA_DATA_CONCLUSAO is not null
				""", gestor).stream()
				.map(linha -> new Conclusao(texto(linha[0]), texto(linha[1]), texto(linha[2]),
						Objects.requireNonNull(data(linha[3])),
						numero(linha[4])))
				.toList();
	}

	private List<Tentativa> consultarTentativas(Long gestor) {
		return linhas("""
				select m.MTC_SERVIDOR, c.CUR_ID, c.CUR_TITULO, t.TDA_ID, x.TEN_NUMERO, x.TEN_NOTA,
				       x.TEN_NOTA_CORTE_APLICADA, x.TEN_ENVIADA_EM
				  from TEN_TENTATIVA_PROVA x
				  join PRO_PROVA p on p.PRO_ID = x.PRO_ID
				  join CUR_CURSO c on c.CUR_ID = p.CUR_ID
				  join MTC_MATRICULA_CURSO m on m.MTC_ID = x.MTC_ID
				  join VPT_VINCULO_PROFESSOR_TRILHA v on c.CUR_PROFESSOR = cast(v.USU_ID as varchar)
				  join TDA_TRILHA_APRENDIZAGEM t on t.TDA_ID = v.TDA_ID
				 where t.USU_ID = :gestor
				""", gestor).stream()
				.map(linha -> new Tentativa(texto(linha[0]), texto(linha[1]), texto(linha[2]), texto(linha[3]),
						numero(linha[4]), numero(linha[5]), numero(linha[6]), instante(linha[7])))
				.toList();
	}

	private List<Avaliacao> consultarAvaliacoes(Long gestor) {
		return linhas("""
				select m.MTC_SERVIDOR, c.CUR_ID, t.TDA_ID, a.AVC_NOTA, a.AVC_ATUALIZADO_EM
				  from AVC_AVALIACAO_CURSO a
				  join MTC_MATRICULA_CURSO m on m.MTC_ID = a.MTC_ID
				  join CUR_CURSO c on c.CUR_ID = m.CUR_ID
				  join VPT_VINCULO_PROFESSOR_TRILHA v on c.CUR_PROFESSOR = cast(v.USU_ID as varchar)
				  join TDA_TRILHA_APRENDIZAGEM t on t.TDA_ID = v.TDA_ID
				 where t.USU_ID = :gestor
				""", gestor).stream()
				.map(linha -> new Avaliacao(texto(linha[0]), texto(linha[1]), texto(linha[2]), numero(linha[3]),
						instante(linha[4])))
				.toList();
	}

	private List<Pedido> consultarSolicitacoes(Long gestor) {
		return linhas("""
				select s.SAT_ID, u.USU_NOME, t.TDA_ID, t.TDA_NOME, s.SAT_JUSTIFICATIVA
				  from SAT_SOLICITACAO_ACESSO_TRILHA s
				  join USU_USUARIO u on u.USU_ID = s.USU_ID
				  join TDA_TRILHA_APRENDIZAGEM t on t.TDA_ID = s.TDA_ID
				 where t.USU_ID = :gestor
				   and s.SAT_SITUACAO = :situacao
				 order by s.SAT_ID
				""", Map.of("gestor", gestor, "situacao", SituacaoSolicitacaoAcessoTrilha.PENDENTE.name())).stream()
				.map(linha -> new Pedido(texto(linha[0]), texto(linha[1]), texto(linha[2]), texto(linha[3]),
						texto(linha[4])))
				.toList();
	}

	private List<Object[]> linhas(String consulta, Long gestor) {
		return linhas(consulta, Map.of("gestor", gestor));
	}

	private List<Object[]> linhas(String consulta, Map<String, ?> parametros) {
		var query = entityManager.createNativeQuery(consulta);
		parametros.forEach(query::setParameter);
		@SuppressWarnings("unchecked")
		List<Object[]> resultado = query.getResultList();
		return resultado;
	}

	private List<ResumoServidor> construirServidores(List<Membro> membros,
			Map<String, List<Matricula>> matriculasPorServidor, Map<String, List<Tentativa>> tentativasFinais,
			Map<String, LocalDate> ultimoAcessoPorServidor, String trilha, String status) {
		var hoje = LocalDate.now(FUSO_HORARIO);
		return membros.stream()
				.filter(membro -> correspondeTrilha(membro.trilhaId(), trilha))
				.map(membro -> {
					var matriculas = matriculasPorServidor.getOrDefault(membro.identificador(), List.of());
					var avanco = matriculas.isEmpty() ? 0
							: matriculas.stream().mapToInt(Matricula::percentual).average().orElse(0);
					var estado = estado(matriculas);
					var notas = tentativasFinais.getOrDefault(membro.identificador(), List.of());
					var nota = notas.stream().mapToInt(Tentativa::nota).average().orElse(0);
					var acesso = ultimoAcessoPorServidor.get(membro.identificador());
					var estagnado = acesso == null || acesso.isBefore(hoje.minusDays(DIAS_PARA_ESTAGNACAO));
					return new ResumoServidor(membro.identificador(), membro.nome(), membro.trilha(), estado,
							arredondar(avanco), arredondar(nota), acesso, estagnado);
				})
				.filter(servidor -> status.isEmpty() || servidor.status().equals(rotuloStatus(status)))
				.sorted(Comparator.comparing(ResumoServidor::nome, String.CASE_INSENSITIVE_ORDER))
				.toList();
	}

	private List<ResumoCurso> construirResumoCursos(List<Matricula> matriculas, List<Tentativa> tentativas) {
		var cursos = new LinkedHashMap<String, List<Matricula>>();
		matriculas.forEach(matricula -> cursos.computeIfAbsent(matricula.cursoId(), ignorado -> new ArrayList<>())
				.add(matricula));
		var tentativasPorCurso = agruparTentativasPorCurso(tentativas);
		var finaisPorCurso = new HashMap<String, List<Tentativa>>();
		tentativasFinaisPorCurso(tentativas).forEach(
				(tentativa) -> finaisPorCurso.computeIfAbsent(tentativa.cursoId(), ignorado -> new ArrayList<>())
						.add(tentativa));
		var resultado = new ArrayList<ResumoCurso>();
		cursos.forEach((cursoId, registros) -> {
			var nome = registros.getFirst().curso();
			var finais = finaisPorCurso.getOrDefault(cursoId, List.of());
			var mediaFinal = finais.stream().mapToInt(Tentativa::nota).average().orElse(0);
			var tentativasDoCurso = tentativasPorCurso.getOrDefault(cursoId, List.of());
			var reprovadas = tentativasDoCurso.stream()
					.filter(tentativa -> tentativa.nota() < tentativa.notaCorte()).count();
			var primeiras = tentativasDoCurso.stream().filter(tentativa -> tentativa.numero() == 1).toList();
			var aprovadasPrimeira = primeiras.stream()
					.filter(tentativa -> tentativa.nota() >= tentativa.notaCorte()).count();
			var naoIniciadas = registros.stream().filter(matricula -> correspondeStatus(matricula, "nao_iniciado"))
					.count();
			var emAndamento = registros.stream().filter(matricula -> correspondeStatus(matricula, "andamento"))
					.count();
			var concluidas = registros.stream().filter(matricula -> correspondeStatus(matricula, "concluido"))
					.count();
			resultado.add(new ResumoCurso(cursoId, nome, registros.size(), arredondar(mediaFinal),
					percentual(reprovadas, tentativasDoCurso.size()),
					percentual(aprovadasPrimeira, primeiras.size()), (int) naoIniciadas, (int) emAndamento,
					(int) concluidas));
		});
		return resultado.stream().sorted(Comparator.comparing(ResumoCurso::titulo, String.CASE_INSENSITIVE_ORDER))
				.toList();
	}

	private List<ComparativoTrilha> construirComparativos(List<OpcaoTrilha> trilhas, List<Matricula> matriculas,
			List<Tentativa> tentativas, List<Avaliacao> avaliacoes) {
		var tentativasFinaisPorCurso = tentativasFinaisPorTrilhaServidorCurso(tentativas);
		var resultado = new ArrayList<ComparativoTrilha>();
		for (var trilha : trilhas) {
			var matriculasDaTrilha = matriculas.stream().filter(matricula -> matricula.trilhaId()
					.equals(trilha.identificador())).toList();
			var notas = tentativasFinaisPorCurso.stream().filter(tentativa -> tentativa.trilhaId()
					.equals(trilha.identificador())).mapToInt(Tentativa::nota).average().orElse(0);
			var satisfacao = avaliacoes.stream().filter(avaliacao -> avaliacao.trilhaId()
					.equals(trilha.identificador())).mapToInt(Avaliacao::nota).average().orElse(0);
			resultado.add(new ComparativoTrilha(trilha.nome(), matriculasDaTrilha.size(), arredondar(notas),
					arredondar(satisfacao)));
		}
		return List.copyOf(resultado);
	}

	private List<SerieMensal> construirSerie(List<Matricula> matriculas, List<Conclusao> conclusoes, LocalDate hoje) {
		var mesAtual = YearMonth.from(hoje);
		var resultado = new ArrayList<SerieMensal>();
		for (int deslocamento = 11; deslocamento >= 0; deslocamento--) {
			var mes = mesAtual.minusMonths(deslocamento);
			var novasMatriculas = (int) matriculas.stream()
					.filter(matricula -> YearMonth.from(matricula.dataMatricula().atZone(FUSO_HORARIO))
							.equals(mes))
					.count();
			var doMes = conclusoes.stream().filter(conclusao -> YearMonth.from(conclusao.data()).equals(mes)).toList();
			var minutos = doMes.stream().mapToInt(Conclusao::duracaoMinutos).sum();
			resultado.add(new SerieMensal(mes.toString(), novasMatriculas, doMes.size(), minutos / 60));
		}
		return List.copyOf(resultado);
	}

	private Map<String, List<Matricula>> agruparMatriculas(List<Matricula> matriculas) {
		var resultado = new HashMap<String, List<Matricula>>();
		matriculas.forEach(matricula -> resultado.computeIfAbsent(matricula.servidorId(), ignorado -> new ArrayList<>())
				.add(matricula));
		return resultado;
	}

	private Map<String, List<Tentativa>> agruparTentativas(List<Tentativa> tentativas) {
		var resultado = new HashMap<String, List<Tentativa>>();
		tentativas.forEach(tentativa -> resultado
				.computeIfAbsent(chave(tentativa.servidorId(), tentativa.cursoId()), ignorado -> new ArrayList<>())
				.add(tentativa));
		return resultado;
	}

	private List<Tentativa> tentativasFinais(Map<String, List<Tentativa>> agrupadas) {
		return agrupadas.values().stream()
				.map(lista -> lista.stream().max(Comparator.comparingInt(Tentativa::numero)).orElseThrow()).toList();
	}

	private Map<String, List<Tentativa>> agruparTentativasPorCurso(List<Tentativa> tentativas) {
		var resultado = new HashMap<String, List<Tentativa>>();
		tentativas.forEach(tentativa -> resultado.computeIfAbsent(tentativa.cursoId(), ignorado -> new ArrayList<>())
				.add(tentativa));
		return resultado;
	}

	private List<Tentativa> tentativasFinaisPorCurso(List<Tentativa> tentativas) {
		return tentativasFinais(agruparTentativas(tentativas));
	}

	private Map<String, List<Tentativa>> agruparTentativasFinaisPorServidor(List<Tentativa> tentativas) {
		var resultado = new HashMap<String, List<Tentativa>>();
		tentativas.forEach(tentativa -> resultado
				.computeIfAbsent(tentativa.servidorId(), ignorado -> new ArrayList<>()).add(tentativa));
		return resultado;
	}

	private List<Tentativa> tentativasFinaisPorTrilhaServidorCurso(List<Tentativa> tentativas) {
		var agrupadas = new HashMap<String, List<Tentativa>>();
		tentativas.forEach(tentativa -> agrupadas
				.computeIfAbsent(chave(tentativa.trilhaId(), tentativa.servidorId(), tentativa.cursoId()),
						ignorado -> new ArrayList<>())
				.add(tentativa));
		return tentativasFinais(agrupadas);
	}

	private DashboardVisualizacao paraVisualizacao(DashboardConfiguracaoJpa configuracao) {
		var filtros = new DashboardConsulta(configuracao.getTrilha(), configuracao.getCurso(),
				configuracao.getPeriodo(), configuracao.getStatus());
		return new DashboardVisualizacao(configuracao.getNome(), filtros, configuracao.getMetaHorasMensais(),
				configuracao.getLayout());
	}

	private void gravarAuditoria(String gestor, String parametros, long duracao) {
		gravarAuditoria(Long.valueOf(gestor), parametros, duracao);
	}

	private void gravarAuditoria(Long gestor, String parametros, long duracao) {
		logs.save(new DashboardLogConsultaJpa(gestor, parametros, Instant.now(), duracao));
	}

	private String serializar(DashboardConsulta consulta) {
		return "trilha=" + codificar(consulta.trilha()) + "&curso=" + codificar(consulta.curso()) + "&periodo="
				+ codificar(consulta.periodo()) + "&status=" + codificar(consulta.status());
	}

	private static String codificar(String valor) {
		return URLEncoder.encode(valor, StandardCharsets.UTF_8);
	}

	private static long milissegundos(long inicio) {
		return (System.nanoTime() - inicio) / 1_000_000;
	}

	private static @Nullable LocalDate dataInicio(String periodo) {
		var hoje = LocalDate.now(FUSO_HORARIO);
		return switch (periodo) {
		case "30" -> hoje.minusDays(30);
		case "90" -> hoje.minusDays(90);
		case "ano" -> hoje.withDayOfYear(1);
		case "todos" -> null;
		default -> throw new IllegalArgumentException("Período inválido");
		};
	}

	private static String estado(List<Matricula> matriculas) {
		if (matriculas.isEmpty()) {
			return "Não Iniciado";
		}
		if (matriculas.stream().allMatch(Matricula::concluida)) {
			return "Concluído";
		}
		if (matriculas.stream().anyMatch(matricula -> matricula.percentual() > 0)) {
			return "Em Andamento";
		}
		return "Não Iniciado";
	}

	private static String rotuloStatus(String status) {
		return switch (status) {
		case "nao_iniciado" -> "Não Iniciado";
		case "andamento" -> "Em Andamento";
		case "concluido" -> "Concluído";
		default -> throw new IllegalArgumentException("Status inválido");
		};
	}

	private static boolean correspondeStatus(Matricula matricula, String status) {
		if (status.isEmpty()) {
			return true;
		}
		return switch (status) {
		case "nao_iniciado" -> matricula.percentual() == 0 && !matricula.concluida();
		case "andamento" -> matricula.percentual() > 0 && !matricula.concluida();
		case "concluido" -> matricula.concluida();
		default -> throw new IllegalArgumentException("Status inválido");
		};
	}

	private static boolean correspondeTrilha(String identificador, String trilha) {
		return trilha.isEmpty() || identificador.equals(trilha);
	}

	private static boolean correspondeCurso(String identificador, String curso) {
		return curso.isEmpty() || identificador.equals(curso);
	}

	private static String trilhaId(OpcaoCurso curso) {
		return curso.trilhaIdentificador();
	}

	private static double percentual(long quantidade, int total) {
		return total == 0 ? 0 : arredondar((double) quantidade * 100 / total);
	}

	private static double percentual(long quantidade, long total) {
		return total == 0 ? 0 : arredondar((double) quantidade * 100 / total);
	}

	private static double arredondar(double valor) {
		return Math.round(valor * 10.0) / 10.0;
	}

	private static int numero(Object valor) {
		return ((Number) valor).intValue();
	}

	private static String texto(Object valor) {
		return Objects.toString(valor, "");
	}

	private static @Nullable LocalDate data(Object valor) {
		return switch (valor) {
		case null -> null;
		case LocalDate localDate -> localDate;
		case java.sql.Date data -> data.toLocalDate();
		case java.sql.Timestamp dataHora -> dataHora.toLocalDateTime().toLocalDate();
		default -> throw new IllegalStateException("Tipo de data não suportado na consulta do dashboard");
		};
	}

	private static @Nullable Instant instante(Object valor) {
		return switch (valor) {
		case null -> null;
		case Instant instant -> instant;
		case java.sql.Timestamp dataHora -> dataHora.toInstant();
		case LocalDateTime dataHora -> dataHora.atZone(ZoneId.systemDefault()).toInstant();
		case OffsetDateTime dataHora -> dataHora.toInstant();
		default -> throw new IllegalStateException("Tipo de instante não suportado na consulta do dashboard");
		};
	}

	private static String chave(String... partes) {
		return String.join("\u001f", partes);
	}

	private record Membro(String identificador, String nome, String trilhaId, String trilha,
			@Nullable LocalDate ultimoAcesso) {
	}

	private record Matricula(String identificador, String servidorId, String situacao, int percentual,
			String cursoId, String curso, String trilhaId, String trilha, Instant dataMatricula) {
		boolean concluida() {
			return situacao.equals("CONCLUIDA") || percentual >= 100;
		}
	}

	private record Conclusao(String servidorId, String cursoId, String trilhaId, LocalDate data, int duracaoMinutos) {
	}

	private record Tentativa(String servidorId, String cursoId, String curso, String trilhaId, int numero,
			int nota, int notaCorte, @Nullable Instant instante) {
	}

	private record Avaliacao(String servidorId, String cursoId, String trilhaId, int nota,
			@Nullable Instant atualizadoEm) {
	}

	private record Pedido(String identificador, String servidor, String trilhaId, String trilha,
			String justificativa) {
	}
}

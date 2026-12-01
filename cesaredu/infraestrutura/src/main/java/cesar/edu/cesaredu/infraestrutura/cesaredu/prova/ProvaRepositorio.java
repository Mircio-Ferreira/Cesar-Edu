package cesar.edu.cesaredu.infraestrutura.cesaredu.prova;

import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Alternativa;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaServico;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Questao;
import cesar.edu.cesaredu.dominio.cesaredu.prova.spi.IProvaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.curso.CursoJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class ProvaRepositorio extends AgregadoRepositorioAbstrato<ProvaIdentificador, Prova, Long, ProvaJpa>
		implements IProvaRepositorio {
	private final ProvaJpaRepositorio repositorioJpa;
	private final CursoJpaRepositorio cursoRepositorioJpa;

	public ProvaRepositorio(ProvaJpaRepositorio repositorioJpa, CursoJpaRepositorio cursoRepositorioJpa) {
		super(repositorioJpa, ProvaServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.cursoRepositorioJpa = Objects.requireNonNull(cursoRepositorioJpa);
	}

	@Override
	protected ProvaJpa paraJpa(Prova agregado) {
		Objects.requireNonNull(agregado);

		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		var curso = cursoRepositorioJpa.getReferenceById(Long.valueOf(agregado.getCurso().toString()));
		var questoes = new ArrayList<QuestaoJpa>();
		for (var questao : agregado) {
			var alternativas = new ArrayList<AlternativaJpa>();
			for (var alternativa : questao) {
				alternativas.add(new AlternativaJpa(alternativa.getTexto(), alternativa.isCorreta()));
			}
			questoes.add(new QuestaoJpa(questao.getEnunciado(), alternativas));
		}
		return new ProvaJpa(identificador, curso, agregado.getNotaCorte(), questoes);
	}

	@Override
	protected Prova paraAgregado(ProvaJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var identificador = new ProvaIdentificador(Objects.requireNonNull(agregadoJpa.getIdentificador()).toString());
		var curso = new CursoIdentificador(agregadoJpa.getCurso().getIdentificador().toString());
		var questoes = new ArrayList<Questao>();
		for (var questaoJpa : agregadoJpa.getQuestoes()) {
			var alternativas = new ArrayList<Alternativa>();
			for (var alternativaJpa : questaoJpa.getAlternativas()) {
				alternativas.add(new Alternativa(alternativaJpa.getTexto(), alternativaJpa.isCorreta()));
			}
			questoes.add(new Questao(questaoJpa.getEnunciado(), alternativas));
		}
		return new Prova(Optional.of(identificador), curso, agregadoJpa.getNotaCorte(), questoes);
	}

	@Override
	protected Long paraIdentificadorJpa(ProvaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador.toString()).orElseThrow(() -> {
			var mensagem = ProvaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador);
			return new AgregadoInexistenteExcecao(mensagem);
		});
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	public boolean existePorIdentificador(ProvaIdentificador identificador) {
		Objects.requireNonNull(identificador);

		return converter(identificador.toString()).isPresent() && super.existePorIdentificador(identificador);
	}

	@Override
	public Prova buscarPorCurso(CursoIdentificador curso) {
		Objects.requireNonNull(curso);

		return converter(curso.toString()).flatMap(repositorioJpa::buscarPorCurso).map(this::paraAgregado)
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						"Não existe prova para o curso %s".formatted(curso)));
	}

	@Override
	public boolean existePorCurso(CursoIdentificador curso, Optional<ProvaIdentificador> identificadorIgnorado) {
		Objects.requireNonNull(curso);
		Objects.requireNonNull(identificadorIgnorado);

		var cursoJpa = converter(curso.toString());
		if (cursoJpa.isEmpty()) {
			return false;
		}
		var identificadorIgnoradoJpa = identificadorIgnorado.map(this::paraIdentificadorJpa).orElse(null);
		return repositorioJpa.existePorCurso(cursoJpa.get(), identificadorIgnoradoJpa);
	}
}

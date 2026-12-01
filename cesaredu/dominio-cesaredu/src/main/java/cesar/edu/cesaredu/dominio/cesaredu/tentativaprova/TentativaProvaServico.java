package cesar.edu.cesaredu.dominio.cesaredu.tentativaprova;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.spi.IProvaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.spi.ITentativaProvaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/**
 * Realização da prova pelo servidor (MIRCIO-F1 RN7 a RN9): só o servidor com matrícula no curso responde a prova, a
 * correção usa o gabarito vigente e só o autor consulta a própria tentativa. Ninguém altera nem exclui uma tentativa.
 */
public final class TentativaProvaServico extends
		AgregadoServicoAbstrato<TentativaProvaIdentificador, TentativaProva, AgregadoAutorizacoes<TentativaProva>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe tentativa de prova com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe tentativa de prova com o identificador %s";
	public static final String SOMENTE_SERVIDOR = "Somente o servidor realiza a prova";
	public static final String SOMENTE_AUTOR = "Somente o autor consulta a tentativa";
	public static final String CURSO_SEM_PROVA_MODELO = "O curso %s não possui prova";

	private final ITentativaProvaRepositorio repositorio;
	private final IProvaRepositorio provaRepositorio;
	private final IMatriculaCursoRepositorio matriculaRepositorio;
	private final Clock relogio;

	public TentativaProvaServico(ISegurancaServico segurancaServico, ITentativaProvaRepositorio repositorio,
			IProvaRepositorio provaRepositorio, IMatriculaCursoRepositorio matriculaRepositorio, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.provaRepositorio = Objects.requireNonNull(provaRepositorio);
		this.matriculaRepositorio = Objects.requireNonNull(matriculaRepositorio);
		this.relogio = Objects.requireNonNull(relogio);
	}

	private boolean servidor() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.SERVIDOR.name());
	}

	private UsuarioIdentificador usuario() {
		return new UsuarioIdentificador(getSegurancaServico().getUsuario());
	}

	private boolean autor(TentativaProvaIdentificador identificador) {
		if (!repositorio.existePorIdentificador(identificador)) {
			return false;
		}
		var matricula = repositorio.buscarPorIdentificador(identificador).getMatricula();
		return matriculaRepositorio.existePorIdentificador(matricula)
				&& matriculaRepositorio.buscarPorIdentificador(matricula).getServidor().equals(usuario());
	}

	/** Só o servidor realiza a prova e só o autor consulta a tentativa. Ninguém altera nem exclui. */
	@Override
	public AgregadoAutorizacoes<TentativaProva> criarAutorizacoes(Optional<TentativaProvaIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var servidor = servidor();
		var buscar = identificador.map(id -> servidor && autor(id)).orElse(servidor);
		return new AgregadoAutorizacoes<>(servidor, buscar, false, false);
	}

	/** RN7: a matrícula do servidor no curso, ativa ou concluída. */
	private MatriculaCurso matriculaDoServidor(CursoIdentificador curso) {
		if (!servidor()) {
			throw new NaoAutorizadoExcecao(SOMENTE_SERVIDOR);
		}
		var usuario = usuario();
		Validate.validState(matriculaRepositorio.existePorServidorECurso(usuario, curso), MatriculaCurso.ACESSO_NEGADO);
		var matricula = matriculaRepositorio.buscarPorServidorECurso(usuario, curso);
		Validate.validState(matricula.permiteAcesso(), MatriculaCurso.ACESSO_NEGADO);
		return matricula;
	}

	/** A prova do curso para o servidor matriculado responder (RN7). O gabarito não sai daqui para a tela. */
	public Prova buscarProvaDoCurso(CursoIdentificador curso) {
		Objects.requireNonNull(curso);

		matriculaDoServidor(curso);
		Validate.validState(provaRepositorio.existePorCurso(curso, Optional.empty()), CURSO_SEM_PROVA_MODELO, curso);
		return provaRepositorio.buscarPorCurso(curso);
	}

	/** Número da próxima tentativa do servidor no curso (RN7). */
	public int proximoNumero(CursoIdentificador curso) {
		Objects.requireNonNull(curso);

		var matricula = matriculaDoServidor(curso);
		return repositorio.contarPorMatricula(matricula.getIdentificador().orElseThrow()) + 1;
	}

	/** As tentativas do servidor no curso, da primeira à última (RN9). */
	public List<TentativaProva> listarPorCurso(CursoIdentificador curso) {
		Objects.requireNonNull(curso);

		var matricula = matriculaDoServidor(curso);
		return repositorio.listarPorMatricula(matricula.getIdentificador().orElseThrow());
	}

	/**
	 * Corrige as alternativas marcadas (posições a partir de zero, uma por questão) e registra a tentativa com a revisão
	 * (RN7 a RN9). O número, a nota, a nota de corte e a data são definidos aqui, e não pelo cliente.
	 */
	public TentativaProva realizar(CursoIdentificador curso, List<Integer> alternativasMarcadas) {
		Objects.requireNonNull(curso);
		Objects.requireNonNull(alternativasMarcadas);

		var matricula = matriculaDoServidor(curso);
		var prova = buscarProvaDoCurso(curso);
		var identificadorMatricula = matricula.getIdentificador().orElseThrow();
		var numero = repositorio.contarPorMatricula(identificadorMatricula) + 1;
		return incluir(TentativaProva.realizar(prova, identificadorMatricula, numero, alternativasMarcadas,
				relogio.instant()));
	}

	@Override
	protected void validarInclusao(TentativaProva tentativa) {
		Objects.requireNonNull(tentativa);

		Validate.isTrue(tentativa.getIdentificador().isEmpty(), "O identificador da tentativa é gerado na inclusão");
	}
}

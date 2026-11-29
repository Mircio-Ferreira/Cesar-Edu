package cesar.edu.cesaredu.dominio.cesaredu.progressoaula;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.evento.PublicadorDeEventos;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.spi.IProgressoAulaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Conclusão de aulas pelo aluno (AMANDA-F2). É o publicador do Observer: depois de gravar o progresso, publica
 * AulaConcluida, e os observadores recalculam o percentual (RN2) e registram o log de estudo (RN3).
 */
public final class ProgressoAulaServico
		extends AgregadoServicoAbstrato<ProgressoAulaIdentificador, ProgressoAula, ProgressoAulaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe progresso de aula com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe progresso de aula com o identificador %s";
	public static final String AULA_FORA_DO_CURSO_MODELO = "A aula %s não pertence ao curso";
	public static final String AULA_JA_CONCLUIDA_MODELO = "A aula %s já foi concluída";

	private final IProgressoAulaRepositorio repositorio;
	private final IMatriculaCursoRepositorio matriculaRepositorio;
	private final PublicadorDeEventos publicador;
	private final Clock relogio;

	public ProgressoAulaServico(ISegurancaServico segurancaServico, IProgressoAulaRepositorio repositorio,
			IMatriculaCursoRepositorio matriculaRepositorio, PublicadorDeEventos publicador, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.matriculaRepositorio = Objects.requireNonNull(matriculaRepositorio);
		this.publicador = Objects.requireNonNull(publicador);
		this.relogio = Objects.requireNonNull(relogio);
	}

	private boolean servidor() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.SERVIDOR.name());
	}

	private UsuarioIdentificador usuario() {
		return new UsuarioIdentificador(getSegurancaServico().getUsuario());
	}

	private boolean titular(ProgressoAulaIdentificador identificador) {
		if (!repositorio.existePorIdentificador(identificador)) {
			return false;
		}
		var matricula = repositorio.buscarPorIdentificador(identificador).getMatricula();
		return matriculaRepositorio.existePorIdentificador(matricula)
				&& matriculaRepositorio.buscarPorIdentificador(matricula).getServidor().equals(usuario());
	}

	/**
	 * O progresso só é criado pela ação concluirAula, por isso a inclusão herdada é negada. Ninguém altera nem
	 * exclui progresso pela API.
	 */
	@Override
	public ProgressoAulaAutorizacoes criarAutorizacoes(Optional<ProgressoAulaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var servidor = servidor();
		var buscar = identificador.map(id -> servidor && titular(id)).orElse(servidor);
		return new ProgressoAulaAutorizacoes(false, buscar, false, false, servidor);
	}

	/** Conclui uma aula do curso em que o usuário autenticado está matriculado. */
	public ProgressoAula concluirAula(CursoIdentificador curso, AulaIdentificador aula) {
		Objects.requireNonNull(curso);
		Objects.requireNonNull(aula);
		validarAutorizacao(Optional.empty(), ProgressoAulaAutorizacoes::getConcluirAula);

		var usuario = usuario();
		Validate.validState(matriculaRepositorio.existePorServidorECurso(usuario, curso), MatriculaCurso.ACESSO_NEGADO);
		var matricula = matriculaRepositorio.buscarPorServidorECurso(usuario, curso);
		Validate.validState(matricula.permiteAcesso(), MatriculaCurso.ACESSO_NEGADO);
		Validate.isTrue(repositorio.aulaPertenceAoCurso(aula, curso), AULA_FORA_DO_CURSO_MODELO, aula);

		var identificadorMatricula = matricula.getIdentificador().orElseThrow();
		Validate.validState(!repositorio.existeConcluida(identificadorMatricula, aula), AULA_JA_CONCLUIDA_MODELO,
				aula);

		var hoje = LocalDate.now(relogio);
		var progresso = repositorio.incluir(ProgressoAula.concluir(identificadorMatricula, aula, hoje));
		publicador.publicar(new AulaConcluida(identificadorMatricula, aula, hoje));
		return progresso;
	}
}

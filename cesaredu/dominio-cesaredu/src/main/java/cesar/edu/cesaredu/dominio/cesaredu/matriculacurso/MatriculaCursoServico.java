package cesar.edu.cesaredu.dominio.cesaredu.matriculacurso;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.spi.ICursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.spi.IMatriculaTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.professor.spi.IProfessorRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Matrícula do aluno no curso (AMANDA-F2 RN4) e acesso ao progresso do curso (AMANDA-F2 RN1). */
public final class MatriculaCursoServico
		extends AgregadoServicoAbstrato<MatriculaCursoIdentificador, MatriculaCurso, AgregadoAutorizacoes<MatriculaCurso>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe matrícula no curso com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe matrícula no curso com o identificador %s";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador da matrícula é gerado na inclusão";
	public static final String SERVIDOR_DIFERENTE = "A matrícula deve ser do usuário autenticado";
	public static final String MATRICULA_NAO_NOVA = "A matrícula começa ativa e com 0% de conclusão";
	public static final String CURSO_NAO_PUBLICADO_MODELO = "O curso %s não está publicado";
	public static final String MATRICULA_EXISTENTE_MODELO = "Já existe matrícula no curso %s";
	public static final String CURSO_FORA_DAS_TRILHAS_MODELO = "O curso %s não pertence a uma das trilhas do servidor";

	private final IMatriculaCursoRepositorio repositorio;
	private final ICursoRepositorio cursoRepositorio;
	private final IProfessorRepositorio professorRepositorio;
	private final IMatriculaTrilhaRepositorio matriculaTrilhaRepositorio;

	public MatriculaCursoServico(ISegurancaServico segurancaServico, IMatriculaCursoRepositorio repositorio,
			ICursoRepositorio cursoRepositorio, IProfessorRepositorio professorRepositorio,
			IMatriculaTrilhaRepositorio matriculaTrilhaRepositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.cursoRepositorio = Objects.requireNonNull(cursoRepositorio);
		this.professorRepositorio = Objects.requireNonNull(professorRepositorio);
		this.matriculaTrilhaRepositorio = Objects.requireNonNull(matriculaTrilhaRepositorio);
	}

	/**
	 * RN5: o curso pertence à trilha do professor responsável, e o servidor precisa ter matrícula ativa nela. Professor
	 * sem vínculo com trilha não tem curso para servidores.
	 */
	private boolean cursoDeUmaTrilhaDoServidor(UsuarioIdentificador servidor, Curso curso) {
		var professor = new UsuarioIdentificador(curso.getProfessorResponsavel().toString());
		return professorRepositorio.existePorUsuario(professor, Optional.empty()) && matriculaTrilhaRepositorio
				.existeAtivaPorServidorETrilha(servidor, professorRepositorio.buscarPorUsuario(professor).getTrilha());
	}

	private boolean servidor() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.SERVIDOR.name());
	}

	private UsuarioIdentificador usuario() {
		return new UsuarioIdentificador(getSegurancaServico().getUsuario());
	}

	private boolean titular(MatriculaCursoIdentificador identificador) {
		return repositorio.existePorIdentificador(identificador)
				&& repositorio.buscarPorIdentificador(identificador).getServidor().equals(usuario());
	}

	/** Só o servidor se matricula e só o titular consulta a matrícula. Ninguém altera nem exclui pela API. */
	@Override
	public AgregadoAutorizacoes<MatriculaCurso> criarAutorizacoes(Optional<MatriculaCursoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var servidor = servidor();
		var buscar = identificador.map(id -> servidor && titular(id)).orElse(servidor);
		return new AgregadoAutorizacoes<>(servidor, buscar, false, false);
	}

	@Override
	protected void validarInclusao(MatriculaCurso matricula) {
		Objects.requireNonNull(matricula);
		Validate.isTrue(matricula.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
		Validate.isTrue(matricula.getServidor().equals(usuario()), SERVIDOR_DIFERENTE);
		Validate.isTrue(matricula.isNova(), MATRICULA_NAO_NOVA);
		var curso = matricula.getCurso();
		validarExistencia(cursoRepositorio::existePorIdentificador, curso, CursoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		var cursoMatriculado = cursoRepositorio.buscarPorIdentificador(curso);
		Validate.validState(cursoMatriculado.getSituacao() == SituacaoCurso.PUBLICADO, CURSO_NAO_PUBLICADO_MODELO,
				curso);
		Validate.validState(cursoDeUmaTrilhaDoServidor(matricula.getServidor(), cursoMatriculado),
				CURSO_FORA_DAS_TRILHAS_MODELO, curso);
	}

	@Override
	protected void validarInclusaoAlteracao(MatriculaCurso matricula) {
		Objects.requireNonNull(matricula);
		validarInexistencia(curso -> repositorio.existePorServidorECurso(matricula.getServidor(), curso),
				matricula.getCurso(), MATRICULA_EXISTENTE_MODELO);
	}

	/** Matrícula do usuário autenticado no curso, usada para consultar o progresso (RN1). */
	public MatriculaCurso buscarPorCurso(CursoIdentificador curso) {
		Objects.requireNonNull(curso);
		validarAutorizacao(Optional.empty(), IAgregadoAutorizacoes::getBuscar);
		var usuario = usuario();
		Validate.validState(repositorio.existePorServidorECurso(usuario, curso), MatriculaCurso.ACESSO_NEGADO);
		var matricula = repositorio.buscarPorServidorECurso(usuario, curso);
		Validate.validState(matricula.permiteAcesso(), MatriculaCurso.ACESSO_NEGADO);
		return matricula;
	}
}

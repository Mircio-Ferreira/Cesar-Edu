package cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.avaliacaocurso.spi.IAvaliacaoCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.evento.PublicadorDeEventos;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.MatriculaCurso;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Avaliação do curso pelo aluno (AMANDA-F3). É o publicador do Observer: depois de gravar a avaliação, publica
 * AvaliacaoEnviada, e o observador recalcula a média e o total do curso (RN3).
 */
public final class AvaliacaoCursoServico
		extends AgregadoServicoAbstrato<AvaliacaoCursoIdentificador, AvaliacaoCurso, AgregadoAutorizacoes<AvaliacaoCurso>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe avaliação de curso com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe avaliação de curso com o identificador %s";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador da avaliação é gerado na inclusão";
	public static final String MATRICULA_INEXISTENTE_MODELO = "Não existe matrícula com o identificador %s";
	public static final String MATRICULA_DE_OUTRO_ALUNO = "A matrícula avaliada deve ser do usuário autenticado";
	public static final String MATRICULA_IMUTAVEL = "A matrícula da avaliação não pode ser alterada";
	public static final String AVALIACAO_EXISTENTE_MODELO = "A matrícula %s já avaliou o curso";

	private final IAvaliacaoCursoRepositorio repositorio;
	private final IMatriculaCursoRepositorio matriculaRepositorio;
	private final PublicadorDeEventos publicador;

	public AvaliacaoCursoServico(ISegurancaServico segurancaServico, IAvaliacaoCursoRepositorio repositorio,
			IMatriculaCursoRepositorio matriculaRepositorio, PublicadorDeEventos publicador) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.matriculaRepositorio = Objects.requireNonNull(matriculaRepositorio);
		this.publicador = Objects.requireNonNull(publicador);
	}

	private boolean servidor() {
		return getSegurancaServico().possuiAutorizacao(Autorizacao.SERVIDOR.name());
	}

	private UsuarioIdentificador usuario() {
		return new UsuarioIdentificador(getSegurancaServico().getUsuario());
	}

	private boolean proprietario(AvaliacaoCursoIdentificador identificador) {
		if (!repositorio.existePorIdentificador(identificador)) {
			return false;
		}
		var matricula = repositorio.buscarPorIdentificador(identificador).getMatricula();
		return matriculaRepositorio.existePorIdentificador(matricula)
				&& matriculaRepositorio.buscarPorIdentificador(matricula).getServidor().equals(usuario());
	}

	/** Só o servidor avalia, e só ele consulta e ajusta a própria avaliação. Ninguém exclui. */
	@Override
	public AgregadoAutorizacoes<AvaliacaoCurso> criarAutorizacoes(Optional<AvaliacaoCursoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var servidor = servidor();
		var propria = identificador.map(id -> servidor && proprietario(id)).orElse(servidor);
		return new AgregadoAutorizacoes<>(servidor, propria, propria, false);
	}

	@Override
	protected void validarInclusao(AvaliacaoCurso avaliacao) {
		Objects.requireNonNull(avaliacao);
		Validate.isTrue(avaliacao.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
	}

	@Override
	protected void validarInclusaoAlteracao(AvaliacaoCurso avaliacao) {
		Objects.requireNonNull(avaliacao);
		var matricula = avaliacao.getMatricula();
		validarExistencia(matriculaRepositorio::existePorIdentificador, matricula, MATRICULA_INEXISTENTE_MODELO);
		var dados = matriculaRepositorio.buscarPorIdentificador(matricula);
		Validate.isTrue(dados.getServidor().equals(usuario()), MATRICULA_DE_OUTRO_ALUNO);
		// RN1: a matrícula ativa ou concluída avalia; a inativa não.
		Validate.validState(dados.permiteAcesso(), MatriculaCurso.ACESSO_NEGADO);
		if (avaliacao.getIdentificador().isEmpty()) {
			// RN2: uma avaliação por matrícula.
			validarInexistencia(repositorio::existePorMatricula, matricula, AVALIACAO_EXISTENTE_MODELO);
		}
	}

	@Override
	protected void validarAlteracao(AvaliacaoCurso avaliacao) {
		Objects.requireNonNull(avaliacao);
		var atual = repositorio.buscarPorIdentificador(avaliacao.getIdentificador().orElseThrow());
		Validate.isTrue(atual.getMatricula().equals(avaliacao.getMatricula()), MATRICULA_IMUTAVEL);
	}

	/**
	 * Avalia o curso em que o usuário autenticado está matriculado: cria a avaliação ou, se ele já avaliou, atualiza
	 * a nota e o comentário (RN2). Depois de gravar, publica AvaliacaoEnviada, e a média do curso é recalculada.
	 */
	public AvaliacaoCurso avaliar(CursoIdentificador curso, int nota, String comentario) {
		Objects.requireNonNull(curso);
		validarAutorizacao(Optional.empty(), AgregadoAutorizacoes::getIncluir);
		var usuario = usuario();
		Validate.validState(matriculaRepositorio.existePorServidorECurso(usuario, curso), MatriculaCurso.ACESSO_NEGADO);
		var matricula = matriculaRepositorio.buscarPorServidorECurso(usuario, curso);
		Validate.validState(matricula.permiteAcesso(), MatriculaCurso.ACESSO_NEGADO);
		var identificadorMatricula = matricula.getIdentificador().orElseThrow();

		AvaliacaoCurso avaliacao;
		if (repositorio.existePorMatricula(identificadorMatricula)) {
			avaliacao = repositorio.buscarPorMatricula(identificadorMatricula).reavaliar(nota, comentario);
			alterar(avaliacao);
		} else {
			avaliacao = incluir(AvaliacaoCurso.nova(identificadorMatricula, nota, comentario));
		}
		publicador.publicar(new AvaliacaoEnviada(avaliacao.getIdentificador().orElseThrow(), curso));
		return avaliacao;
	}
}

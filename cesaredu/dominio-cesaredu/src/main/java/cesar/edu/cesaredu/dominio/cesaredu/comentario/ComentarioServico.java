package cesar.edu.cesaredu.dominio.cesaredu.comentario;

import java.time.Clock;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aula.spi.IAulaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.spi.IComentarioRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.spi.ICursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculacurso.spi.IMatriculaCursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.spi.IModuloRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/**
 * Comentários, dúvidas e respostas na aula (MIRCIO-F2). Publica quem tem vínculo com o curso da aula (RN1): o
 * professor responsável ou o aluno com matrícula que dá acesso. Só o autor edita (RN4) e exclui (RN5), e uma
 * resposta não pode ser respondida (RN6).
 */
public final class ComentarioServico
		extends AgregadoServicoAbstrato<ComentarioIdentificador, Comentario, AgregadoAutorizacoes<Comentario>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe comentário com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe comentário com o identificador %s";
	public static final String IDENTIFICADOR_INFORMADO = "O identificador do comentário é gerado na inclusão";
	public static final String AUTOR_DIFERENTE = "O autor deve ser o usuário autenticado";
	public static final String AULA_INEXISTENTE_MODELO = "Não existe aula com o identificador %s";
	public static final String SEM_VINCULO = "O usuário não possui vínculo com o curso da aula";
	public static final String RESPOSTA_NAO_RESPONDIVEL = "Uma resposta não pode ser respondida";
	public static final String AULA_DIFERENTE = "A resposta deve pertencer à mesma aula do comentário";
	public static final String COMENTARIO_IMUTAVEL = "A aula, o autor e o comentário pai não podem ser alterados";

	private final IComentarioRepositorio repositorio;
	private final IAulaRepositorio aulaRepositorio;
	private final IModuloRepositorio moduloRepositorio;
	private final ICursoRepositorio cursoRepositorio;
	private final IMatriculaCursoRepositorio matriculaRepositorio;
	private final Clock relogio;

	public ComentarioServico(ISegurancaServico segurancaServico, IComentarioRepositorio repositorio,
			IAulaRepositorio aulaRepositorio, IModuloRepositorio moduloRepositorio,
			ICursoRepositorio cursoRepositorio, IMatriculaCursoRepositorio matriculaRepositorio, Clock relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.aulaRepositorio = Objects.requireNonNull(aulaRepositorio);
		this.moduloRepositorio = Objects.requireNonNull(moduloRepositorio);
		this.cursoRepositorio = Objects.requireNonNull(cursoRepositorio);
		this.matriculaRepositorio = Objects.requireNonNull(matriculaRepositorio);
		this.relogio = Objects.requireNonNull(relogio);
	}

	private boolean participante() {
		var seguranca = getSegurancaServico();
		return seguranca.possuiAutorizacao(Autorizacao.PROFESSOR.name())
				|| seguranca.possuiAutorizacao(Autorizacao.SERVIDOR.name());
	}

	private UsuarioIdentificador usuario() {
		return new UsuarioIdentificador(getSegurancaServico().getUsuario());
	}

	private CursoIdentificador cursoDaAula(AulaIdentificador aula) {
		var modulo = aulaRepositorio.buscarPorIdentificador(aula).getModulo();
		return moduloRepositorio.buscarPorIdentificador(modulo).getCurso();
	}

	private String professorResponsavel(CursoIdentificador curso) {
		return cursoRepositorio.buscarPorIdentificador(curso).getProfessorResponsavel().toString();
	}

	/** RN1: o professor responsável pelo curso da aula ou o aluno com matrícula que dá acesso ao curso. */
	private boolean possuiVinculo(AulaIdentificador aula) {
		var curso = cursoDaAula(aula);
		var usuario = usuario();
		if (professorResponsavel(curso).equals(usuario.toString())) {
			return true;
		}
		return matriculaRepositorio.existePorServidorECurso(usuario, curso)
				&& matriculaRepositorio.buscarPorServidorECurso(usuario, curso).permiteAcesso();
	}

	private Discussao montarDiscussao(Comentario pai) {
		var identificador = pai.getIdentificador().orElseThrow();
		var professor = professorResponsavel(cursoDaAula(pai.getAula()));
		return new Discussao(pai, repositorio.listarRespostas(identificador), professor);
	}

	/**
	 * A discussão do comentário pai, com as respostas por ordem de data. Exige vínculo com o curso da aula (RN1).
	 */
	public Discussao discussao(ComentarioIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), AgregadoAutorizacoes::getBuscar);
		return montarDiscussao(repositorio.buscarPorIdentificador(identificador));
	}

	/**
	 * Só quem participa das aulas (professor ou aluno) publica e consulta; só o autor edita e exclui a própria
	 * mensagem. Consultar exige vínculo com o curso da aula.
	 */
	@Override
	public AgregadoAutorizacoes<Comentario> criarAutorizacoes(Optional<ComentarioIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var participante = participante();
		if (identificador.isEmpty()) {
			return new AgregadoAutorizacoes<>(participante, participante, false, false);
		}
		var id = identificador.get();
		if (!participante || !repositorio.existePorIdentificador(id)) {
			return new AgregadoAutorizacoes<>(participante, false, false, false);
		}
		var comentario = repositorio.buscarPorIdentificador(id);
		var autor = comentario.getAutor().equals(usuario());
		return new AgregadoAutorizacoes<>(participante, possuiVinculo(comentario.getAula()), autor, autor);
	}

	/** A data de publicação é definida aqui, e não pelo cliente. */
	@Override
	public Comentario incluir(Comentario comentario) {
		Objects.requireNonNull(comentario);

		return super.incluir(comentario.publicadoEm(relogio.instant()));
	}

	@Override
	protected void validarInclusao(Comentario comentario) {
		Objects.requireNonNull(comentario);

		Validate.isTrue(comentario.getIdentificador().isEmpty(), IDENTIFICADOR_INFORMADO);
		Validate.isTrue(comentario.getAutor().equals(usuario()), AUTOR_DIFERENTE);
		validarExistencia(aulaRepositorio::existePorIdentificador, comentario.getAula(), AULA_INEXISTENTE_MODELO);
		if (!possuiVinculo(comentario.getAula())) {
			throw new NaoAutorizadoExcecao(SEM_VINCULO);
		}
		comentario.getComentarioPai().ifPresent(identificadorPai -> {
			validarExistencia(identificadorPai);
			var pai = repositorio.buscarPorIdentificador(identificadorPai);
			Validate.isTrue(!pai.ehResposta(), RESPOSTA_NAO_RESPONDIVEL);
			Validate.isTrue(pai.getAula().equals(comentario.getAula()), AULA_DIFERENTE);
		});
	}

	/** Só o conteúdo muda: a mensagem passa a ser "editada" (RN4). Quem altera é o autor, conferido na autorização. */
	@Override
	public void alterar(Comentario comentario) {
		Objects.requireNonNull(comentario);

		var identificador = comentario.getIdentificador().orElseThrow();
		validarAutorizacao(Optional.of(identificador), AgregadoAutorizacoes::getAlterar);
		validarExistencia(identificador);
		var atual = repositorio.buscarPorIdentificador(identificador);
		Validate.isTrue(atual.getAula().equals(comentario.getAula()) && atual.getAutor().equals(comentario.getAutor())
				&& atual.getComentarioPai().equals(comentario.getComentarioPai()), COMENTARIO_IMUTAVEL);
		super.alterar(atual.editar(comentario.getConteudo()));
	}

	/** RN5: excluir um comentário pai remove todas as respostas; excluir uma resposta não afeta as demais. */
	@Override
	public void excluir(ComentarioIdentificador identificador) {
		Objects.requireNonNull(identificador);

		validarAutorizacao(Optional.of(identificador), AgregadoAutorizacoes::getExcluir);
		validarExistencia(identificador);
		var comentario = repositorio.buscarPorIdentificador(identificador);
		if (!comentario.ehResposta()) {
			for (var mensagem : montarDiscussao(comentario)) {
				if (mensagem.ehResposta()) {
					repositorio.excluir(mensagem.getIdentificador().orElseThrow());
				}
			}
		}
		super.excluir(identificador);
	}
}

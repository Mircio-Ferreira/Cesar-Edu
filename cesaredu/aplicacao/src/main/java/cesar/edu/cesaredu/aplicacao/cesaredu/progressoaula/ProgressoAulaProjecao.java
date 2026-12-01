package cesar.edu.cesaredu.aplicacao.cesaredu.progressoaula;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.progressoaula.ProgressoAula;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da lista de aulas de um curso, com a informação de o aluno já a ter concluído ou não. */
public final class ProgressoAulaProjecao implements IProjecao<ProgressoAula> {
	private final AulaIdentificador aula;
	private final String aulaTitulo;
	private final String aulaDescricao;
	private final int duracaoMinutos;
	private final String conteudo;
	private final String moduloTitulo;
	private final int posicaoModulo;
	private final int posicaoAula;
	private final boolean concluida;
	private final @Nullable LocalDate dataConclusao;

	public ProgressoAulaProjecao(AulaIdentificador aula, String aulaTitulo, String aulaDescricao, int duracaoMinutos,
			String conteudo, String moduloTitulo, int posicaoModulo, int posicaoAula, boolean concluida,
			@Nullable LocalDate dataConclusao) {
		this.aula = Objects.requireNonNull(aula);
		this.aulaTitulo = Objects.requireNonNull(aulaTitulo);
		this.aulaDescricao = Objects.requireNonNull(aulaDescricao);
		this.duracaoMinutos = duracaoMinutos;
		this.conteudo = Objects.requireNonNull(conteudo);
		this.moduloTitulo = Objects.requireNonNull(moduloTitulo);
		this.posicaoModulo = posicaoModulo;
		this.posicaoAula = posicaoAula;
		this.concluida = concluida;
		this.dataConclusao = dataConclusao;
	}

	/** Construtor chamado pela consulta JPQL com select new. */
	public ProgressoAulaProjecao(Long aula, String aulaTitulo, String aulaDescricao, int duracaoMinutos,
			String conteudo, String moduloTitulo, int posicaoModulo, int posicaoAula, Boolean concluida,
			@Nullable LocalDate dataConclusao) {
		this(new AulaIdentificador(aula.toString()), aulaTitulo, aulaDescricao, duracaoMinutos, conteudo,
				moduloTitulo, posicaoModulo, posicaoAula, Boolean.TRUE.equals(concluida), dataConclusao);
	}

	public AulaIdentificador getAula() {
		return aula;
	}

	public String getAulaTitulo() {
		return aulaTitulo;
	}

	public String getAulaDescricao() {
		return aulaDescricao;
	}

	public int getDuracaoMinutos() {
		return duracaoMinutos;
	}

	public String getConteudo() {
		return conteudo;
	}

	public String getModuloTitulo() {
		return moduloTitulo;
	}

	public int getPosicaoModulo() {
		return posicaoModulo;
	}

	public int getPosicaoAula() {
		return posicaoAula;
	}

	public boolean isConcluida() {
		return concluida;
	}

	public Optional<LocalDate> getDataConclusao() {
		return Optional.ofNullable(dataConclusao);
	}
}

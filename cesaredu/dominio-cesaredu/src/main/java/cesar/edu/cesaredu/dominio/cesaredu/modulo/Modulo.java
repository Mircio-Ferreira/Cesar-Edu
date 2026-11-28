package cesar.edu.cesaredu.dominio.cesaredu.modulo;

import java.util.Objects;
import java.util.Optional;
import org.apache.commons.lang3.Validate;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Modulo implements IAgregado<ModuloIdentificador> {
	public static final int TAMANHO_TITULO = 150;
	public static final int TAMANHO_DESCRICAO = 1000;
	private final Optional<ModuloIdentificador> identificador;
	private final CursoIdentificador curso;
	private final String titulo;
	private final String descricao;
	private final int posicao;

	public Modulo(Optional<ModuloIdentificador> identificador, CursoIdentificador curso, String titulo,
			String descricao, int posicao) {
		this.identificador = Objects.requireNonNull(identificador);
		this.curso = Objects.requireNonNull(curso);
		this.titulo = texto(titulo, TAMANHO_TITULO, "Título do módulo");
		this.descricao = texto(descricao, TAMANHO_DESCRICAO, "Descrição do módulo");
		Validate.isTrue(posicao > 0, "Posição do módulo deve ser maior que zero");
		this.posicao = posicao;
	}
	private static String texto(String valor, int limite, String nome) {
		Validate.notBlank(valor, "%s em branco", nome);
		Validate.isTrue(valor.length() <= limite, "%s deve possuir no máximo %d caracteres", nome, limite);
		return valor.trim();
	}
	@Override public Optional<ModuloIdentificador> getIdentificador() { return identificador; }
	public CursoIdentificador getCurso() { return curso; }
	public String getTitulo() { return titulo; }
	public String getDescricao() { return descricao; }
	public int getPosicao() { return posicao; }
}

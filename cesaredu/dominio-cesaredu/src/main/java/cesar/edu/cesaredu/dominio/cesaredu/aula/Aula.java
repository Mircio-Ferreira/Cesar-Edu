package cesar.edu.cesaredu.dominio.cesaredu.aula;

import java.net.URI;
import java.util.Objects;
import java.util.Optional;
import org.apache.commons.lang3.Validate;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Aula implements IAgregado<AulaIdentificador> {
	public static final int TAMANHO_TITULO = 150;
	public static final int TAMANHO_DESCRICAO = 1000;
	public static final int TAMANHO_CONTEUDO = 2048;
	private final Optional<AulaIdentificador> identificador;
	private final ModuloIdentificador modulo;
	private final String titulo;
	private final String descricao;
	private final int duracaoMinutos;
	private final String conteudo;
	private final int posicao;
	private final SituacaoAula situacao;

	public Aula(Optional<AulaIdentificador> identificador, ModuloIdentificador modulo, String titulo,
			String descricao, int duracaoMinutos, String conteudo, int posicao, SituacaoAula situacao) {
		this.identificador = Objects.requireNonNull(identificador);
		this.modulo = Objects.requireNonNull(modulo);
		this.titulo = texto(titulo, TAMANHO_TITULO, "Título da aula");
		this.descricao = texto(descricao, TAMANHO_DESCRICAO, "Descrição da aula");
		Validate.isTrue(duracaoMinutos > 0, "Duração da aula deve ser maior que zero");
		this.duracaoMinutos = duracaoMinutos;
		this.conteudo = url(conteudo);
		Validate.isTrue(posicao > 0, "Posição da aula deve ser maior que zero");
		this.posicao = posicao;
		this.situacao = Objects.requireNonNull(situacao);
	}
	private static String texto(String valor, int limite, String nome) { Validate.notBlank(valor, "%s em branco", nome); Validate.isTrue(valor.length() <= limite, "%s muito longo", nome); return valor.trim(); }
	private static String url(String valor) { Validate.notBlank(valor, "Conteúdo da aula em branco"); Validate.isTrue(valor.length() <= TAMANHO_CONTEUDO, "Conteúdo da aula muito longo"); var uri = URI.create(valor); Validate.isTrue("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()), "Conteúdo da aula deve ser uma URL HTTP(S)"); return valor; }
	@Override public Optional<AulaIdentificador> getIdentificador() { return identificador; }
	public ModuloIdentificador getModulo() { return modulo; }
	public String getTitulo() { return titulo; }
	public String getDescricao() { return descricao; }
	public int getDuracaoMinutos() { return duracaoMinutos; }
	public String getConteudo() { return conteudo; }
	public int getPosicao() { return posicao; }
	public SituacaoAula getSituacao() { return situacao; }
	public Aula desativar() { return new Aula(identificador, modulo, titulo, descricao, duracaoMinutos, conteudo, posicao, SituacaoAula.DESATIVADA); }
}

package cesar.edu.cesaredu.dominio.cesaredu.material;

import java.util.Objects;
import java.util.Optional;
import org.apache.commons.lang3.Validate;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Material implements IAgregado<MaterialIdentificador> {
	public static final int TAMANHO_TITULO = 150, TAMANHO_DESCRICAO = 1000, TAMANHO_REFERENCIA = 2048;
	private final Optional<MaterialIdentificador> identificador; private final AulaIdentificador aula; private final String titulo; private final String descricao; private final TipoMaterial tipo; private final String referencia;
	public Material(Optional<MaterialIdentificador> identificador, AulaIdentificador aula, String titulo, String descricao, TipoMaterial tipo, String referencia) {
		this.identificador = Objects.requireNonNull(identificador); this.aula = Objects.requireNonNull(aula); this.titulo = texto(titulo, TAMANHO_TITULO, "Título do material"); this.descricao = texto(descricao, TAMANHO_DESCRICAO, "Descrição do material"); this.tipo = Objects.requireNonNull(tipo); Objects.requireNonNull(referencia, "Referência do material não pode ser nula"); Validate.isTrue(referencia.length() <= TAMANHO_REFERENCIA, "Referência do material muito longa"); EstrategiasReferenciaMaterial.para(tipo).validar(referencia); this.referencia = referencia.trim();
	}
	private static String texto(String valor, int limite, String nome) { Validate.notBlank(valor, "%s em branco", nome); Validate.isTrue(valor.length() <= limite, "%s muito longo", nome); return valor.trim(); }
	@Override public Optional<MaterialIdentificador> getIdentificador() { return identificador; }
	public AulaIdentificador getAula() { return aula; } public String getTitulo() { return titulo; } public String getDescricao() { return descricao; } public TipoMaterial getTipo() { return tipo; } public String getReferencia() { return referencia; }
}

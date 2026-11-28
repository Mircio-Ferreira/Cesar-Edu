package cesar.edu.cesaredu.aplicacao.cesaredu.material;

import java.util.Arrays;
import java.util.Objects;

public final class ArquivoMaterialConteudo {
	private final String nomeOriginal;
	private final String tipoMidia;
	private final byte[] conteudo;
	public ArquivoMaterialConteudo(String nomeOriginal, String tipoMidia, byte[] conteudo) {
		this.nomeOriginal = Objects.requireNonNull(nomeOriginal);
		this.tipoMidia = Objects.requireNonNull(tipoMidia);
		this.conteudo = Arrays.copyOf(Objects.requireNonNull(conteudo), conteudo.length);
	}
	public String getNomeOriginal() { return nomeOriginal; }
	public String getTipoMidia() { return tipoMidia; }
	public byte[] getConteudo() { return Arrays.copyOf(conteudo, conteudo.length); }
}

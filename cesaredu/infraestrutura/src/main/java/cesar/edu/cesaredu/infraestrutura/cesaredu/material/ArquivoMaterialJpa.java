package cesar.edu.cesaredu.infraestrutura.cesaredu.material;

import java.util.Arrays;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity @Table(name = "ARM_ARQUIVO_MATERIAL")
public class ArquivoMaterialJpa {
	@Id @Column(name = "ARM_ID", length = 36) private String identificador = "";
	@Column(name = "ARM_NOME", nullable = false, length = 255) private String nomeOriginal = "";
	@Column(name = "ARM_TIPO_MIDIA", nullable = false, length = 100) private String tipoMidia = "application/octet-stream";
	@Lob @Column(name = "ARM_CONTEUDO", nullable = false) private byte[] conteudo = new byte[0];
	protected ArquivoMaterialJpa() { }
	ArquivoMaterialJpa(String identificador, String nomeOriginal, String tipoMidia, byte[] conteudo) {
		this.identificador = identificador; this.nomeOriginal = nomeOriginal; this.tipoMidia = tipoMidia; this.conteudo = Arrays.copyOf(conteudo, conteudo.length);
	}
	public String getIdentificador() { return identificador; }
	public String getNomeOriginal() { return nomeOriginal; }
	public String getTipoMidia() { return tipoMidia; }
	public byte[] getConteudo() { return Arrays.copyOf(conteudo, conteudo.length); }
}

package cesar.edu.cesaredu.dominio.cesaredu.material;

import java.net.URI;
import java.util.Map;
import java.util.Objects;
import org.apache.commons.lang3.Validate;

public final class EstrategiasReferenciaMaterial {
	private static final EstrategiaReferenciaMaterial URL = referencia -> {
		Validate.notBlank(referencia, "Referência do material em branco");
		var uri = URI.create(referencia);
		Validate.isTrue("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()), "Referência deve ser uma URL HTTP(S)");
	};
	private static final EstrategiaReferenciaMaterial ARQUIVO = referencia -> {
		Validate.notBlank(referencia, "Referência do arquivo em branco");
		Validate.isTrue(!referencia.contains(".."), "Referência de arquivo inválida");
	};
	private static final Map<TipoMaterial, EstrategiaReferenciaMaterial> ESTRATEGIAS = Map.of(
		TipoMaterial.ARQUIVO, ARQUIVO, TipoMaterial.LINK_EXTERNO, URL, TipoMaterial.VIDEO_COMPLEMENTAR, URL);
	private EstrategiasReferenciaMaterial() { }
	public static EstrategiaReferenciaMaterial para(TipoMaterial tipo) { return Objects.requireNonNull(ESTRATEGIAS.get(tipo)); }
}

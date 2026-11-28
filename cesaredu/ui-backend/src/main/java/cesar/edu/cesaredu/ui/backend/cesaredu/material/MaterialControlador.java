package cesar.edu.cesaredu.ui.backend.cesaredu.material;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.ArquivoMaterialConteudo;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.MaterialAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.MaterialArquivoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.MaterialConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.MaterialProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.material.Material;
import cesar.edu.cesaredu.dominio.cesaredu.material.MaterialIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.material.MaterialServico;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.spi.IArquivoMaterialArmazenamento;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "materiais")
public class MaterialControlador extends AgregadoControladorAbstrato<MaterialIdentificador, Material, AgregadoAutorizacoes<Material>, MaterialProjecao, MaterialConsulta> {
	private final MaterialArquivoServico arquivoServico;
	public MaterialControlador(MaterialServico servico, MaterialAplicacaoServico aplicacao,
			IArquivoMaterialArmazenamento armazenamento, AulaServico aulaServico) {
		super(servico, aplicacao);
		this.arquivoServico = new MaterialArquivoServico(armazenamento, aulaServico, servico);
	}
	@PostMapping(value = "arquivos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public Map<String, String> enviarArquivo(@RequestParam AulaIdentificador aula, @RequestParam MultipartFile arquivo) throws IOException {
		var nome = Optional.ofNullable(arquivo.getOriginalFilename()).orElse("material");
		var tipo = Optional.ofNullable(arquivo.getContentType()).orElse(MediaType.APPLICATION_OCTET_STREAM_VALUE);
		var referencia = arquivoServico.armazenar(aula, new ArquivoMaterialConteudo(nome, tipo, arquivo.getBytes()));
		return Map.of("referencia", referencia);
	}
	@GetMapping("{identificador}/arquivo")
	public ResponseEntity<byte[]> baixarArquivo(@org.springframework.web.bind.annotation.PathVariable MaterialIdentificador identificador) {
		var arquivo = arquivoServico.buscar(identificador);
		var disposicao = ContentDisposition.attachment().filename(arquivo.getNomeOriginal(), StandardCharsets.UTF_8).build();
		return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, disposicao.toString())
				.contentType(MediaType.parseMediaType(arquivo.getTipoMidia())).body(arquivo.getConteudo());
	}
}

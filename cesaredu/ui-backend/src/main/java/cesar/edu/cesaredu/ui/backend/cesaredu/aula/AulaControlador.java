package cesar.edu.cesaredu.ui.backend.cesaredu.aula;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cesar.edu.cesaredu.aplicacao.cesaredu.aula.AulaAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.aula.AulaConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.aula.AulaProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.Aula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaAutorizacoes;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "aulas")
public class AulaControlador extends AgregadoControladorAbstrato<AulaIdentificador, Aula, AulaAutorizacoes, AulaProjecao, AulaConsulta> {
	private final AulaServico servico;
	public AulaControlador(AulaServico servico, AulaAplicacaoServico aplicacao) { super(servico, aplicacao); this.servico = servico; }
	@PostMapping("{identificador}/remover")
	public void remover(@PathVariable AulaIdentificador identificador) { servico.remover(identificador); }
}

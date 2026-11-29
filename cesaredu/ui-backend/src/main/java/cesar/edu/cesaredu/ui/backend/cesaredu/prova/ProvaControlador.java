package cesar.edu.cesaredu.ui.backend.cesaredu.prova;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaServico;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "cesaredu/prova")
public class ProvaControlador extends
		AgregadoControladorAbstrato<ProvaIdentificador, Prova, AgregadoAutorizacoes<Prova>, ProvaProjecao, ProvaConsulta> {
	public ProvaControlador(ProvaServico servico, ProvaAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
	}
}

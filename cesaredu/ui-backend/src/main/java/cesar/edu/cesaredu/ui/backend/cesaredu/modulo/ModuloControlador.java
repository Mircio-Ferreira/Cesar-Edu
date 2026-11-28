package cesar.edu.cesaredu.ui.backend.cesaredu.modulo;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cesar.edu.cesaredu.aplicacao.cesaredu.modulo.ModuloAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.modulo.ModuloConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.modulo.ModuloProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.Modulo;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloServico;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "modulos")
public class ModuloControlador extends AgregadoControladorAbstrato<ModuloIdentificador, Modulo, AgregadoAutorizacoes<Modulo>, ModuloProjecao, ModuloConsulta> {
	public ModuloControlador(ModuloServico servico, ModuloAplicacaoServico aplicacao) { super(servico, aplicacao); }
}

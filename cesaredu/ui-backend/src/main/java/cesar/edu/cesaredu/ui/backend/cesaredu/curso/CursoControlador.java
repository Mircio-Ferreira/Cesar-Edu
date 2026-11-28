package cesar.edu.cesaredu.ui.backend.cesaredu.curso;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cesar.edu.cesaredu.aplicacao.cesaredu.curso.CursoAplicacaoServico;
import cesar.edu.cesaredu.aplicacao.cesaredu.curso.CursoConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.curso.CursoProjecao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoAutorizacoes;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "cursos")
public class CursoControlador extends AgregadoControladorAbstrato<CursoIdentificador, Curso, CursoAutorizacoes, CursoProjecao, CursoConsulta> {
	private final CursoServico servico;
	public CursoControlador(CursoServico servico, CursoAplicacaoServico aplicacao) { super(servico, aplicacao); this.servico = servico; }
	@PostMapping("{identificador}/remover")
	public void remover(@PathVariable CursoIdentificador identificador) { servico.remover(identificador); }
}

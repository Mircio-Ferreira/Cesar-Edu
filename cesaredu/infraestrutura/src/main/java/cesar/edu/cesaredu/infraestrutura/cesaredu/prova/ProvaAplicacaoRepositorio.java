package cesar.edu.cesaredu.infraestrutura.cesaredu.prova;

import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import cesar.edu.cesaredu.aplicacao.cesaredu.prova.DesempenhoProvaProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaConsulta;
import cesar.edu.cesaredu.dominio.cesaredu.prova.ProvaIdentificador;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.ProvaProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.prova.spi.IProvaAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public final class ProvaAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<ProvaProjecao, ProvaOrdenacao, ProvaConsulta>
		implements IProvaAplicacaoRepositorio {
	private final ProvaJpaRepositorio repositorioJpa;
	private final ISegurancaServico segurancaServico;

	public ProvaAplicacaoRepositorio(ProvaJpaRepositorio repositorioJpa, ISegurancaServico segurancaServico) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	@Override
	protected Page<ProvaProjecao> pesquisar(ProvaConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		// A RN6 restringe a pesquisa às provas dos cursos do professor autenticado.
		var professor = segurancaServico.getUsuario();
		var cursoTitulo = paraLike(consulta.getCursoTitulo());
		var curso = consulta.getCurso().map(id -> Long.valueOf(id.toString())).orElse(null);
		return repositorioJpa.pesquisar(professor, curso, cursoTitulo, pageable);
	}

	@Override
	public DesempenhoProvaProjecao desempenho(ProvaIdentificador prova) {
		Objects.requireNonNull(prova);

		return repositorioJpa.desempenho(Long.valueOf(prova.toString()));
	}

	@Override
	protected String paraPropriedadeOrdenacao(ProvaOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);

		return switch (ordenacao) {
		case CURSO_TITULO -> "c.titulo";
		case NOTA_CORTE -> "notaCorte";
		};
	}
}

package cesar.edu.cesaredu.infraestrutura.cesaredu.comentario;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.ComentarioProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.comentario.spi.IComentarioAplicacaoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public final class ComentarioAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<ComentarioProjecao, ComentarioOrdenacao, ComentarioConsulta>
		implements IComentarioAplicacaoRepositorio {
	public static final String AULA_OBRIGATORIA = "A aula é obrigatória na pesquisa de comentários";

	private final ComentarioJpaRepositorio repositorioJpa;
	private final ISegurancaServico segurancaServico;

	public ComentarioAplicacaoRepositorio(ComentarioJpaRepositorio repositorioJpa,
			ISegurancaServico segurancaServico) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	@Override
	protected Page<ComentarioProjecao> pesquisar(ComentarioConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		Validate.isTrue(consulta.getAula().isPresent(), AULA_OBRIGATORIA);
		var aula = converter(consulta.getAula().get());
		var pai = consulta.getPai().map(ComentarioAplicacaoRepositorio::converter);
		if (aula.isEmpty() || pai.isPresent() && pai.get().isEmpty()) {
			return Page.empty(pageable);
		}
		var paginaOrdenada = pageable.getSort().isSorted() ? pageable
				: PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
						Sort.by("instante", "identificador"));
		return repositorioJpa.pesquisar(aula.get(), pai.flatMap(valor -> valor).orElse(null),
				segurancaServico.getUsuario(), paginaOrdenada);
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected String paraPropriedadeOrdenacao(ComentarioOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);

		return switch (ordenacao) {
		case INSTANTE -> "instante";
		};
	}
}

package cesar.edu.cesaredu.infraestrutura.cesaredu.aviso;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.AvisoConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.AvisoOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.AvisoProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.aviso.spi.IAvisoAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.Autorizacao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public final class AvisoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<AvisoProjecao, AvisoOrdenacao, AvisoConsulta>
		implements IAvisoAplicacaoRepositorio {
	public static final String TRILHA_OBRIGATORIA = "A trilha é obrigatória na pesquisa de avisos";

	private final AvisoJpaRepositorio repositorioJpa;
	private final ISegurancaServico segurancaServico;

	public AvisoAplicacaoRepositorio(AvisoJpaRepositorio repositorioJpa, ISegurancaServico segurancaServico) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	@Override
	protected Page<AvisoProjecao> pesquisar(AvisoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		Validate.isTrue(consulta.getTrilha().isPresent(), TRILHA_OBRIGATORIA);
		var trilha = converter(consulta.getTrilha().get());
		var usuario = converter(segurancaServico.getUsuario());
		if (trilha.isEmpty() || usuario.isEmpty()) {
			return Page.empty(pageable);
		}
		// Sem ordenação informada, o feed lista do aviso mais recente ao mais antigo.
		var paginaOrdenada = pageable.getSort().isSorted() ? pageable
				: PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
						Sort.by(Sort.Direction.DESC, "instante", "identificador"));
		var gestor = segurancaServico.possuiAutorizacao(Autorizacao.GESTOR.name());
		var servidor = segurancaServico.possuiAutorizacao(Autorizacao.SERVIDOR.name());
		return repositorioJpa.pesquisar(trilha.get(), usuario.get(), gestor, servidor, paginaOrdenada);
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected String paraPropriedadeOrdenacao(AvisoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);

		return switch (ordenacao) {
		case INSTANTE -> "instante";
		};
	}
}

package cesar.edu.cesaredu.infraestrutura.cesaredu.dashboard;

import java.util.List;
import java.util.Objects;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardAuditoria;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardSalvarVisualizacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.DashboardVisualizacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.dashboard.spi.IDashboardAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

@Component
@Primary
public final class DashboardProtegido implements IDashboardAplicacaoRepositorio {
	private static final String SOMENTE_GESTOR_ATIVO = "Somente o gestor ativo pode acessar o dashboard";
	private static final String TRILHA_FORA_DO_ESCOPO = "A trilha não pertence ao gestor autenticado";

	private final DashboardRepositorio repositorioReal;
	private final ISegurancaServico segurancaServico;
	private final UsuarioJpaRepositorio usuarios;
	private final TrilhaDeAprendizagemJpaRepositorio trilhas;

	public DashboardProtegido(DashboardRepositorio repositorioReal, ISegurancaServico segurancaServico,
			UsuarioJpaRepositorio usuarios, TrilhaDeAprendizagemJpaRepositorio trilhas) {
		this.repositorioReal = Objects.requireNonNull(repositorioReal);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
		this.usuarios = Objects.requireNonNull(usuarios);
		this.trilhas = Objects.requireNonNull(trilhas);
	}

	@Override
	public DashboardProjecao consultar(String gestor, DashboardConsulta consulta) {
		var autenticado = autorizar();
		validarTrilha(autenticado, consulta.trilha());
		return repositorioReal.consultar(autenticado, consulta);
	}

	@Override
	public List<DashboardVisualizacao> visualizacoes(String gestor) {
		return repositorioReal.visualizacoes(autorizar());
	}

	@Override
	public DashboardVisualizacao salvar(String gestor, DashboardSalvarVisualizacao visualizacao) {
		var autenticado = autorizar();
		validarTrilha(autenticado, visualizacao.filtros().trilha());
		return repositorioReal.salvar(autenticado, visualizacao);
	}

	@Override
	public List<DashboardAuditoria> auditoria(String gestor) {
		return repositorioReal.auditoria(autorizar());
	}

	private String autorizar() {
		if (!segurancaServico.possuiAutorizacao(Autorizacao.GESTOR.name())) {
			throw new NaoAutorizadoExcecao(SOMENTE_GESTOR_ATIVO);
		}
		var identificador = segurancaServico.getUsuario();
		var gestor = converterIdentificador(identificador);
		var usuario = usuarios.findById(gestor).orElseThrow(() -> new NaoAutorizadoExcecao(SOMENTE_GESTOR_ATIVO));
		if (!usuario.isAtivo() || usuario.getPerfil() != Autorizacao.GESTOR) {
			throw new NaoAutorizadoExcecao(SOMENTE_GESTOR_ATIVO);
		}
		return identificador;
	}

	private void validarTrilha(String gestor, String trilha) {
		if (trilha.isEmpty()) {
			return;
		}
		var identificadorTrilha = converterIdentificador(trilha);
		if (!trilhas.pertenceAoGestor(identificadorTrilha, Long.valueOf(gestor))) {
			throw new NaoAutorizadoExcecao(TRILHA_FORA_DO_ESCOPO);
		}
	}

	private static Long converterIdentificador(String identificador) {
		try {
			return Long.valueOf(identificador);
		} catch (NumberFormatException excecao) {
			throw new NaoAutorizadoExcecao(SOMENTE_GESTOR_ATIVO);
		}
	}
}

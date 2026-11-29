package cesar.edu.cesaredu.infraestrutura.cesaredu.solicitacaoacessotrilha;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SituacaoSolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.infraestrutura.cesaredu.trilha.TrilhaDeAprendizagemJpa;
import cesar.edu.cesaredu.infraestrutura.cesaredu.usuario.UsuarioJpa;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "SAT_SOLICITACAO_ACESSO_TRILHA")
public class SolicitacaoAcessoTrilhaJpa implements IAgregadoJpa<SolicitacaoAcessoTrilha> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "SAT_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "USU_ID", nullable = false)
	private @Nullable UsuarioJpa servidor;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "TDA_ID", nullable = false)
	private @Nullable TrilhaDeAprendizagemJpa trilha;

	@Column(name = "SAT_JUSTIFICATIVA", nullable = false, columnDefinition = "text")
	private String justificativa = "";

	@Enumerated(EnumType.STRING)
	@Column(name = "SAT_SITUACAO", nullable = false, length = 20)
	private SituacaoSolicitacaoAcessoTrilha situacao = SituacaoSolicitacaoAcessoTrilha.PENDENTE;

	@Column(name = "SAT_PARECER", columnDefinition = "text")
	private @Nullable String parecer;

	protected SolicitacaoAcessoTrilhaJpa() {
	}

	SolicitacaoAcessoTrilhaJpa(@Nullable Long identificador, UsuarioJpa servidor, TrilhaDeAprendizagemJpa trilha,
			String justificativa, SituacaoSolicitacaoAcessoTrilha situacao, @Nullable String parecer) {
		this.identificador = identificador;
		this.servidor = Objects.requireNonNull(servidor);
		this.trilha = Objects.requireNonNull(trilha);
		this.justificativa = Objects.requireNonNull(justificativa);
		this.situacao = Objects.requireNonNull(situacao);
		this.parecer = parecer;
	}

	public Long getIdentificador() {
		return Objects.requireNonNull(identificador);
	}

	public UsuarioJpa getServidor() {
		return Objects.requireNonNull(servidor);
	}

	public TrilhaDeAprendizagemJpa getTrilha() {
		return Objects.requireNonNull(trilha);
	}

	public String getJustificativa() {
		return justificativa;
	}

	public SituacaoSolicitacaoAcessoTrilha getSituacao() {
		return situacao;
	}

	public @Nullable String getParecer() {
		return parecer;
	}
}

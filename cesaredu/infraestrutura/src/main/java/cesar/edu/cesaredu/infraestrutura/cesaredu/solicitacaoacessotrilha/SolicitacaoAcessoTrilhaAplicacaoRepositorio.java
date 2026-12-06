package cesar.edu.cesaredu.infraestrutura.cesaredu.solicitacaoacessotrilha;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaPendenteProjecao;
import cesar.edu.cesaredu.aplicacao.cesaredu.solicitacaoacessotrilha.spi.ISolicitacaoAcessoTrilhaAplicacaoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilha;
import jakarta.persistence.EntityManager;

/** Consulta os nomes do servidor, da trilha solicitada e de todas as matrículas de origem ainda ativas. */
@Component
public class SolicitacaoAcessoTrilhaAplicacaoRepositorio
		implements ISolicitacaoAcessoTrilhaAplicacaoRepositorio {
	private final EntityManager entityManager;

	public SolicitacaoAcessoTrilhaAplicacaoRepositorio(EntityManager entityManager) {
		this.entityManager = Objects.requireNonNull(entityManager);
	}

	@Override
	@Transactional(readOnly = true)
	public List<SolicitacaoAcessoTrilhaPendenteProjecao> detalharPendentes(
			List<SolicitacaoAcessoTrilha> solicitacoes) {
		Objects.requireNonNull(solicitacoes);
		return solicitacoes.stream().map(this::detalhar).toList();
	}

	private SolicitacaoAcessoTrilhaPendenteProjecao detalhar(SolicitacaoAcessoTrilha solicitacao) {
		var servidor = solicitacao.getServidor().toString();
		var trilha = solicitacao.getTrilha().toString();
		var cabecalho = (Object[]) entityManager.createNativeQuery("""
				select u.USU_NOME, t.TDA_NOME
				  from USU_USUARIO u
				 cross join TDA_TRILHA_APRENDIZAGEM t
				 where u.USU_ID = :servidor
				   and t.TDA_ID = :trilha
				""").setParameter("servidor", Long.valueOf(servidor)).setParameter("trilha", Long.valueOf(trilha))
				.getSingleResult();

		@SuppressWarnings("unchecked")
		var resultados = (List<Object>) entityManager.createNativeQuery("""
				select distinct t.TDA_NOME
				  from MTR_MATRICULA_TRILHA m
				  join TDA_TRILHA_APRENDIZAGEM t on t.TDA_ID = m.TDA_ID
				 where m.USU_ID = :servidor
				   and m.MTR_ATIVA = true
				 order by t.TDA_NOME
				""").setParameter("servidor", Long.valueOf(servidor)).getResultList();
		var areas = resultados.stream().map(Objects::toString).toList();

		return new SolicitacaoAcessoTrilhaPendenteProjecao(
				solicitacao.getIdentificador().orElseThrow().toString(), servidor, Objects.toString(cabecalho[0]), areas,
				trilha, Objects.toString(cabecalho[1]), solicitacao.getJustificativa());
	}
}

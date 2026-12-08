package cesar.edu.cesaredu.ui.backend.demonstracao;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Enche de dados o dashboard do gestor da trilha {@code atendimento}: servidores e cursos a mais, doze meses de
 * matrículas, aulas concluídas, provas, avaliações e acessos, para que todos os gráficos tenham o que mostrar na
 * apresentação. O SQL fica em {@code dashboard-demonstracao.sql} e usa os logins de {@code CONTAS-DE-SERVIDORES.md}.
 *
 * <p>Roda depois das cargas de {@link ServidoresDemonstracaoInicializador} e {@link DadosDemonstracaoInicializador},
 * numa transação, e usa a visualização salva do gestor como marcador: reiniciar com um banco persistente não duplica
 * nada. Se a conta {@code gestor-atendimento} não existir, não faz nada.
 */
@Component
@Order(30)
public final class DashboardDemonstracaoInicializador implements ApplicationRunner {
	private static final String SCRIPT = "demonstracao/dashboard-demonstracao.sql";
	private static final String MARCADOR = "Demonstração - painel de gráficos";
	private static final String GESTOR = "gestor-atendimento";

	private final boolean ativa;
	private final DataSource fonteDeDados;
	private final JdbcTemplate jdbc;
	private final TransactionTemplate transacao;

	public DashboardDemonstracaoInicializador(
			@Value("${cesaredu.demonstracao.dashboard.ativa:false}") boolean ativa, DataSource fonteDeDados,
			JdbcTemplate jdbc, TransactionTemplate transacao) {
		this.ativa = ativa;
		this.fonteDeDados = Objects.requireNonNull(fonteDeDados);
		this.jdbc = Objects.requireNonNull(jdbc);
		this.transacao = Objects.requireNonNull(transacao);
	}

	@Override
	public void run(ApplicationArguments argumentos) {
		if (!ativa) {
			return;
		}
		transacao.executeWithoutResult(status -> {
			if (gestorExiste() && !cargaJaExecutada()) {
				executarScript();
			}
		});
	}

	private boolean gestorExiste() {
		return contar("select count(*) from USU_USUARIO where USU_EMAIL_CONTATO = ?", GESTOR) > 0;
	}

	private boolean cargaJaExecutada() {
		return contar("select count(*) from DGC_DASHBOARD_CONFIGURACAO where DGC_NOME = ?", MARCADOR) > 0;
	}

	private int contar(String consulta, String parametro) {
		var quantidade = jdbc.queryForObject(consulta, Integer.class, parametro);
		return quantidade == null ? 0 : quantidade;
	}

	private void executarScript() {
		var conexao = DataSourceUtils.getConnection(fonteDeDados);
		try {
			var recurso = new EncodedResource(new ClassPathResource(SCRIPT), StandardCharsets.UTF_8);
			ScriptUtils.executeSqlScript(conexao, recurso, false, false, ScriptUtils.DEFAULT_COMMENT_PREFIX,
					ScriptUtils.DEFAULT_STATEMENT_SEPARATOR, ScriptUtils.DEFAULT_BLOCK_COMMENT_START_DELIMITER,
					ScriptUtils.DEFAULT_BLOCK_COMMENT_END_DELIMITER);
		} finally {
			DataSourceUtils.releaseConnection(conexao, fonteDeDados);
		}
	}
}

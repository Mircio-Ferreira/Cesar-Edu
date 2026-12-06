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
 * Executa a carga de atividades que complementa as contas e os cursos criados por
 * {@link ServidoresDemonstracaoInicializador}. O arquivo SQL usa os logins de
 * {@code CONTAS-DE-SERVIDORES.md} para localizar as entidades, sem depender dos identificadores gerados pelo banco.
 *
 * <p>A carga roda depois da criação das contas, dentro de uma transação, e usa a visualização salva do gestor de
 * atendimento como marcador. Dessa forma, reiniciar a aplicação com um banco persistente não duplica os registros.
 */
@Component
@Order(20)
public final class DadosDemonstracaoInicializador implements ApplicationRunner {
	private static final String SCRIPT = "demonstracao/dados-demonstracao.sql";
	private static final String MARCADOR = "Demonstração - visão geral";

	private final boolean ativa;
	private final DataSource fonteDeDados;
	private final JdbcTemplate jdbc;
	private final TransactionTemplate transacao;

	public DadosDemonstracaoInicializador(
			@Value("${cesaredu.demonstracao.dados.ativa:${cesaredu.demonstracao.servidores.ativa:false}}") boolean ativa,
			DataSource fonteDeDados, JdbcTemplate jdbc, TransactionTemplate transacao) {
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
			if (cargaJaExecutada()) {
				return;
			}
			validarContasBase();
			executarScript();
		});
	}

	private boolean cargaJaExecutada() {
		var quantidade = jdbc.queryForObject("""
				select count(*)
				  from DGC_DASHBOARD_CONFIGURACAO
				 where DGC_NOME = ?
				""", Integer.class, MARCADOR);
		return quantidade != null && quantidade > 0;
	}

	private void validarContasBase() {
		var quantidade = jdbc.queryForObject("""
				select count(*)
				  from USU_USUARIO
				 where USU_EMAIL_CONTATO like 'gestor-%'
				    or USU_EMAIL_CONTATO like 'professor-%'
				    or USU_EMAIL_CONTATO like 'servidor-%'
				""", Integer.class);
		if (quantidade == null || quantidade != ServidoresDemonstracaoInicializador.TRILHAS.size() * 3) {
			throw new IllegalStateException("A carga de demonstração exige as 18 contas de CONTAS-DE-SERVIDORES.md");
		}
	}

	private void executarScript() {
		var conexao = DataSourceUtils.getConnection(fonteDeDados);
		try {
			var recurso = new EncodedResource(new ClassPathResource(SCRIPT), StandardCharsets.UTF_8);
			ScriptUtils.executeSqlScript(conexao, recurso, false, false,
					ScriptUtils.DEFAULT_COMMENT_PREFIX, ScriptUtils.DEFAULT_STATEMENT_SEPARATOR,
					ScriptUtils.DEFAULT_BLOCK_COMMENT_START_DELIMITER, ScriptUtils.DEFAULT_BLOCK_COMMENT_END_DELIMITER);
		} finally {
			DataSourceUtils.releaseConnection(conexao, fonteDeDados);
		}
	}
}

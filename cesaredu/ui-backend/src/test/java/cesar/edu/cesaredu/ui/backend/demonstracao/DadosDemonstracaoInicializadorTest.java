package cesar.edu.cesaredu.ui.backend.demonstracao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import cesar.edu.cesaredu.BackendAplicacao;

@SpringBootTest(classes = BackendAplicacao.class, properties = {
		"cesaredu.contas-fixas.ativa=false",
		"cesaredu.demonstracao.servidores.ativa=true",
		"cesaredu.demonstracao.dados.ativa=true"
})
class DadosDemonstracaoInicializadorTest {
	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private DadosDemonstracaoInicializador inicializador;

	@Test
	void criaCenarioCompletoDasContasDocumentadasSemDuplicar() {
		assertEquals(18, contar("""
				select count(*) from USU_USUARIO
				 where USU_EMAIL_CONTATO like 'gestor-%'
				    or USU_EMAIL_CONTATO like 'professor-%'
				    or USU_EMAIL_CONTATO like 'servidor-%'
				"""));
		assertEquals(54, contar("""
				select count(*) from USU_USUARIO
				 where USU_EMAIL_CONTATO like 'gestor-%'
				    or USU_EMAIL_CONTATO like 'professor-%'
				    or USU_EMAIL_CONTATO like 'servidor-%'
				    or USU_EMAIL_CONTATO like '%@demo.cesaredu.local'
				"""));
		assertEquals(42, contar("select count(*) from USU_USUARIO where USU_PERFIL = 'SERVIDOR'"));
		assertEquals("Helena Martins", nome("gestor-atendimento"));
		assertEquals("Ana Beatriz Souza", nome("servidor-atendimento"));
		assertEquals(42, contar("select count(*) from MTC_MATRICULA_CURSO"));
		assertEquals(168, contar("select count(*) from PRA_PROGRESSO_AULA"));
		assertEquals(114, contar("select count(*) from LES_LOG_ESTUDO"));
		assertEquals(12, contar("select count(*) from CER_CERTIFICADO"));
		assertEquals(30, contar("select count(*) from TEN_TENTATIVA_PROVA"));
		assertEquals(90, contar("select count(*) from RTP_RESPOSTA_TENTATIVA"));
		assertEquals(18, contar("select count(*) from AVC_AVALIACAO_CURSO"));
		assertEquals(6, contar("select count(*) from RAC_RESUMO_AVALIACAO_CURSO"));
		assertEquals(84, contar("select count(*) from COM_COMENTARIO"));
		assertEquals(3, contar("select count(*) from SAT_SOLICITACAO_ACESSO_TRILHA"));
		assertEquals(43, contar("select count(*) from MTR_MATRICULA_TRILHA"));
		assertEquals(45, contar("select count(*) from NOT_NOTIFICACAO"));
		assertEquals(6, contar("select count(*) from DGC_DASHBOARD_CONFIGURACAO"));
		assertEquals(6, contar("select count(*) from DGL_DASHBOARD_LOG_CONSULTA"));
		assertEquals(100, percentual("servidor-atendimento"));
		assertEquals(0, percentual("elisa.santos@demo.cesaredu.local"));

		inicializador.run(new DefaultApplicationArguments());

		assertEquals(42, contar("select count(*) from MTC_MATRICULA_CURSO"));
		assertEquals(84, contar("select count(*) from COM_COMENTARIO"));
		assertEquals(6, contar("select count(*) from DGC_DASHBOARD_CONFIGURACAO"));
	}

	private String nome(String login) {
		return jdbc.queryForObject("select USU_NOME from USU_USUARIO where USU_EMAIL_CONTATO = ?", String.class,
				login);
	}

	private int percentual(String login) {
		return jdbc.queryForObject("""
				select m.MTC_PERCENTUAL_CONCLUSAO
				  from MTC_MATRICULA_CURSO m
				  join USU_USUARIO u on cast(u.USU_ID as varchar) = m.MTC_SERVIDOR
				 where u.USU_EMAIL_CONTATO = ?
				""", Integer.class, login);
	}

	private int contar(String consulta) {
		return jdbc.queryForObject(consulta, Integer.class);
	}
}

package cesar.edu.cesaredu.ui.backend.demonstracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import cesar.edu.cesaredu.BackendAplicacao;

@SpringBootTest(classes = BackendAplicacao.class, properties = {
		"cesaredu.contas-fixas.ativa=false",
		"cesaredu.demonstracao.servidores.ativa=true",
		"cesaredu.demonstracao.dados.ativa=true",
		"cesaredu.demonstracao.dashboard.ativa=true"
})
class DashboardDemonstracaoInicializadorTest {
	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private DashboardDemonstracaoInicializador inicializador;

	@Autowired
	private WebApplicationContext contexto;

	@Test
	void enchePainelDoGestorDeAtendimentoSemDuplicar() throws Exception {
		assertEquals(43, contar("""
				select count(*) from MTR_MATRICULA_TRILHA m join TDA_TRILHA_APRENDIZAGEM t on t.TDA_ID = m.TDA_ID
				 where t.TDA_NOME = 'atendimento'"""));
		assertEquals(7, contar("""
				select count(*) from CUR_CURSO c join USU_USUARIO p on cast(p.USU_ID as varchar) = c.CUR_PROFESSOR
				 where p.USU_EMAIL_CONTATO = 'professor-atendimento'"""));
		assertEquals(1, contar("select count(*) from DGC_DASHBOARD_CONFIGURACAO where DGC_NOME = 'Demonstração - painel de gráficos'"));
		var matriculas = contar("select count(*) from MTC_MATRICULA_CURSO");
		var progresso = contar("select count(*) from PRA_PROGRESSO_AULA");

		inicializador.run(new DefaultApplicationArguments());

		assertEquals(matriculas, contar("select count(*) from MTC_MATRICULA_CURSO"));
		assertEquals(progresso, contar("select count(*) from PRA_PROGRESSO_AULA"));

		var mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
		var resposta = mvc.perform(MockMvcRequestBuilders.get("/backend/cesaredu/dashboard")
				.param("trilha", "").param("curso", "").param("periodo", "todos").param("status", "")
				.with(httpBasic("gestor-atendimento", "gestor-atendimento"))).andReturn().getResponse();
		assertEquals(200, resposta.getStatus(), resposta.getContentAsString());
		assertTrue(resposta.getContentAsString().contains("\"evolucao\""));
	}

	private int contar(String consulta) {
		return jdbc.queryForObject(consulta, Integer.class);
	}
}

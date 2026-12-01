package cesar.edu.cesaredu.ui.backend.demonstracao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import cesar.edu.cesaredu.BackendAplicacao;

/** Os dados de demonstração do professor: criados na partida, com o domínio válido, e sem duplicar ao reiniciar. */
@SpringBootTest(classes = BackendAplicacao.class, properties = "cesaredu.demonstracao.professor.ativa=true")
class ProfessorDemonstracaoInicializadorTest {
	@Autowired
	private JdbcTemplate jdbc;
	@Autowired
	private ProfessorDemonstracaoInicializador inicializador;

	private int contar(String sql, Object... parametros) {
		return jdbc.queryForObject(sql, Integer.class, parametros);
	}

	@Test
	void criaOsCursosDoPrototipoComModulosAulasMateriaisProvaEComentarios() {
		assertEquals(4, contar("select count(*) from CUR_CURSO where CUR_PROFESSOR = 'professor'"));
		var atendimento = jdbc.queryForObject("select CUR_ID from CUR_CURSO where CUR_TITULO = 'Atendimento ao Cidadão'",
				Long.class);
		assertEquals(3, contar("select count(*) from MOD_MODULO where CUR_ID = ?", atendimento));
		assertEquals(9, contar("select count(*) from AUL_AULA a join MOD_MODULO m on a.MOD_ID = m.MOD_ID where m.CUR_ID = ?",
				atendimento));
		assertEquals(4, contar("select count(*) from MAT_MATERIAL"));
		assertEquals(3, contar("select count(*) from ARM_ARQUIVO_MATERIAL"));
		assertEquals(70, contar("select PRO_NOTA_CORTE from PRO_PROVA where CUR_ID = ?", atendimento));
		assertEquals(3, contar("select count(*) from COM_COMENTARIO"));
		assertEquals("ARQUIVADO", jdbc.queryForObject(
				"select CUR_SITUACAO from CUR_CURSO where CUR_TITULO = 'Redação Oficial (2024)'", String.class));
		assertEquals("RASCUNHO", jdbc.queryForObject(
				"select CUR_SITUACAO from CUR_CURSO where CUR_TITULO = 'Licitações e Contratos'", String.class));
	}

	@Test
	void reiniciarNaoDuplicaOsDados() throws Exception {
		inicializador.run(new DefaultApplicationArguments());

		assertEquals(4, contar("select count(*) from CUR_CURSO where CUR_PROFESSOR = 'professor'"));
	}
}

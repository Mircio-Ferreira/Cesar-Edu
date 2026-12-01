package cesar.edu.cesaredu.infraestrutura.cesaredu.curso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import cesar.edu.cesaredu.aplicacao.cesaredu.curso.CursoConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.curso.CursoOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.MaterialConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.MaterialOrdenacao;
import cesar.edu.cesaredu.aplicacao.cesaredu.modulo.ModuloConsulta;
import cesar.edu.cesaredu.aplicacao.cesaredu.modulo.ModuloOrdenacao;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.infraestrutura.cesaredu.material.MaterialAplicacaoRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.material.MaterialJpaRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.modulo.ModuloAplicacaoRepositorio;
import cesar.edu.cesaredu.infraestrutura.cesaredu.modulo.ModuloJpaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import jakarta.persistence.EntityManager;

/**
 * Lado de leitura das telas do professor: contagens, carga horária e tamanho do arquivo nas projeções de curso, módulo e
 * material. Os dados entram por SQL, porque os construtores das entidades JPA pertencem aos pacotes de cada agregado.
 */
@DataJpaTest
class ConteudoAplicacaoRepositorioTest {
	@Autowired
	private CursoJpaRepositorio cursos;
	@Autowired
	private ModuloJpaRepositorio modulos;
	@Autowired
	private MaterialJpaRepositorio materiais;
	@Autowired
	private EntityManager entityManager;

	private CursoAplicacaoRepositorio repositorioCursos;
	private ModuloAplicacaoRepositorio repositorioModulos;
	private MaterialAplicacaoRepositorio repositorioMateriais;

	@BeforeEach
	void configurar() {
		repositorioCursos = new CursoAplicacaoRepositorio(cursos, new ISegurancaServico() {
			@Override
			public String getUsuario() {
				return "professor";
			}

			@Override
			public List<String> getAutorizacoes() {
				return List.of("PROFESSOR");
			}
		});
		repositorioModulos = new ModuloAplicacaoRepositorio(modulos);
		repositorioMateriais = new MaterialAplicacaoRepositorio(materiais);
	}

	private long inserir(String sql, Object... parametros) {
		var consulta = entityManager.createNativeQuery(sql);
		for (var i = 0; i < parametros.length; i++) {
			consulta.setParameter(i + 1, parametros[i]);
		}
		consulta.executeUpdate();
		return 0;
	}

	private long ultimo(String coluna, String tabela) {
		return Long.parseLong(entityManager.createNativeQuery("select max(" + coluna + ") from " + tabela)
				.getSingleResult().toString());
	}

	private long inserirCurso(String titulo, String professor) {
		inserir("insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR) values (?, 'Descrição', 'PUBLICADO', ?)",
				titulo, professor);
		return ultimo("CUR_ID", "CUR_CURSO");
	}

	private long inserirModulo(long curso, int posicao) {
		inserir("insert into MOD_MODULO (CUR_ID, MOD_TITULO, MOD_DESCRICAO, MOD_POSICAO) values (?, 'Módulo', 'Descrição', ?)",
				curso, posicao);
		return ultimo("MOD_ID", "MOD_MODULO");
	}

	private long inserirAula(long modulo, int posicao, int minutos, String situacao) {
		inserir("insert into AUL_AULA (MOD_ID, AUL_TITULO, AUL_DESCRICAO, AUL_DURACAO_MINUTOS, AUL_CONTEUDO, AUL_POSICAO, AUL_SITUACAO) "
				+ "values (?, 'Aula', 'Descrição', ?, 'https://exemplo.com/aula', ?, ?)", modulo, minutos, posicao, situacao);
		return ultimo("AUL_ID", "AUL_AULA");
	}

	private static CursoConsulta consultaCursos(Optional<CursoIdentificador> identificador) {
		return new CursoConsulta(Optional.of(CursoOrdenacao.TITULO), Optional.of(false), Optional.empty(),
				Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), identificador);
	}

	@Test
	void cursoTrazModulosAulasAtivasCargaHorariaEAlunos() {
		var curso = inserirCurso("Atendimento ao Cidadão", "professor");
		var modulo1 = inserirModulo(curso, 1);
		var modulo2 = inserirModulo(curso, 2);
		inserirAula(modulo1, 1, 12, "ATIVA");
		inserirAula(modulo1, 2, 18, "ATIVA");
		inserirAula(modulo2, 1, 30, "DESATIVADA");
		inserir("insert into MTC_MATRICULA_CURSO (CUR_ID, MTC_SERVIDOR, MTC_SITUACAO, MTC_PERCENTUAL_CONCLUSAO) values (?, 'servidor', 'ATIVA', 0)", curso);
		inserirCurso("De outro professor", "outro");

		var resultado = repositorioCursos.pesquisar(consultaCursos(Optional.empty()));

		assertEquals(1, resultado.getTotal());
		var projecao = resultado.getProjecoes().get(0);
		assertEquals(2L, projecao.getQuantidadeModulos());
		assertEquals(2L, projecao.getQuantidadeAulas());
		assertEquals(30L, projecao.getDuracaoMinutos());
		assertEquals(1L, projecao.getQuantidadeAlunos());
	}

	@Test
	void cursoSemConteudoTemContagensZeradas() {
		inserirCurso("Vazio", "professor");

		var projecao = repositorioCursos.pesquisar(consultaCursos(Optional.empty())).getProjecoes().get(0);

		assertEquals(0L, projecao.getQuantidadeModulos());
		assertEquals(0L, projecao.getQuantidadeAulas());
		assertEquals(0L, projecao.getDuracaoMinutos());
		assertEquals(0L, projecao.getQuantidadeAlunos());
	}

	@Test
	void pesquisaCursoPeloIdentificador() {
		inserirCurso("Primeiro", "professor");
		var segundo = inserirCurso("Segundo", "professor");

		var resultado = repositorioCursos
				.pesquisar(consultaCursos(Optional.of(new CursoIdentificador(Long.toString(segundo)))));

		assertEquals(1, resultado.getTotal());
		assertEquals("Segundo", resultado.getProjecoes().get(0).getTitulo());
	}

	@Test
	void moduloTrazAulasAtivasECargaHoraria() {
		var curso = inserirCurso("Curso", "professor");
		var modulo = inserirModulo(curso, 1);
		var vazio = inserirModulo(curso, 2);
		inserirAula(modulo, 1, 15, "ATIVA");
		inserirAula(modulo, 2, 20, "ATIVA");
		inserirAula(modulo, 3, 99, "DESATIVADA");

		var consulta = new ModuloConsulta(Optional.of(ModuloOrdenacao.POSICAO), Optional.of(false), Optional.empty(),
				Optional.empty(), Optional.of(new CursoIdentificador(Long.toString(curso))), Optional.empty());
		var projecoes = repositorioModulos.pesquisar(consulta).getProjecoes();

		assertEquals(2, projecoes.size());
		assertEquals(2L, projecoes.get(0).getQuantidadeAulas());
		assertEquals(35L, projecoes.get(0).getDuracaoMinutos());
		assertEquals(0L, projecoes.get(1).getQuantidadeAulas());
		assertEquals(0L, projecoes.get(1).getDuracaoMinutos());
		assertEquals(vazio, projecoes.get(1).getIdentificador());
	}

	@Test
	void materialDeArquivoTrazNomeETamanhoELinkNaoTraz() {
		var curso = inserirCurso("Curso", "professor");
		var aula = inserirAula(inserirModulo(curso, 1), 1, 10, "ATIVA");
		inserir("insert into ARM_ARQUIVO_MATERIAL (ARM_ID, ARM_NOME, ARM_TIPO_MIDIA, ARM_CONTEUDO) values ('arq-1', 'guia.pdf', 'application/pdf', ?)",
				new byte[] { 1, 2, 3, 4, 5 });
		inserir("insert into MAT_MATERIAL (AUL_ID, MAT_TITULO, MAT_DESCRICAO, MAT_TIPO, MAT_REFERENCIA) values (?, 'Guia', 'D', 'ARQUIVO', 'arq-1')",
				aula);
		inserir("insert into MAT_MATERIAL (AUL_ID, MAT_TITULO, MAT_DESCRICAO, MAT_TIPO, MAT_REFERENCIA) values (?, 'Portal', 'D', 'LINK_EXTERNO', 'https://exemplo.com')",
				aula);

		var consulta = new MaterialConsulta(Optional.of(MaterialOrdenacao.TITULO), Optional.of(false), Optional.empty(),
				Optional.empty(), Optional.of(new cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador(Long.toString(aula))),
				Optional.empty(), Optional.empty());
		var projecoes = repositorioMateriais.pesquisar(consulta).getProjecoes();

		assertEquals(2, projecoes.size());
		assertEquals("Guia", projecoes.get(0).getTitulo());
		assertEquals("guia.pdf", projecoes.get(0).getNomeArquivo());
		assertEquals(5L, projecoes.get(0).getTamanhoBytes());
		assertNull(projecoes.get(1).getNomeArquivo());
		assertNull(projecoes.get(1).getTamanhoBytes());
	}
}

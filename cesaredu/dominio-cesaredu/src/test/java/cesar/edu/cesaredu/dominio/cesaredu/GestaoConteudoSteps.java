package cesar.edu.cesaredu.dominio.cesaredu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.aula.Aula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaServico;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.spi.IAulaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoServico;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.spi.ICursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.material.Material;
import cesar.edu.cesaredu.dominio.cesaredu.material.MaterialIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.material.MaterialServico;
import cesar.edu.cesaredu.dominio.cesaredu.material.TipoMaterial;
import cesar.edu.cesaredu.dominio.cesaredu.material.spi.IMaterialRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.Modulo;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.ModuloServico;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.spi.IModuloRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class GestaoConteudoSteps {
	private static final CursoIdentificador CURSO_ID = new CursoIdentificador("1");
	private static final ModuloIdentificador MODULO_ID = new ModuloIdentificador("2");
	private static final AulaIdentificador AULA_ID = new AulaIdentificador("3");
	private static final MaterialIdentificador MATERIAL_ID = new MaterialIdentificador("4");
	private static final String PROFESSOR = "professor";

	private ISegurancaServico seguranca;
	private ICursoRepositorio cursoRepositorio;
	private IModuloRepositorio moduloRepositorio;
	private IAulaRepositorio aulaRepositorio;
	private IMaterialRepositorio materialRepositorio;
	private CursoServico cursoServico;
	private ModuloServico moduloServico;
	private AulaServico aulaServico;
	private MaterialServico materialServico;
	private String regra = "";
	private RuntimeException falha;

	@Before
	public void iniciar() {
		seguranca = mock(ISegurancaServico.class);
		cursoRepositorio = mock(ICursoRepositorio.class);
		moduloRepositorio = mock(IModuloRepositorio.class);
		aulaRepositorio = mock(IAulaRepositorio.class);
		materialRepositorio = mock(IMaterialRepositorio.class);
		cursoServico = new CursoServico(seguranca, cursoRepositorio);
		moduloServico = new ModuloServico(seguranca, moduloRepositorio, cursoServico);
		aulaServico = new AulaServico(seguranca, aulaRepositorio, moduloRepositorio, moduloServico);
		materialServico = new MaterialServico(seguranca, materialRepositorio, aulaServico);
		configurarProfessor(PROFESSOR);
		when(moduloRepositorio.existePosicao(any(), anyInt(), any())).thenReturn(false);
		when(aulaRepositorio.existePosicao(any(), anyInt(), any())).thenReturn(false);
		falha = null;
	}

	@Dado("que a regra {string} está preparada")
	public void prepararRegra(String nome) {
		regra = nome;
		switch (regra) {
			case "curso-consultar-servidor" -> configurarServidorComAcesso();
			case "curso-atualizar-outro-professor" -> { configurarProfessor("outro"); configurarCursoProprio(); }
			case "curso-atualizar-gestor" -> { configurarGestor(); configurarCursoProprio(); }
			case "curso-remover-com-historico" -> { configurarCursoProprio(); when(cursoRepositorio.possuiHistorico(CURSO_ID)).thenReturn(true); }
			case "modulo-criar", "modulo-atualizar", "modulo-excluir-com-aulas", "aula-criar", "aula-atualizar", "aula-remover-com-progresso", "material-criar", "material-atualizar", "material-excluir" -> configurarCursoProprio();
			case "modulo-consultar-servidor", "aula-consultar-servidor", "material-consultar-servidor" -> configurarServidorComAcesso();
			default -> { }
		}
		if (regra.startsWith("modulo-") && !regra.equals("modulo-criar")) configurarModulo();
		if ((regra.startsWith("aula-") && !regra.equals("aula-criar")) || regra.startsWith("material-")) configurarModulo();
		if (regra.startsWith("material-") || regra.equals("aula-remover-com-progresso") || regra.equals("aula-atualizar")) configurarAula();
		if (regra.equals("material-atualizar") || regra.equals("material-excluir") || regra.equals("material-consultar-servidor")) configurarMaterial();
		if (regra.equals("modulo-excluir-com-aulas")) when(moduloRepositorio.existeAula(MODULO_ID)).thenReturn(true);
		if (regra.equals("aula-remover-com-progresso")) when(aulaRepositorio.possuiProgresso(AULA_ID)).thenReturn(true);
	}

	@Quando("executo a operação da regra")
	public void executarRegra() {
		try {
			switch (regra) {
				case "curso-criar" -> cursoServico.incluir(curso(Optional.empty(), PROFESSOR, SituacaoCurso.RASCUNHO));
				case "curso-consultar-servidor" -> cursoServico.buscar(CURSO_ID);
				case "curso-atualizar-outro-professor" -> cursoServico.alterar(curso(Optional.of(CURSO_ID), PROFESSOR, SituacaoCurso.PUBLICADO));
				case "curso-atualizar-gestor" -> cursoServico.alterar(curso(Optional.of(CURSO_ID), PROFESSOR, SituacaoCurso.PUBLICADO));
				case "curso-remover-com-historico" -> cursoServico.remover(CURSO_ID);
				case "modulo-criar" -> moduloServico.incluir(modulo(Optional.empty(), 1));
				case "modulo-consultar-servidor" -> moduloServico.buscar(MODULO_ID);
				case "modulo-atualizar" -> moduloServico.alterar(modulo(Optional.of(MODULO_ID), 2));
				case "modulo-excluir-com-aulas" -> moduloServico.excluir(MODULO_ID);
				case "aula-criar" -> { configurarModulo(); aulaServico.incluir(aula(Optional.empty(), 1, SituacaoAula.ATIVA)); }
				case "aula-consultar-servidor" -> { configurarAula(); aulaServico.buscar(AULA_ID); }
				case "aula-atualizar" -> aulaServico.alterar(aula(Optional.of(AULA_ID), 2, SituacaoAula.ATIVA));
				case "aula-remover-com-progresso" -> aulaServico.remover(AULA_ID);
				case "material-criar" -> { configurarModulo(); configurarAula(); materialServico.incluir(material(Optional.empty(), "https://cesar.school/material.pdf")); }
				case "material-consultar-servidor" -> materialServico.buscar(MATERIAL_ID);
				case "material-atualizar" -> materialServico.alterar(material(Optional.of(MATERIAL_ID), "https://cesar.school/novo.pdf"));
				case "material-excluir" -> materialServico.excluir(MATERIAL_ID);
				default -> throw new IllegalArgumentException("Regra de teste desconhecida: " + regra);
			}
		} catch (RuntimeException excecao) {
			falha = excecao;
		}
	}

	@Então("a regra deve produzir {string}")
	public void verificarResultado(String resultado) {
		switch (resultado) {
			case "sucesso" -> { assertNull(falha); verificarOperacaoPersistida(); }
			case "negado" -> assertInstanceOf(NaoAutorizadoExcecao.class, falha);
			case "bloqueado" -> { assertInstanceOf(IllegalStateException.class, falha); verify(moduloRepositorio, never()).excluir(MODULO_ID); }
			case "arquivado" -> { assertNull(falha); var captor = org.mockito.ArgumentCaptor.forClass(Curso.class); verify(cursoRepositorio).alterar(captor.capture()); assertEquals(SituacaoCurso.ARQUIVADO, captor.getValue().getSituacao()); verify(cursoRepositorio, never()).excluir(CURSO_ID); }
			case "desativada" -> { assertNull(falha); var captor = org.mockito.ArgumentCaptor.forClass(Aula.class); verify(aulaRepositorio).alterar(captor.capture()); assertEquals(SituacaoAula.DESATIVADA, captor.getValue().getSituacao()); verify(aulaRepositorio, never()).excluir(AULA_ID); }
			case "excluido" -> { assertNull(falha); verify(materialRepositorio).excluir(MATERIAL_ID); }
			default -> throw new IllegalArgumentException("Resultado desconhecido: " + resultado);
		}
	}

	private void verificarOperacaoPersistida() {
		switch (regra) {
			case "curso-criar" -> verify(cursoRepositorio).incluir(any(Curso.class));
			case "curso-consultar-servidor" -> verify(cursoRepositorio, atLeastOnce()).buscarPorIdentificador(CURSO_ID);
			case "curso-atualizar-gestor" -> verify(cursoRepositorio).alterar(any(Curso.class));
			case "modulo-criar" -> verify(moduloRepositorio).incluir(any(Modulo.class));
			case "modulo-consultar-servidor" -> verify(moduloRepositorio, atLeastOnce()).buscarPorIdentificador(MODULO_ID);
			case "modulo-atualizar" -> verify(moduloRepositorio).alterar(any(Modulo.class));
			case "aula-criar" -> verify(aulaRepositorio).incluir(any(Aula.class));
			case "aula-consultar-servidor" -> verify(aulaRepositorio, atLeastOnce()).buscarPorIdentificador(AULA_ID);
			case "aula-atualizar" -> verify(aulaRepositorio).alterar(any(Aula.class));
			case "material-criar" -> verify(materialRepositorio).incluir(any(Material.class));
			case "material-consultar-servidor" -> verify(materialRepositorio, atLeastOnce()).buscarPorIdentificador(MATERIAL_ID);
			case "material-atualizar" -> verify(materialRepositorio).alterar(any(Material.class));
			default -> { }
		}
	}

	private void configurarProfessor(String usuario) {
		when(seguranca.getUsuario()).thenReturn(usuario);
		when(seguranca.getAutorizacoes()).thenReturn(List.of(Autorizacao.PROFESSOR.name()));
		when(seguranca.possuiAutorizacao(Autorizacao.PROFESSOR.name())).thenReturn(true);
		when(seguranca.possuiAutorizacao(Autorizacao.SERVIDOR.name())).thenReturn(false);
	}

	private void configurarServidorComAcesso() {
		when(seguranca.getUsuario()).thenReturn("servidor");
		when(seguranca.getAutorizacoes()).thenReturn(List.of(Autorizacao.SERVIDOR.name()));
		when(seguranca.possuiAutorizacao(Autorizacao.PROFESSOR.name())).thenReturn(false);
		when(seguranca.possuiAutorizacao(Autorizacao.SERVIDOR.name())).thenReturn(true);
		configurarCurso(SituacaoCurso.PUBLICADO);
		when(cursoRepositorio.servidorPossuiAcesso(CURSO_ID, "servidor")).thenReturn(true);
	}

	private void configurarGestor() {
		when(seguranca.getUsuario()).thenReturn("gestor");
		when(seguranca.getAutorizacoes()).thenReturn(List.of(Autorizacao.GESTOR.name()));
		when(seguranca.possuiAutorizacao(Autorizacao.GESTOR.name())).thenReturn(true);
		when(seguranca.possuiAutorizacao(Autorizacao.PROFESSOR.name())).thenReturn(false);
		when(seguranca.possuiAutorizacao(Autorizacao.SERVIDOR.name())).thenReturn(false);
	}

	private void configurarCursoProprio() { configurarCurso(SituacaoCurso.PUBLICADO); }
	private void configurarCurso(SituacaoCurso situacao) {
		when(cursoRepositorio.existePorIdentificador(CURSO_ID)).thenReturn(true);
		when(cursoRepositorio.buscarPorIdentificador(CURSO_ID)).thenReturn(curso(Optional.of(CURSO_ID), PROFESSOR, situacao));
	}
	private void configurarModulo() {
		when(moduloRepositorio.existePorIdentificador(MODULO_ID)).thenReturn(true);
		when(moduloRepositorio.buscarPorIdentificador(MODULO_ID)).thenReturn(modulo(Optional.of(MODULO_ID), 1));
	}
	private void configurarAula() {
		when(aulaRepositorio.existePorIdentificador(AULA_ID)).thenReturn(true);
		when(aulaRepositorio.buscarPorIdentificador(AULA_ID)).thenReturn(aula(Optional.of(AULA_ID), 1, SituacaoAula.ATIVA));
	}
	private void configurarMaterial() {
		when(materialRepositorio.existePorIdentificador(MATERIAL_ID)).thenReturn(true);
		when(materialRepositorio.buscarPorIdentificador(MATERIAL_ID)).thenReturn(material(Optional.of(MATERIAL_ID), "https://cesar.school/material.pdf"));
	}
	private Curso curso(Optional<CursoIdentificador> id, String professor, SituacaoCurso situacao) { return new Curso(id, "Ética no serviço público", "Formação essencial", situacao, new ProfessorIdentificador(professor)); }
	private Modulo modulo(Optional<ModuloIdentificador> id, int posicao) { return new Modulo(id, CURSO_ID, "Fundamentos", "Conceitos iniciais", posicao); }
	private Aula aula(Optional<AulaIdentificador> id, int posicao, SituacaoAula situacao) { return new Aula(id, MODULO_ID, "Introdução", "Aula introdutória", 30, "https://cesar.school/aula", posicao, situacao); }
	private Material material(Optional<MaterialIdentificador> id, String referencia) { return new Material(id, AULA_ID, "Leitura complementar", "Material da aula", TipoMaterial.LINK_EXTERNO, referencia); }
}

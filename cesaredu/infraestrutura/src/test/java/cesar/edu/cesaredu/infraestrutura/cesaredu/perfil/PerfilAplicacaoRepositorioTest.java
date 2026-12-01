package cesar.edu.cesaredu.infraestrutura.cesaredu.perfil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import jakarta.persistence.EntityManager;

@DataJpaTest
class PerfilAplicacaoRepositorioTest {
	@Autowired
	private PerfilJpaRepositorio repositorioJpa;
	@Autowired
	private EntityManager entityManager;

	private PerfilAplicacaoRepositorio repositorio;
	private int cpf;

	@BeforeEach
	void configurar() {
		repositorio = new PerfilAplicacaoRepositorio(repositorioJpa);
		cpf = 10_000_000;
	}

	private String inserirUsuario(String nome, String perfil) {
		cpf++;
		entityManager.createNativeQuery(
				"insert into USU_USUARIO (USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, USU_ATIVO, USU_CREDENCIAL_CODIFICADA, USU_ALTERACAO_CREDENCIAL_PENDENTE) "
						+ "values (?, ?, ?, ?, true, 'x', false)")
				.setParameter(1, nome).setParameter(2, "000" + cpf).setParameter(3, cpf + "@recife.pe.gov.br")
				.setParameter(4, perfil).executeUpdate();
		return entityManager.createNativeQuery("select max(USU_ID) from USU_USUARIO").getSingleResult().toString();
	}

	@Test
	void professorVinculadoTemNomeETrilha() {
		var gestor = inserirUsuario("Gestora", "GESTOR");
		var professor = inserirUsuario("Roberto Lacerda", "PROFESSOR");
		entityManager.createNativeQuery("insert into TDA_TRILHA_APRENDIZAGEM (TDA_NOME, USU_ID) values ('Gestão Pública', ?)")
				.setParameter(1, Long.valueOf(gestor)).executeUpdate();
		var trilha = entityManager.createNativeQuery("select max(TDA_ID) from TDA_TRILHA_APRENDIZAGEM").getSingleResult();
		entityManager.createNativeQuery("insert into VPT_VINCULO_PROFESSOR_TRILHA (USU_ID, TDA_ID) values (?, ?)")
				.setParameter(1, Long.valueOf(professor)).setParameter(2, Long.valueOf(trilha.toString()))
				.executeUpdate();

		var perfil = repositorio.buscar(new UsuarioIdentificador(professor));

		assertEquals(Optional.of("Roberto Lacerda"), perfil.nome());
		assertEquals(Optional.of("Gestão Pública"), perfil.trilha());
	}

	@Test
	void contaSemVinculoTemSoONome() {
		var servidor = inserirUsuario("Carlos Menezes", "SERVIDOR");

		var perfil = repositorio.buscar(new UsuarioIdentificador(servidor));

		assertEquals(Optional.of("Carlos Menezes"), perfil.nome());
		assertTrue(perfil.trilha().isEmpty());
	}

	@Test
	void contaDeDemonstracaoNaoTemCadastro() {
		var perfil = repositorio.buscar(new UsuarioIdentificador("professor"));

		assertTrue(perfil.nome().isEmpty());
		assertTrue(perfil.trilha().isEmpty());
	}
}

package cesar.edu.cesaredu.ui.backend.demonstracao;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.spi.IAvisoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.spi.IMatriculaTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.professor.Professor;
import cesar.edu.cesaredu.dominio.cesaredu.professor.spi.IProfessorRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagem;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.spi.IUsuarioRepositorio;

/**
 * Cria seis trilhas de demonstração e, para cada uma, um gestor, um professor, sete servidores e um curso completo do
 * professor (módulos, aulas com vídeo, materiais e prova). As 18 contas principais mantêm os logins listados em
 * `CONTAS-DE-SERVIDORES.md`; os servidores adicionais dão volume realista aos dashboards dos gestores.
 *
 * <p>Diferente do cadastro real, que gera uma credencial provisória aleatória e exige a troca no primeiro acesso, estas
 * contas têm senha igual ao login (perfil seguido do nome da trilha) e não exigem troca: são só para ambiente local.
 * Usa os repositórios de domínio porque, na partida, não há gestor autenticado para os serviços. Só roda quando a chave
 * `cesaredu.demonstracao.servidores.ativa` é verdadeira e a primeira conta ainda não existe, então reiniciar a
 * aplicação não duplica nada.
 */
@Component
@Order(10)
public final class ServidoresDemonstracaoInicializador implements ApplicationRunner {
	static final List<String> TRILHAS = List.of("atendimento", "processos", "licitacoes", "redacao", "pessoas",
			"tecnologia");
	private static final Map<String, EquipeDemonstracao> EQUIPES = Map.ofEntries(
			Map.entry("atendimento", new EquipeDemonstracao("Helena Martins", "Paulo Henrique Moraes",
					"Ana Beatriz Souza", List.of(
							new ServidorDemonstracao("Bruno Ferreira", "bruno.ferreira@demo.cesaredu.local"),
							new ServidorDemonstracao("Camila Rodrigues", "camila.rodrigues@demo.cesaredu.local"),
							new ServidorDemonstracao("Diego Almeida", "diego.almeida@demo.cesaredu.local"),
							new ServidorDemonstracao("Elisa Santos", "elisa.santos@demo.cesaredu.local"),
							new ServidorDemonstracao("Mariana Costa", "mariana.costa@demo.cesaredu.local"),
							new ServidorDemonstracao("João Pedro Lima", "joao.lima@demo.cesaredu.local")))),
			Map.entry("processos", new EquipeDemonstracao("Ricardo Nogueira", "Fernanda Campos",
					"Lucas Monteiro", List.of(
							new ServidorDemonstracao("Marina Freitas", "marina.freitas@demo.cesaredu.local"),
							new ServidorDemonstracao("Thiago Barbosa", "thiago.barbosa@demo.cesaredu.local"),
							new ServidorDemonstracao("Juliana Castro", "juliana.castro@demo.cesaredu.local"),
							new ServidorDemonstracao("André Luiz Ribeiro", "andre.ribeiro@demo.cesaredu.local"),
							new ServidorDemonstracao("Letícia Paes", "leticia.paes@demo.cesaredu.local"),
							new ServidorDemonstracao("Rodrigo Menezes", "rodrigo.menezes@demo.cesaredu.local")))),
			Map.entry("licitacoes", new EquipeDemonstracao("Patrícia Azevedo", "Marcelo Cunha",
					"Renata Oliveira", List.of(
							new ServidorDemonstracao("Carlos Eduardo Melo", "carlos.melo@demo.cesaredu.local"),
							new ServidorDemonstracao("Bianca Farias", "bianca.farias@demo.cesaredu.local"),
							new ServidorDemonstracao("Gustavo Teixeira", "gustavo.teixeira@demo.cesaredu.local"),
							new ServidorDemonstracao("Larissa Albuquerque", "larissa.albuquerque@demo.cesaredu.local"),
							new ServidorDemonstracao("Vinícius Pires", "vinicius.pires@demo.cesaredu.local"),
							new ServidorDemonstracao("Mônica Leal", "monica.leal@demo.cesaredu.local")))),
			Map.entry("redacao", new EquipeDemonstracao("Sônia Carvalho", "Eduardo Peixoto", "Beatriz Lima",
					List.of(
							new ServidorDemonstracao("Felipe Araújo", "felipe.araujo@demo.cesaredu.local"),
							new ServidorDemonstracao("Natália Correia", "natalia.correia@demo.cesaredu.local"),
							new ServidorDemonstracao("Vitor Sales", "vitor.sales@demo.cesaredu.local"),
							new ServidorDemonstracao("Isabela Moura", "isabela.moura@demo.cesaredu.local"),
							new ServidorDemonstracao("Carolina Neves", "carolina.neves@demo.cesaredu.local"),
							new ServidorDemonstracao("Pedro Queiroz", "pedro.queiroz@demo.cesaredu.local")))),
			Map.entry("pessoas", new EquipeDemonstracao("Cláudia Vasconcelos", "Roberto Dantas", "Daniela Rocha",
					List.of(
							new ServidorDemonstracao("Maurício Gomes", "mauricio.gomes@demo.cesaredu.local"),
							new ServidorDemonstracao("Aline Cavalcanti", "aline.cavalcanti@demo.cesaredu.local"),
							new ServidorDemonstracao("Sérgio Lopes", "sergio.lopes@demo.cesaredu.local"),
							new ServidorDemonstracao("Priscila Andrade", "priscila.andrade@demo.cesaredu.local"),
							new ServidorDemonstracao("Vanessa Brito", "vanessa.brito@demo.cesaredu.local"),
							new ServidorDemonstracao("Leonardo Barros", "leonardo.barros@demo.cesaredu.local")))),
			Map.entry("tecnologia", new EquipeDemonstracao("Fábio Tavares", "Lívia Montenegro",
					"Gabriel Fernandes", List.of(
							new ServidorDemonstracao("Sofia Medeiros", "sofia.medeiros@demo.cesaredu.local"),
							new ServidorDemonstracao("Henrique Pinto", "henrique.pinto@demo.cesaredu.local"),
							new ServidorDemonstracao("Débora Maciel", "debora.maciel@demo.cesaredu.local"),
							new ServidorDemonstracao("Caio Albuquerque", "caio.albuquerque@demo.cesaredu.local"),
							new ServidorDemonstracao("Júlia Torres", "julia.torres@demo.cesaredu.local"),
							new ServidorDemonstracao("Matheus Siqueira", "matheus.siqueira@demo.cesaredu.local")))));

	private final boolean ativa;
	private final PasswordEncoder codificador;
	private final TransactionTemplate transacao;
	private final IUsuarioRepositorio usuarios;
	private final ITrilhaDeAprendizagemRepositorio trilhas;
	private final IMatriculaTrilhaRepositorio matriculas;
	private final IProfessorRepositorio professores;
	private final IAvisoRepositorio avisos;
	private final CursosDemonstracaoCriador cursos;

	public ServidoresDemonstracaoInicializador(
			@Value("${cesaredu.demonstracao.servidores.ativa:false}") boolean ativa, PasswordEncoder codificador,
			TransactionTemplate transacao, IUsuarioRepositorio usuarios, ITrilhaDeAprendizagemRepositorio trilhas,
			IMatriculaTrilhaRepositorio matriculas, IProfessorRepositorio professores, IAvisoRepositorio avisos,
			CursosDemonstracaoCriador cursos) {
		this.ativa = ativa;
		this.codificador = Objects.requireNonNull(codificador);
		this.transacao = Objects.requireNonNull(transacao);
		this.usuarios = Objects.requireNonNull(usuarios);
		this.trilhas = Objects.requireNonNull(trilhas);
		this.matriculas = Objects.requireNonNull(matriculas);
		this.professores = Objects.requireNonNull(professores);
		this.avisos = Objects.requireNonNull(avisos);
		this.cursos = Objects.requireNonNull(cursos);
	}

	@Override
	public void run(ApplicationArguments argumentos) {
		if (ativa && !usuarios.existePorEmail(login("gestor", TRILHAS.getFirst()), Optional.empty())) {
			transacao.executeWithoutResult(status -> criar());
		}
	}

	private void criar() {
		for (var indice = 0; indice < TRILHAS.size(); indice++) {
			var trilha = TRILHAS.get(indice);
			var equipe = Objects.requireNonNull(EQUIPES.get(trilha));
			var gestor = usuario(equipe.gestor(), cpf(indice, 1), login("gestor", trilha), Autorizacao.GESTOR);
			var identificadorTrilha = trilhas.incluir(new TrilhaDeAprendizagem(Optional.empty(), trilha, gestor))
					.getIdentificador().orElseThrow();

			var professor = usuario(equipe.professor(), cpf(indice, 2), login("professor", trilha),
					Autorizacao.PROFESSOR);
			professores.incluir(new Professor(Optional.empty(), professor, identificadorTrilha));
			cursos.criar(trilha, professor);

			var servidor = usuario(equipe.servidorPrincipal(), cpf(indice, 3), login("servidor", trilha),
					Autorizacao.SERVIDOR);
			matriculas.incluir(new MatriculaTrilha(Optional.empty(), servidor, identificadorTrilha, true));
			for (var posicao = 0; posicao < equipe.servidoresAdicionais().size(); posicao++) {
				var servidorAdicional = equipe.servidoresAdicionais().get(posicao);
				var identificadorServidor = usuario(servidorAdicional.nome(), cpf(indice, posicao + 4),
						servidorAdicional.login(), Autorizacao.SERVIDOR);
				matriculas.incluir(new MatriculaTrilha(Optional.empty(), identificadorServidor, identificadorTrilha, true));
			}

			avisos.incluir(new Aviso(Optional.empty(), identificadorTrilha, gestor,
					"Boas-vindas à trilha " + trilha + "! Confira os cursos e tire dúvidas nos comentários das aulas.",
					Optional.of(Instant.now().minusSeconds(86_400)), Optional.empty()));
			avisos.incluir(new Aviso(Optional.empty(), identificadorTrilha, gestor,
					"Lembrete: a prova de cada curso pode ser feita a qualquer momento, quantas vezes precisar.",
					Optional.of(Instant.now().minusSeconds(3_600)), Optional.empty()));
		}
	}

	private static String login(String perfil, String trilha) {
		return perfil + "-" + trilha;
	}

	/** CPF fictício e único por trilha e posição na equipe. */
	private static String cpf(int trilha, int perfil) {
		return "9000000%d%d00".formatted(trilha, perfil);
	}

	/** O login vai no campo de e-mail de contato (sem validação de formato) e a senha é igual ao login. */
	private UsuarioIdentificador usuario(String nome, String cpf, String login, Autorizacao perfil) {
		return usuarios.incluir(new Usuario(Optional.empty(), nome, cpf, login, perfil, true,
				codificador.encode(login), false)).getIdentificador().orElseThrow();
	}

	private record ServidorDemonstracao(String nome, String login) {
	}

	private record EquipeDemonstracao(String gestor, String professor, String servidorPrincipal,
			List<ServidorDemonstracao> servidoresAdicionais) {
	}
}

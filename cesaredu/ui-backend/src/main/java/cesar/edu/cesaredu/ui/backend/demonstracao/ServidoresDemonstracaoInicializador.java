package cesar.edu.cesaredu.ui.backend.demonstracao;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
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
 * Cria seis trilhas de demonstração e, para cada uma, um gestor, um professor, um servidor e um curso completo do
 * professor (módulos, aulas com vídeo, materiais e prova), para que se possa entrar na aplicação em qualquer um dos
 * três perfis sem passar pelo cadastro. As contas estão listadas em
 * `CONTAS-DE-SERVIDORES.md`, na raiz do repositório.
 *
 * <p>Diferente do cadastro real, que gera uma credencial provisória aleatória e exige a troca no primeiro acesso, estas
 * contas têm senha igual ao login (perfil seguido do nome da trilha) e não exigem troca: são só para ambiente local.
 * Usa os repositórios de domínio porque, na partida, não há gestor autenticado para os serviços. Só roda quando a chave
 * `cesaredu.demonstracao.servidores.ativa` é verdadeira e a primeira conta ainda não existe, então reiniciar a
 * aplicação não duplica nada.
 */
@Component
public final class ServidoresDemonstracaoInicializador implements ApplicationRunner {
	static final List<String> TRILHAS = List.of("atendimento", "processos", "licitacoes", "redacao", "pessoas",
			"tecnologia");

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
			var gestor = usuario("Gestor " + trilha, cpf(indice, 1), login("gestor", trilha), Autorizacao.GESTOR);
			var identificadorTrilha = trilhas.incluir(new TrilhaDeAprendizagem(Optional.empty(), trilha, gestor))
					.getIdentificador().orElseThrow();

			var professor = usuario("Professor " + trilha, cpf(indice, 2), login("professor", trilha),
					Autorizacao.PROFESSOR);
			professores.incluir(new Professor(Optional.empty(), professor, identificadorTrilha));
			cursos.criar(trilha, professor);

			var servidor = usuario("Servidor " + trilha, cpf(indice, 3), login("servidor", trilha),
					Autorizacao.SERVIDOR);
			matriculas.incluir(new MatriculaTrilha(Optional.empty(), servidor, identificadorTrilha, true));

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

	/** CPF fictício e único por trilha e perfil. */
	private static String cpf(int trilha, int perfil) {
		return "9000000%d%d00".formatted(trilha, perfil);
	}

	/** O login vai no campo de e-mail de contato (sem validação de formato) e a senha é igual ao login. */
	private UsuarioIdentificador usuario(String nome, String cpf, String login, Autorizacao perfil) {
		return usuarios.incluir(new Usuario(Optional.empty(), nome, cpf, login, perfil, true,
				codificador.encode(login), false)).getIdentificador().orElseThrow();
	}
}

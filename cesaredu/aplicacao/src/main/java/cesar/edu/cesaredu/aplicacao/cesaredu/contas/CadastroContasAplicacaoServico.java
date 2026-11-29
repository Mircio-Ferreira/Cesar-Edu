package cesar.edu.cesaredu.aplicacao.cesaredu.contas;

import java.util.Objects;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorServico;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;

public final class CadastroContasAplicacaoServico {
	private final ProfessorServico professorServico;
	private final MatriculaTrilhaServico matriculaTrilhaServico;
	private final ICredencialProvisoriaServico credencialProvisoriaServico;

	public CadastroContasAplicacaoServico(ProfessorServico professorServico,
			MatriculaTrilhaServico matriculaTrilhaServico, ICredencialProvisoriaServico credencialProvisoriaServico) {
		this.professorServico = Objects.requireNonNull(professorServico);
		this.matriculaTrilhaServico = Objects.requireNonNull(matriculaTrilhaServico);
		this.credencialProvisoriaServico = Objects.requireNonNull(credencialProvisoriaServico);
	}

	public ContaCadastrada cadastrarProfessor(String nome, String cpf, String email,
			TrilhaDeAprendizagemIdentificador trilha) {
		Objects.requireNonNull(trilha);
		var credencial = credencialProvisoriaServico.gerar();
		var conta = novaConta(nome, cpf, email, Autorizacao.PROFESSOR, credencial);
		var vinculo = professorServico.cadastrar(conta, trilha);
		return new ContaCadastrada(vinculo.getUsuario().toString(),
				vinculo.getIdentificador().orElseThrow().toString(), credencial);
	}

	public ContaCadastrada cadastrarServidor(String nome, String cpf, String email,
			TrilhaDeAprendizagemIdentificador trilha) {
		Objects.requireNonNull(trilha);
		var credencial = credencialProvisoriaServico.gerar();
		var conta = novaConta(nome, cpf, email, Autorizacao.SERVIDOR, credencial);
		var matricula = matriculaTrilhaServico.cadastrarServidor(conta, trilha);
		return new ContaCadastrada(matricula.getServidor().toString(),
				matricula.getIdentificador().orElseThrow().toString(), credencial);
	}

	private Usuario novaConta(String nome, String cpf, String email, Autorizacao perfil, String credencial) {
		Objects.requireNonNull(credencial);
		return new Usuario(Optional.empty(), nome, cpf, email, perfil, true,
				credencialProvisoriaServico.codificar(credencial), true);
	}
}

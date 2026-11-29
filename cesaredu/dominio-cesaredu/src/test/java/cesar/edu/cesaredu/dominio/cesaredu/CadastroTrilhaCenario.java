package cesar.edu.cesaredu.dominio.cesaredu;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.Autorizacao;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.MatriculaTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.matriculatrilha.spi.IMatriculaTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.professor.Professor;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorServico;
import cesar.edu.cesaredu.dominio.cesaredu.professor.spi.IProfessorRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SituacaoSolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.SolicitacaoAcessoTrilhaServico;
import cesar.edu.cesaredu.dominio.cesaredu.solicitacaoacessotrilha.spi.ISolicitacaoAcessoTrilhaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.AcessoGestorTrilha;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagem;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.spi.ITrilhaDeAprendizagemRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.Usuario;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioServico;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.spi.IUsuarioRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

public final class CadastroTrilhaCenario {
	private final Map<String, Usuario> usuarios = new HashMap<>();
	private final Map<String, Professor> professores = new HashMap<>();
	private final Map<String, MatriculaTrilha> matriculas = new HashMap<>();
	private final Map<String, TrilhaDeAprendizagem> trilhas = new HashMap<>();
	private final Map<String, SolicitacaoAcessoTrilha> solicitacoes = new HashMap<>();
	private final ISegurancaServico segurancaServico = mock(ISegurancaServico.class);
	private final IUsuarioRepositorio usuarioRepositorio = mock(IUsuarioRepositorio.class);
	private final IProfessorRepositorio professorRepositorio = mock(IProfessorRepositorio.class);
	private final IMatriculaTrilhaRepositorio matriculaRepositorio = mock(IMatriculaTrilhaRepositorio.class);
	private final ITrilhaDeAprendizagemRepositorio trilhaRepositorio = mock(ITrilhaDeAprendizagemRepositorio.class);
	private final ISolicitacaoAcessoTrilhaRepositorio solicitacaoRepositorio =
			mock(ISolicitacaoAcessoTrilhaRepositorio.class);
	private final AcessoGestorTrilha acessoGestorTrilha = new AcessoGestorTrilha(segurancaServico, trilhaRepositorio);

	public final UsuarioServico usuarioServico = new UsuarioServico(segurancaServico, usuarioRepositorio);
	public final ProfessorServico professorServico = new ProfessorServico(segurancaServico, professorRepositorio,
			usuarioRepositorio, acessoGestorTrilha, usuarioServico);
	public final MatriculaTrilhaServico matriculaTrilhaServico = new MatriculaTrilhaServico(segurancaServico,
			matriculaRepositorio, usuarioRepositorio, acessoGestorTrilha, usuarioServico);
	public final SolicitacaoAcessoTrilhaServico solicitacaoAcessoTrilhaServico;

	private String usuarioAutenticado = "";
	private List<String> autorizacoes = List.of();
	private int proximoUsuario = 1000;
	private int proximoProfessor = 2000;
	private int proximaMatricula = 3000;
	private int proximaSolicitacao = 4000;
	private int proximoCpfServidor = 80000;

	public CadastroTrilhaCenario() {
		when(segurancaServico.getUsuario()).thenAnswer(chamada -> usuarioAutenticado);
		when(segurancaServico.possuiAutorizacao(anyString()))
				.thenAnswer(chamada -> autorizacoes.contains(chamada.getArgument(0)));

		when(usuarioRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> usuarios.containsKey(chamada.getArgument(0).toString()));
		when(usuarioRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			UsuarioIdentificador identificador = chamada.getArgument(0);
			var usuario = usuarios.get(identificador.toString());
			if (usuario == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(UsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return usuario;
		});
		when(usuarioRepositorio.existePorCpf(anyString(), any())).thenAnswer(chamada -> {
			String cpf = chamada.getArgument(0);
			Optional<UsuarioIdentificador> ignorado = chamada.getArgument(1);
			return usuarios.values().stream().anyMatch(usuario -> usuario.getCpf().equals(cpf)
					&& !usuario.getIdentificador().map(id -> ignorado.filter(id::equals).isPresent()).orElse(false));
		});
		when(usuarioRepositorio.existePorEmail(anyString(), any())).thenAnswer(chamada -> {
			String email = chamada.getArgument(0);
			Optional<UsuarioIdentificador> ignorado = chamada.getArgument(1);
			return usuarios.values().stream().anyMatch(usuario -> usuario.getEmailContato().equals(email)
					&& !usuario.getIdentificador().map(id -> ignorado.filter(id::equals).isPresent()).orElse(false));
		});
		when(usuarioRepositorio.incluir(any())).thenAnswer(chamada -> {
			Usuario usuario = chamada.getArgument(0);
			var identificador = new UsuarioIdentificador(String.valueOf(proximoUsuario++));
			var incluido = new Usuario(Optional.of(identificador), usuario.getNome(), usuario.getCpf(),
					usuario.getEmailContato(), usuario.getPerfil(), usuario.isAtivo(), usuario.credencialCodificada(),
					usuario.isAlteracaoCredencialPendente());
			usuarios.put(identificador.toString(), incluido);
			return incluido;
		});
		doAnswer(chamada -> {
			Usuario usuario = chamada.getArgument(0);
			usuarios.put(usuario.getIdentificador().orElseThrow().toString(), usuario);
			return null;
		}).when(usuarioRepositorio).alterar(any());

		when(trilhaRepositorio.pertenceAoGestor(any(), any())).thenAnswer(chamada -> {
			TrilhaDeAprendizagemIdentificador trilha = chamada.getArgument(0);
			UsuarioIdentificador gestor = chamada.getArgument(1);
			var encontrada = trilhas.get(trilha.toString());
			return encontrada != null && encontrada.getGestor().equals(gestor);
		});
		when(trilhaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> trilhas.containsKey(chamada.getArgument(0).toString()));

		when(professorRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> professores.containsKey(chamada.getArgument(0).toString()));
		when(professorRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			ProfessorIdentificador identificador = chamada.getArgument(0);
			var professor = professores.get(identificador.toString());
			if (professor == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(ProfessorServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return professor;
		});
		when(professorRepositorio.existePorUsuario(any(), any())).thenAnswer(chamada -> {
			UsuarioIdentificador usuario = chamada.getArgument(0);
			Optional<ProfessorIdentificador> ignorado = chamada.getArgument(1);
			return professores.values().stream().anyMatch(professor -> professor.getUsuario().equals(usuario)
					&& !professor.getIdentificador().map(id -> ignorado.filter(id::equals).isPresent()).orElse(false));
		});
		when(professorRepositorio.incluir(any())).thenAnswer(chamada -> {
			Professor professor = chamada.getArgument(0);
			var identificador = new ProfessorIdentificador(String.valueOf(proximoProfessor++));
			var incluido = new Professor(Optional.of(identificador), professor.getUsuario(), professor.getTrilha());
			professores.put(identificador.toString(), incluido);
			return incluido;
		});
		doAnswer(chamada -> {
			Professor professor = chamada.getArgument(0);
			professores.put(professor.getIdentificador().orElseThrow().toString(), professor);
			return null;
		}).when(professorRepositorio).alterar(any());
		doAnswer(chamada -> {
			professores.remove(chamada.getArgument(0).toString());
			return null;
		}).when(professorRepositorio).excluir(any());

		when(matriculaRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> matriculas.containsKey(chamada.getArgument(0).toString()));
		when(matriculaRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			MatriculaTrilhaIdentificador identificador = chamada.getArgument(0);
			var matricula = matriculas.get(identificador.toString());
			if (matricula == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(MatriculaTrilhaServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return matricula;
		});
		when(matriculaRepositorio.existeAtivaPorServidorETrilha(any(), any())).thenAnswer(chamada -> {
			UsuarioIdentificador servidor = chamada.getArgument(0);
			TrilhaDeAprendizagemIdentificador trilha = chamada.getArgument(1);
			return matriculas.values().stream().anyMatch(matricula -> matricula.isAtiva()
					&& matricula.getServidor().equals(servidor) && matricula.getTrilha().equals(trilha));
		});
		when(matriculaRepositorio.incluir(any())).thenAnswer(chamada -> {
			MatriculaTrilha matricula = chamada.getArgument(0);
			var identificador = new MatriculaTrilhaIdentificador(String.valueOf(proximaMatricula++));
			var incluida = new MatriculaTrilha(Optional.of(identificador), matricula.getServidor(),
					matricula.getTrilha(), matricula.isAtiva());
			matriculas.put(identificador.toString(), incluida);
			return incluida;
		});
		doAnswer(chamada -> {
			MatriculaTrilha matricula = chamada.getArgument(0);
			matriculas.put(matricula.getIdentificador().orElseThrow().toString(), matricula);
			return null;
		}).when(matriculaRepositorio).alterar(any());

		when(solicitacaoRepositorio.existePorIdentificador(any()))
				.thenAnswer(chamada -> solicitacoes.containsKey(chamada.getArgument(0).toString()));
		when(solicitacaoRepositorio.buscarPorIdentificador(any())).thenAnswer(chamada -> {
			SolicitacaoAcessoTrilhaIdentificador identificador = chamada.getArgument(0);
			var solicitacao = solicitacoes.get(identificador.toString());
			if (solicitacao == null) {
				throw new AgregadoInexistenteExcecao(
						String.format(SolicitacaoAcessoTrilhaServico.IDENTIFICADOR_INEXISTENTE_MODELO, identificador));
			}
			return solicitacao;
		});
		when(solicitacaoRepositorio.pesquisarPendentesPorGestor(any())).thenAnswer(chamada -> {
			UsuarioIdentificador gestor = chamada.getArgument(0);
			return solicitacoes.values().stream()
					.filter(solicitacao -> solicitacao.getSituacao() == SituacaoSolicitacaoAcessoTrilha.PENDENTE)
					.filter(solicitacao -> {
						var trilha = trilhas.get(solicitacao.getTrilha().toString());
						return trilha != null && trilha.getGestor().equals(gestor);
					}).toList();
		});
		when(solicitacaoRepositorio.existePendentePorServidorETrilha(any(), any())).thenAnswer(chamada -> {
			UsuarioIdentificador servidor = chamada.getArgument(0);
			TrilhaDeAprendizagemIdentificador trilha = chamada.getArgument(1);
			return solicitacoes.values().stream().anyMatch(solicitacao ->
					solicitacao.getSituacao() == SituacaoSolicitacaoAcessoTrilha.PENDENTE
							&& solicitacao.getServidor().equals(servidor) && solicitacao.getTrilha().equals(trilha));
		});
		when(solicitacaoRepositorio.incluir(any())).thenAnswer(chamada -> {
			SolicitacaoAcessoTrilha solicitacao = chamada.getArgument(0);
			var identificador = new SolicitacaoAcessoTrilhaIdentificador(String.valueOf(proximaSolicitacao++));
			var incluida = new SolicitacaoAcessoTrilha(Optional.of(identificador), solicitacao.getServidor(),
					solicitacao.getTrilha(), solicitacao.getJustificativa(), solicitacao.getSituacao(),
					solicitacao.getParecer());
			solicitacoes.put(identificador.toString(), incluida);
			return incluida;
		});
		doAnswer(chamada -> {
			SolicitacaoAcessoTrilha solicitacao = chamada.getArgument(0);
			solicitacoes.put(solicitacao.getIdentificador().orElseThrow().toString(), solicitacao);
			return null;
		}).when(solicitacaoRepositorio).alterar(any());

		solicitacaoAcessoTrilhaServico = new SolicitacaoAcessoTrilhaServico(segurancaServico,
				solicitacaoRepositorio, usuarioRepositorio, trilhaRepositorio, matriculaRepositorio,
				acessoGestorTrilha, matriculaTrilhaServico);
	}

	public void autenticar(String usuario, List<String> autorizacoes) {
		usuarioAutenticado = usuario;
		this.autorizacoes = List.copyOf(autorizacoes);
	}

	public void autenticarGestor(String gestor, boolean ativo) {
		autenticar(gestor, ativo ? List.of(Autorizacao.GESTOR.name()) : List.of());
	}

	public void autenticarServidor(String servidor) {
		garantirServidor(servidor);
		autenticar(servidor, List.of(Autorizacao.SERVIDOR.name()));
	}

	public void garantirServidor(String servidor) {
		if (!usuarios.containsKey(servidor)) {
			adicionarUsuario(servidor, "Servidor " + servidor, String.format("%011d", proximoCpfServidor++),
					servidor + "@exemplo.org", Autorizacao.SERVIDOR, true, "hash-servidor", false);
		}
	}

	public void criarTrilha(String identificador, String gestor) {
		var id = new TrilhaDeAprendizagemIdentificador(identificador);
		trilhas.put(identificador, new TrilhaDeAprendizagem(Optional.of(id), "Trilha " + identificador,
				new UsuarioIdentificador(gestor)));
	}

	public Usuario novaConta(String nome, String cpf, String email, Autorizacao perfil) {
		return new Usuario(Optional.empty(), nome, cpf, email, perfil, true, "hash-provisorio", true);
	}

	public Usuario adicionarUsuario(String identificador, String nome, String cpf, String email,
			Autorizacao perfil, boolean ativo, String credencial, boolean alteracaoPendente) {
		var id = new UsuarioIdentificador(identificador);
		var usuario = new Usuario(Optional.of(id), nome, cpf, email, perfil, ativo, credencial, alteracaoPendente);
		usuarios.put(identificador, usuario);
		return usuario;
	}

	public Professor adicionarVinculo(String identificador, String usuario, String trilha) {
		var id = new ProfessorIdentificador(identificador);
		var professor = new Professor(Optional.of(id), new UsuarioIdentificador(usuario),
				new TrilhaDeAprendizagemIdentificador(trilha));
		professores.put(identificador, professor);
		return professor;
	}

	public MatriculaTrilha adicionarMatricula(String identificador, String servidor, String trilha, boolean ativa) {
		var id = new MatriculaTrilhaIdentificador(identificador);
		var matricula = new MatriculaTrilha(Optional.of(id), new UsuarioIdentificador(servidor),
				new TrilhaDeAprendizagemIdentificador(trilha), ativa);
		matriculas.put(identificador, matricula);
		return matricula;
	}

	public SolicitacaoAcessoTrilha adicionarSolicitacao(String identificador, String servidor, String trilha,
			SituacaoSolicitacaoAcessoTrilha situacao, String parecer) {
		var id = new SolicitacaoAcessoTrilhaIdentificador(identificador);
		var solicitacao = new SolicitacaoAcessoTrilha(Optional.of(id), new UsuarioIdentificador(servidor),
				new TrilhaDeAprendizagemIdentificador(trilha), "Solicito acesso à trilha",
				situacao, Optional.ofNullable(parecer));
		solicitacoes.put(identificador, solicitacao);
		return solicitacao;
	}

	public SolicitacaoAcessoTrilha solicitacao(String identificador) {
		return solicitacoes.get(identificador);
	}

	public long quantidadeSolicitacoes() {
		return solicitacoes.size();
	}

	public Usuario usuario(String identificador) {
		return usuarios.get(identificador);
	}

	public MatriculaTrilha matricula(String identificador) {
		return matriculas.get(identificador);
	}

	public boolean existePorCpf(String cpf) {
		return usuarios.values().stream().anyMatch(usuario -> usuario.getCpf().equals(cpf));
	}

	public boolean existePorEmail(String email) {
		var emailNormalizado = email.toLowerCase(java.util.Locale.ROOT);
		return usuarios.values().stream().anyMatch(usuario -> usuario.getEmailContato().equals(emailNormalizado));
	}

	public Optional<Professor> vinculoDoUsuario(String identificador) {
		return professores.values().stream()
				.filter(professor -> professor.getUsuario().toString().equals(identificador)).findFirst();
	}

	public Optional<MatriculaTrilha> matriculaAtiva(String servidor, String trilha) {
		return matriculas.values().stream().filter(matricula -> matricula.isAtiva()
				&& matricula.getServidor().toString().equals(servidor)
				&& matricula.getTrilha().toString().equals(trilha)).findFirst();
	}

	public long quantidadeUsuarios() {
		return usuarios.size();
	}

	public long quantidadeProfessores() {
		return professores.size();
	}

	public long quantidadeMatriculas() {
		return matriculas.size();
	}

	public long quantidadeMatriculasAtivas(String servidor, String trilha) {
		return matriculasAtiva(servidor, trilha);
	}

	private long matriculasAtiva(String servidor, String trilha) {
		return matriculas.values().stream().filter(matricula -> matricula.isAtiva()
				&& matricula.getServidor().toString().equals(servidor)
				&& matricula.getTrilha().toString().equals(trilha)).count();
	}
}

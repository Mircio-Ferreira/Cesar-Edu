package cesar.edu.cesaredu.ui.backend.demonstracao;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;

import cesar.edu.cesaredu.aplicacao.cesaredu.material.ArquivoMaterialConteudo;
import cesar.edu.cesaredu.aplicacao.cesaredu.material.spi.IArquivoMaterialArmazenamento;
import cesar.edu.cesaredu.dominio.cesaredu.aula.Aula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.aula.SituacaoAula;
import cesar.edu.cesaredu.dominio.cesaredu.aula.spi.IAulaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.curso.Curso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.SituacaoCurso;
import cesar.edu.cesaredu.dominio.cesaredu.curso.spi.ICursoRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.material.Material;
import cesar.edu.cesaredu.dominio.cesaredu.material.TipoMaterial;
import cesar.edu.cesaredu.dominio.cesaredu.material.spi.IMaterialRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.Modulo;
import cesar.edu.cesaredu.dominio.cesaredu.modulo.spi.IModuloRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.professor.ProfessorIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Alternativa;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Questao;
import cesar.edu.cesaredu.dominio.cesaredu.prova.spi.IProvaRepositorio;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

/**
 * Cria um curso completo de demonstração para a trilha: curso publicado, dois módulos com duas aulas cada (cada aula
 * com um vídeo), materiais (arquivo, link e vídeo complementar) e a prova com três questões.
 *
 * <p>Usa os construtores dos agregados, que validam seus invariantes, e os repositórios de domínio, porque na partida
 * da aplicação não há professor autenticado para os serviços. Os vídeos são amostras públicas em MP4, tocadas pelo
 * player da aula.
 */
@Component
final class CursosDemonstracaoCriador {
	private static final List<String> VIDEOS = List.of(
			"https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
			"https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
			"https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
			"https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4");
	private static final int NOTA_DE_CORTE = 60;

	/** Questão com a alternativa certa e duas erradas. */
	private record Pergunta(String enunciado, String certa, String errada1, String errada2) {
	}

	private record Conteudo(String curso, String descricao, List<String> modulos, List<String> aulas,
			List<Pergunta> perguntas) {
	}

	private static final Map<String, Conteudo> CONTEUDOS = Map.of(
			"atendimento", new Conteudo("Atendimento ao Cidadão",
					"Boas práticas de atendimento presencial, digital e telefônico nos serviços da Prefeitura.",
					List.of("Fundamentos do atendimento", "Comunicação clara"),
					List.of("O servidor e o cidadão", "Princípios do atendimento público", "Linguagem simples",
							"Escuta ativa"),
					List.of(new Pergunta("Qual princípio exige tratar todos os cidadãos sem favorecimentos?",
							"Impessoalidade", "Publicidade", "Eficiência"),
							new Pergunta("Qual canal permite o registro formal de reclamações do cidadão?",
									"Ouvidoria", "Mural de avisos", "Intranet"),
							new Pergunta("O que é linguagem simples?",
									"Comunicar de forma direta e acessível ao cidadão",
									"Usar termos técnicos para parecer formal", "Escrever o menor texto possível"))),
			"processos", new Conteudo("Gestão de Processos",
					"Mapeamento, melhoria e acompanhamento de processos nas secretarias.",
					List.of("Mapeamento de processos", "Melhoria contínua"),
					List.of("O que é um processo", "Fluxogramas", "Indicadores de desempenho", "Ciclo PDCA"),
					List.of(new Pergunta("O que um fluxograma representa?", "A sequência de etapas de um processo",
							"O organograma da secretaria", "O orçamento anual"),
							new Pergunta("Qual é a sequência do ciclo PDCA?", "Planejar, executar, verificar e agir",
									"Pagar, decidir, comprar e arquivar", "Pensar, documentar, copiar e adiar"),
							new Pergunta("Para que servem os indicadores de desempenho?",
									"Acompanhar se o processo atinge seus objetivos", "Substituir o planejamento",
									"Definir o horário de trabalho"))),
			"licitacoes", new Conteudo("Licitações e Contratos",
					"Fundamentos da Lei 14.133/2021 aplicados à rotina das secretarias municipais.",
					List.of("Fundamentos das licitações", "Contratos e fiscalização"),
					List.of("Visão geral da Lei 14.133/2021", "Fase preparatória", "Fiscal de contrato",
							"Sanções e penalidades"),
					List.of(new Pergunta("Qual lei é a base das licitações atuais?", "Lei 14.133/2021",
							"Lei 8.112/1990", "Lei 12.527/2011"),
							new Pergunta("Qual documento justifica a necessidade da contratação na fase preparatória?",
									"Estudo técnico preliminar", "Folha de ponto", "Ata de reunião informal"),
							new Pergunta("Quem acompanha a execução de um contrato?", "O fiscal do contrato",
									"Qualquer visitante", "O fornecedor sozinho"))),
			"redacao", new Conteudo("Redação Oficial",
					"Padrões do Manual de Redação da Presidência da República aplicados aos documentos da Prefeitura.",
					List.of("Padrão oficial", "Documentos do dia a dia"),
					List.of("Ofício e memorando", "Pronomes de tratamento", "Ata e relatório", "Revisão do texto"),
					List.of(new Pergunta("Qual documento circula entre unidades de um mesmo órgão?", "Memorando",
							"Ofício externo", "Procuração"),
							new Pergunta("Qual pronome de tratamento se usa para o Prefeito?", "Vossa Excelência",
									"Vossa Senhoria", "Vossa Santidade"),
							new Pergunta("Qual característica se espera da redação oficial?",
									"Clareza e impessoalidade", "Linguagem coloquial", "Opinião pessoal"))),
			"pessoas", new Conteudo("Gestão de Pessoas",
					"Liderança, trabalho em equipe e desenvolvimento dos servidores.",
					List.of("Liderança e equipes", "Desenvolvimento e feedback"),
					List.of("O papel do líder", "Trabalho em equipe", "Feedback construtivo",
							"Plano de desenvolvimento"),
					List.of(new Pergunta("O que caracteriza um feedback construtivo?",
							"Ser específico, respeitoso e focado em melhorias", "Criticar a pessoa e não o trabalho",
							"Esperar o fim do ano para falar"),
							new Pergunta("Qual é um benefício do trabalho em equipe?",
									"Somar habilidades para obter resultados melhores", "Evitar qualquer divergência",
									"Dividir tarefas sem comunicação"),
							new Pergunta("O que é um plano de desenvolvimento individual?",
									"Metas de aprendizado e crescimento do servidor", "A lista de faltas do mês",
									"A escala de férias"))),
			"tecnologia", new Conteudo("Tecnologia e Inovação",
					"Serviços digitais, dados abertos e segurança da informação na Prefeitura.",
					List.of("Transformação digital", "Segurança da informação"),
					List.of("Serviços públicos digitais", "Dados abertos", "Senhas e autenticação",
							"Boas práticas contra golpes"),
					List.of(new Pergunta("O que são dados abertos?",
							"Dados públicos disponíveis para consulta e uso de todos", "Dados sigilosos de servidores",
							"Arquivos apagados do sistema"),
							new Pergunta("Qual é uma boa prática de senha?",
									"Usar senhas longas e diferentes em cada serviço", "Anotar a senha na mesa",
									"Compartilhar a senha com a equipe"),
							new Pergunta("O que fazer ao receber um e-mail suspeito pedindo a senha?",
									"Não clicar e avisar a área de segurança", "Responder com a senha",
									"Encaminhar a todos os colegas"))));

	private final ICursoRepositorio cursos;
	private final IModuloRepositorio modulos;
	private final IAulaRepositorio aulas;
	private final IMaterialRepositorio materiais;
	private final IArquivoMaterialArmazenamento arquivos;
	private final IProvaRepositorio provas;

	CursosDemonstracaoCriador(ICursoRepositorio cursos, IModuloRepositorio modulos, IAulaRepositorio aulas,
			IMaterialRepositorio materiais, IArquivoMaterialArmazenamento arquivos, IProvaRepositorio provas) {
		this.cursos = Objects.requireNonNull(cursos);
		this.modulos = Objects.requireNonNull(modulos);
		this.aulas = Objects.requireNonNull(aulas);
		this.materiais = Objects.requireNonNull(materiais);
		this.arquivos = Objects.requireNonNull(arquivos);
		this.provas = Objects.requireNonNull(provas);
	}

	/** Cria o curso da trilha para o professor dela. A trilha precisa estar em {@link #CONTEUDOS}. */
	void criar(String trilha, UsuarioIdentificador professor) {
		var conteudo = Objects.requireNonNull(CONTEUDOS.get(trilha), "Sem curso de demonstração para a trilha " + trilha);
		var curso = cursos.incluir(new Curso(Optional.empty(), conteudo.curso(), conteudo.descricao(),
				SituacaoCurso.PUBLICADO, new ProfessorIdentificador(professor.toString()))).getIdentificador()
				.orElseThrow();

		for (var posicaoModulo = 1; posicaoModulo <= conteudo.modulos().size(); posicaoModulo++) {
			var titulo = conteudo.modulos().get(posicaoModulo - 1);
			var modulo = modulos.incluir(new Modulo(Optional.empty(), curso, titulo,
					"Módulo " + posicaoModulo + " do curso " + conteudo.curso() + ".", posicaoModulo)).getIdentificador()
					.orElseThrow();
			for (var posicaoAula = 1; posicaoAula <= 2; posicaoAula++) {
				var indice = (posicaoModulo - 1) * 2 + posicaoAula - 1;
				var aula = aulas.incluir(new Aula(Optional.empty(), modulo, conteudo.aulas().get(indice),
						"Aula " + posicaoModulo + "." + posicaoAula + " de " + conteudo.curso() + ".",
						12 + indice * 4, VIDEOS.get(indice), posicaoAula, SituacaoAula.ATIVA)).getIdentificador()
						.orElseThrow();
				if (indice == 0) {
					materiaisDaPrimeiraAula(aula, trilha, conteudo);
				}
				if (indice == 1) {
					materiais.incluir(new Material(Optional.empty(), aula, "Vídeo complementar",
							"Um vídeo a mais sobre o tema da aula.", TipoMaterial.VIDEO_COMPLEMENTAR, VIDEOS.get(3)));
				}
			}
		}

		var questoes = new ArrayList<Questao>();
		for (var indice = 0; indice < conteudo.perguntas().size(); indice++) {
			questoes.add(questao(conteudo.perguntas().get(indice), indice));
		}
		provas.incluir(new Prova(Optional.empty(), curso, NOTA_DE_CORTE, questoes));
	}

	private void materiaisDaPrimeiraAula(AulaIdentificador aula, String trilha, Conteudo conteudo) {
		var nome = "guia-" + trilha + ".txt";
		var texto = "Guia do curso " + conteudo.curso() + "\n\n" + conteudo.descricao()
				+ "\n\nMódulos:\n- " + String.join("\n- ", conteudo.modulos()) + "\n";
		var referencia = arquivos.armazenar(
				new ArquivoMaterialConteudo(nome, "text/plain", texto.getBytes(StandardCharsets.UTF_8)));
		materiais.incluir(new Material(Optional.empty(), aula, "Guia do curso", "Resumo dos módulos e do conteúdo.",
				TipoMaterial.ARQUIVO, referencia));
		materiais.incluir(new Material(Optional.empty(), aula, "Portal da Prefeitura do Recife",
				"Serviços e informações da Prefeitura.", TipoMaterial.LINK_EXTERNO, "https://www.recife.pe.gov.br"));
	}

	/** A alternativa certa muda de posição de uma questão para outra, para o gabarito não ser sempre a primeira. */
	private static Questao questao(Pergunta pergunta, int indice) {
		var alternativas = new ArrayList<Alternativa>(List.of(new Alternativa(pergunta.errada1(), false),
				new Alternativa(pergunta.errada2(), false)));
		alternativas.add(indice % 3, new Alternativa(pergunta.certa(), true));
		return new Questao(pergunta.enunciado(), alternativas);
	}
}

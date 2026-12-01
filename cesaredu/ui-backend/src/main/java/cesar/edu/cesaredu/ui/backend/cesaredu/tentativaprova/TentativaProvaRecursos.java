package cesar.edu.cesaredu.ui.backend.cesaredu.tentativaprova;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.curso.CursoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.prova.Prova;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.RespostaDaTentativa;
import cesar.edu.cesaredu.dominio.cesaredu.tentativaprova.TentativaProva;

/** Recursos da realização da prova (MIRCIO-F1 RN7 a RN9). O gabarito só aparece na revisão de uma tentativa enviada. */
final class TentativaProvaRecursos {
	private TentativaProvaRecursos() {
	}

	/** Questão como o servidor a vê para responder: sem indicar qual alternativa é a correta. */
	record QuestaoRecurso(String enunciado, List<String> alternativas) {
	}

	record ProvaParaResponderRecurso(String prova, String curso, int notaCorte, int proximaTentativa,
			List<QuestaoRecurso> questoes) {
		static ProvaParaResponderRecurso de(Prova prova, CursoIdentificador curso, int proximaTentativa) {
			var questoes = prova.getQuestoes().stream().map(questao -> new QuestaoRecurso(questao.getEnunciado(),
					questao.getAlternativas().stream().map(alternativa -> alternativa.getTexto()).toList())).toList();
			return new ProvaParaResponderRecurso(prova.getIdentificador().orElseThrow().toString(), curso.toString(),
					prova.getNotaCorte(), proximaTentativa, questoes);
		}
	}

	record RespostaRecurso(String enunciado, String marcada, String correta, boolean acertou) {
		static RespostaRecurso de(RespostaDaTentativa resposta) {
			return new RespostaRecurso(resposta.getEnunciado(), resposta.getTextoMarcada(), resposta.getTextoCorreta(),
					resposta.isAcertou());
		}
	}

	record TentativaRecurso(String identificador, String prova, int numero, int nota, int notaCorteAplicada,
			boolean aprovada, int acertos, int totalQuestoes, Optional<Instant> enviadaEm,
			List<RespostaRecurso> respostas) {
		static TentativaRecurso de(TentativaProva tentativa) {
			var respostas = tentativa.getRespostas().stream().map(RespostaRecurso::de).toList();
			return new TentativaRecurso(tentativa.getIdentificador().orElseThrow().toString(),
					tentativa.getProva().toString(), tentativa.getNumero(), tentativa.getNota(),
					tentativa.getNotaCorteAplicada(), tentativa.isAprovada(),
					(int) respostas.stream().filter(RespostaRecurso::acertou).count(), respostas.size(),
					tentativa.getEnviadaEm(), respostas);
		}
	}
}

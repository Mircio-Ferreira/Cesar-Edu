package cesar.edu.cesaredu.ui.backend.cesaredu.comentario;

import java.util.List;

/** O comentário pai, na primeira posição, e as respostas por ordem de data. */
public record DiscussaoRecurso(List<MensagemRecurso> mensagens) {
}

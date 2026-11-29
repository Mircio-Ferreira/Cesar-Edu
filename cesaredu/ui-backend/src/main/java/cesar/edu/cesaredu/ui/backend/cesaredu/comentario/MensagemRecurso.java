package cesar.edu.cesaredu.ui.backend.cesaredu.comentario;

import java.time.Instant;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.aula.AulaIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.Comentario;
import cesar.edu.cesaredu.dominio.cesaredu.comentario.ComentarioIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

/** Mensagem da discussão, com o indicador de que o autor é o professor responsável (selo "Professor", RN3). */
public record MensagemRecurso(ComentarioIdentificador identificador, AulaIdentificador aula,
		UsuarioIdentificador autor, Optional<ComentarioIdentificador> comentarioPai, String conteudo, boolean editado,
		Optional<Instant> instante, boolean professor) {
	static MensagemRecurso de(Comentario comentario, boolean professor) {
		return new MensagemRecurso(comentario.getIdentificador().orElseThrow(), comentario.getAula(),
				comentario.getAutor(), comentario.getComentarioPai(), comentario.getConteudo(),
				comentario.isEditado(), comentario.getInstante(), professor);
	}
}

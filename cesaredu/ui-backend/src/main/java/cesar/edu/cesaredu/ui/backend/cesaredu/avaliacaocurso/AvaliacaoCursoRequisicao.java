package cesar.edu.cesaredu.ui.backend.cesaredu.avaliacaocurso;

import org.jspecify.annotations.Nullable;

import io.swagger.v3.oas.annotations.media.Schema;

/** Corpo do pedido de avaliação. A nota e o comentário são validados pelo domínio (422), não pelo formato do JSON. */
public record AvaliacaoCursoRequisicao(
		@Schema(description = "Nota em estrelas, de 1 a 5.", example = "4") int nota,
		@Schema(description = "Comentário opcional, com até 1000 caracteres.", example = "Conteúdo claro") @Nullable String comentario) {
}

package cesar.edu.cesaredu.ui.backend.cesaredu.aviso;

import java.time.Instant;
import java.util.Optional;

import cesar.edu.cesaredu.dominio.cesaredu.aviso.Aviso;
import cesar.edu.cesaredu.dominio.cesaredu.aviso.AvisoIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.trilha.TrilhaDeAprendizagemIdentificador;
import cesar.edu.cesaredu.dominio.cesaredu.usuario.UsuarioIdentificador;

/** Aviso do feed, com a sinalização de "editado" e a data da última atualização (RN4). */
public record AvisoRecurso(AvisoIdentificador identificador, TrilhaDeAprendizagemIdentificador trilha,
		UsuarioIdentificador gestor, String conteudo, Optional<Instant> instante, Optional<Instant> atualizadoEm,
		boolean editado, String gestorNome) {
	static AvisoRecurso de(Aviso aviso, String gestorNome) {
		return new AvisoRecurso(aviso.getIdentificador().orElseThrow(), aviso.getTrilha(), aviso.getGestor(),
				aviso.getConteudo(), aviso.getInstante(), aviso.getAtualizadoEm(), aviso.isEditado(), gestorNome);
	}
}

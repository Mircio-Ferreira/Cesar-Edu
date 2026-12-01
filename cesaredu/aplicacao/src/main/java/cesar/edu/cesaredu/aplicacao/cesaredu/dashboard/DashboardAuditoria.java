package cesar.edu.cesaredu.aplicacao.cesaredu.dashboard;

import java.time.Instant;

public record DashboardAuditoria(Instant instante, String parametros, long tempoRespostaMilissegundos) {
}

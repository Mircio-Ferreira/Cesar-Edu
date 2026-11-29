package cesar.edu.cesaredu.aplicacao.cesaredu.contas;

public interface ICredencialProvisoriaServico {
	String gerar();

	String codificar(String credencial);
}

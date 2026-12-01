import type { ReactNode } from 'react';
import type { UseQueryResult } from '@tanstack/react-query';
import { Carregando, ErroDaConsulta } from '../../aluno/componentes/Estados';

/**
 * Enquanto alguma consulta carrega ou se alguma falhou, devolve o indicador correspondente; quando todas estão
 * prontas, devolve `null` e a tela pode ler os dados.
 */
export function estadoDasConsultas(
  consultas: UseQueryResult<unknown>[],
  texto?: string,
): ReactNode | null {
  const falha = consultas.find((consulta) => consulta.isError);
  if (falha) {
    return <ErroDaConsulta erro={falha.error} />;
  }
  if (consultas.some((consulta) => consulta.isPending)) {
    return <Carregando texto={texto} />;
  }
  return null;
}

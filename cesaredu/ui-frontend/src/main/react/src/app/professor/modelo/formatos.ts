import type { MaterialProfessor } from '../api/professor-api';

/** Funções puras de apresentação das telas do professor, no formato dos textos do protótipo. */

/** "45 min", "1h 30 min" e "3 h", como o protótipo mostra a duração das aulas e a carga horária. */
export function formatarDuracao(minutos: number): string {
  if (minutos < 60) {
    return `${minutos} min`;
  }
  const horas = Math.floor(minutos / 60);
  const resto = minutos % 60;
  return resto === 0 ? `${horas} h` : `${horas}h ${resto} min`;
}

/** "5 B", "180 KB" e "2,4 MB". */
export function formatarTamanho(bytes: number): string {
  if (bytes < 1024) {
    return `${bytes} B`;
  }
  if (bytes < 1024 * 1024) {
    return `${Math.round(bytes / 1024)} KB`;
  }
  return `${(bytes / (1024 * 1024)).toFixed(1).replace('.', ',')} MB`;
}

/** "1 módulo", "3 módulos"; a forma plural recebe o texto completo, como "aulas". */
export function contar(quantidade: number, singular: string, plural: string): string {
  return `${quantidade} ${quantidade === 1 ? singular : plural}`;
}

/** Selo da extensão do material: PDF, PPT, DOC, LINK ou VÍDEO. */
export function extensaoDoMaterial(material: MaterialProfessor): string {
  if (material.tipo === 'LINK_EXTERNO') {
    return 'LINK';
  }
  if (material.tipo === 'VIDEO_COMPLEMENTAR') {
    return 'VÍDEO';
  }
  const ponto = material.nomeArquivo?.lastIndexOf('.') ?? -1;
  if (!material.nomeArquivo || ponto < 0) {
    return 'ARQ';
  }
  return material.nomeArquivo.slice(ponto + 1, ponto + 5).toUpperCase();
}

/** Linha de apoio do material: "Arquivo · 2,4 MB", "Link externo" ou "Vídeo complementar". */
export function detalheDoMaterial(material: MaterialProfessor): string {
  if (material.tipo === 'LINK_EXTERNO') {
    return 'Link externo';
  }
  if (material.tipo === 'VIDEO_COMPLEMENTAR') {
    return 'Vídeo complementar';
  }
  return material.tamanhoBytes === null
    ? 'Arquivo'
    : `Arquivo · ${formatarTamanho(material.tamanhoBytes)}`;
}

/** Duas letras do avatar: a inicial do primeiro e a do último nome, ou as duas primeiras letras de um nome só. */
export function iniciais(nome: string): string {
  const partes = nome.trim().split(/\s+/).filter(Boolean);
  if (partes.length === 0) {
    return '?';
  }
  if (partes.length === 1) {
    return partes[0]!.slice(0, 2).toUpperCase();
  }
  return (partes[0]![0]! + partes[partes.length - 1]![0]!).toUpperCase();
}

/** "agora", "há 40 min", "há 3 horas", "ontem" e "há 2 dias"; depois de uma semana, a data. */
export function tempoRelativo(instante: string, agora: Date = new Date()): string {
  const minutos = Math.floor((agora.getTime() - new Date(instante).getTime()) / 60_000);
  if (minutos < 1) {
    return 'agora';
  }
  if (minutos < 60) {
    return `há ${minutos} min`;
  }
  const horas = Math.floor(minutos / 60);
  if (horas < 24) {
    return horas === 1 ? 'há 1 hora' : `há ${horas} horas`;
  }
  const dias = Math.floor(horas / 24);
  if (dias === 1) {
    return 'ontem';
  }
  if (dias < 7) {
    return `há ${dias} dias`;
  }
  return new Date(instante).toLocaleDateString('pt-BR');
}

/** Nota de 0 a 100 na escala do protótipo, de 0 a 10, com vírgula: 84 vira "8,4". */
export function notaDeZeroADez(nota: number): string {
  return (nota / 10).toFixed(1).replace('.', ',');
}

/** Número inteiro de 1 em diante, como pedem a duração da aula e os campos numéricos. */
export function inteiroPositivo(texto: string): boolean {
  return /^\d+$/.test(texto.trim()) && Number(texto) >= 1;
}

/** Endereço HTTP ou HTTPS, como o backend exige do link da aula e dos materiais externos. */
export function urlHttp(texto: string): boolean {
  try {
    const url = new URL(texto.trim());
    return url.protocol === 'http:' || url.protocol === 'https:';
  } catch {
    return false;
  }
}

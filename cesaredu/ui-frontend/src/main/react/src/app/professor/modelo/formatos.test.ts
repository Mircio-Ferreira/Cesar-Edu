import {
  contar,
  detalheDoMaterial,
  extensaoDoMaterial,
  formatarDuracao,
  formatarTamanho,
  iniciais,
  inteiroPositivo,
  notaDeZeroADez,
  tempoRelativo,
  urlHttp,
} from './formatos';
import type { MaterialProfessor } from '../api/professor-api';

function material(parcial: Partial<MaterialProfessor>): MaterialProfessor {
  return {
    identificador: 1,
    aula: 1,
    titulo: 'Guia',
    descricao: 'd',
    tipo: 'ARQUIVO',
    referencia: 'r',
    nomeArquivo: 'guia.pdf',
    tamanhoBytes: 2_516_582,
    ...parcial,
  };
}

describe('formatos do professor', () => {
  it('formata a duração como o protótipo', () => {
    expect(formatarDuracao(12)).toBe('12 min');
    expect(formatarDuracao(45)).toBe('45 min');
    expect(formatarDuracao(90)).toBe('1h 30 min');
    expect(formatarDuracao(180)).toBe('3 h');
  });

  it('formata o tamanho do arquivo', () => {
    expect(formatarTamanho(5)).toBe('5 B');
    expect(formatarTamanho(184_320)).toBe('180 KB');
    expect(formatarTamanho(2_516_582)).toBe('2,4 MB');
  });

  it('conta no singular e no plural', () => {
    expect(contar(1, 'módulo', 'módulos')).toBe('1 módulo');
    expect(contar(3, 'módulo', 'módulos')).toBe('3 módulos');
    expect(contar(0, 'aula', 'aulas')).toBe('0 aulas');
  });

  it('descreve o material pelo tipo', () => {
    expect(extensaoDoMaterial(material({}))).toBe('PDF');
    expect(extensaoDoMaterial(material({ nomeArquivo: 'slides.pptx' }))).toBe('PPTX');
    expect(extensaoDoMaterial(material({ nomeArquivo: 'semextensao' }))).toBe('ARQ');
    expect(extensaoDoMaterial(material({ tipo: 'LINK_EXTERNO' }))).toBe('LINK');
    expect(extensaoDoMaterial(material({ tipo: 'VIDEO_COMPLEMENTAR' }))).toBe('VÍDEO');
    expect(detalheDoMaterial(material({}))).toBe('Arquivo · 2,4 MB');
    expect(detalheDoMaterial(material({ tamanhoBytes: null }))).toBe('Arquivo');
    expect(detalheDoMaterial(material({ tipo: 'LINK_EXTERNO' }))).toBe('Link externo');
    expect(detalheDoMaterial(material({ tipo: 'VIDEO_COMPLEMENTAR' }))).toBe('Vídeo complementar');
  });

  it('tira as iniciais do nome', () => {
    expect(iniciais('Roberto Lacerda')).toBe('RL');
    expect(iniciais('Ana Beatriz de Lima')).toBe('AL');
    expect(iniciais('professor')).toBe('PR');
    expect(iniciais('  ')).toBe('?');
  });

  it('diz há quanto tempo foi o comentário', () => {
    const agora = new Date('2026-03-10T12:00:00Z');
    expect(tempoRelativo('2026-03-10T11:59:40Z', agora)).toBe('agora');
    expect(tempoRelativo('2026-03-10T11:20:00Z', agora)).toBe('há 40 min');
    expect(tempoRelativo('2026-03-10T11:00:00Z', agora)).toBe('há 1 hora');
    expect(tempoRelativo('2026-03-10T09:00:00Z', agora)).toBe('há 3 horas');
    expect(tempoRelativo('2026-03-09T11:00:00Z', agora)).toBe('ontem');
    expect(tempoRelativo('2026-03-08T11:00:00Z', agora)).toBe('há 2 dias');
    expect(tempoRelativo('2026-02-01T11:00:00Z', agora)).toMatch(/^\d{2}\/\d{2}\/\d{4}$/);
  });

  it('converte a nota para a escala de 0 a 10', () => {
    expect(notaDeZeroADez(84)).toBe('8,4');
    expect(notaDeZeroADez(100)).toBe('10,0');
    expect(notaDeZeroADez(0)).toBe('0,0');
  });

  it('valida números inteiros positivos e endereços HTTP', () => {
    expect(inteiroPositivo('15')).toBe(true);
    expect(inteiroPositivo(' 1 ')).toBe(true);
    expect(inteiroPositivo('0')).toBe(false);
    expect(inteiroPositivo('1,5')).toBe(false);
    expect(inteiroPositivo('')).toBe(false);
    expect(urlHttp('https://exemplo.com/a')).toBe(true);
    expect(urlHttp('http://exemplo.com')).toBe(true);
    expect(urlHttp('ftp://exemplo.com')).toBe(false);
    expect(urlHttp('exemplo.com')).toBe(false);
  });
});

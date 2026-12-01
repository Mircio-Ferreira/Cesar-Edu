import { useState } from 'react';

const ESTILO_DA_MIDIA = { width: '100%', height: '100%', border: 0, borderRadius: 12, background: '#000' } as const;
const ESTILO_DA_MENSAGEM = { padding: 24, textAlign: 'center' } as const;

type Fonte = { tipo: 'embutida'; endereco: string } | { tipo: 'arquivo'; endereco: string } | { tipo: 'erro'; mensagem: string };

/** Reconhece links do YouTube e do Vimeo, que só tocam embutidos pelo endereço de incorporação. */
function resolverFonte(valor: string): Fonte {
  const texto = valor.trim();
  if (texto === '') {
    return { tipo: 'erro', mensagem: 'Esta aula não tem um vídeo cadastrado.' };
  }
  let url: URL;
  try {
    url = new URL(texto);
  } catch {
    return { tipo: 'erro', mensagem: 'O endereço do vídeo desta aula não é válido.' };
  }
  if (url.protocol !== 'http:' && url.protocol !== 'https:') {
    return { tipo: 'erro', mensagem: 'O endereço do vídeo desta aula não é válido.' };
  }
  const host = url.hostname.replace(/^www\./, '');
  if (host === 'youtu.be') {
    return embutida(`https://www.youtube.com/embed/${url.pathname.slice(1)}`, url.pathname.length > 1);
  }
  if (host === 'youtube.com' || host === 'm.youtube.com') {
    const identificador = url.searchParams.get('v') ?? url.pathname.replace(/^\/(embed|shorts)\//, '');
    const reconhecido = url.searchParams.has('v') || /^\/(embed|shorts)\//.test(url.pathname);
    return embutida(`https://www.youtube.com/embed/${identificador}`, reconhecido && identificador !== '');
  }
  if (host === 'vimeo.com') {
    const identificador = url.pathname.slice(1);
    return embutida(`https://player.vimeo.com/video/${identificador}`, /^\d+$/.test(identificador));
  }
  return { tipo: 'arquivo', endereco: url.toString() };
}

function embutida(endereco: string, valida: boolean): Fonte {
  return valida
    ? { tipo: 'embutida', endereco }
    : { tipo: 'erro', mensagem: 'O endereço do vídeo desta aula não é válido.' };
}

function Mensagem({ texto }: { texto: string }) {
  return (
    <div role="alert" style={ESTILO_DA_MENSAGEM}>
      <b>Não foi possível exibir o vídeo.</b>
      <div className="small" style={{ marginTop: 6 }}>
        {texto}
      </div>
    </div>
  );
}

function Tocador({ endereco, titulo }: { endereco: string; titulo: string }) {
  const fonte = resolverFonte(endereco);
  const [falhou, setFalhou] = useState(false);

  if (fonte.tipo === 'erro') {
    return <Mensagem texto={fonte.mensagem} />;
  }
  if (fonte.tipo === 'embutida') {
    return (
      <iframe
        title={titulo}
        src={fonte.endereco}
        style={ESTILO_DA_MIDIA}
        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
        allowFullScreen
      />
    );
  }
  if (falhou) {
    return <Mensagem texto="O endereço não respondeu, o arquivo não existe ou o formato não é suportado pelo navegador." />;
  }
  return (
    <video
      aria-label={titulo}
      src={fonte.endereco}
      style={ESTILO_DA_MIDIA}
      controls
      preload="metadata"
      onError={() => setFalhou(true)}
    />
  );
}

/**
 * Exibe o vídeo da aula a partir do endereço cadastrado. Links do YouTube e do Vimeo tocam embutidos; os demais são
 * tratados como arquivo de vídeo. Sem endereço, com endereço inválido ou quando o navegador não consegue carregar o
 * arquivo, mostra uma mensagem de erro no lugar do player.
 */
export function PlayerDeVideo({ endereco, titulo }: { endereco: string; titulo: string }) {
  return (
    <div className="video">
      <Tocador key={endereco} endereco={endereco} titulo={titulo} />
    </div>
  );
}

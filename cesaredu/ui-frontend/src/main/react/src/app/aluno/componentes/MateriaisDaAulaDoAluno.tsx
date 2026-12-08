import type { MaterialProfessor } from '../../professor/api/professor-api';
import {
  detalheDoMaterial,
  extensaoDoMaterial,
  urlHttp,
} from '../../professor/modelo/formatos';

/** Link para abrir ou baixar o material: o arquivo vem do backend; o link externo e o vídeo só abrem se forem http(s). */
function AcaoDoMaterial({ material }: { material: MaterialProfessor }) {
  if (material.tipo === 'ARQUIVO') {
    return (
      <a
        className="ce-btn sec sm"
        href={`/backend/materiais/${material.identificador}/arquivo`}
        aria-label={`Baixar ${material.titulo}`}
      >
        Baixar
      </a>
    );
  }
  if (!urlHttp(material.referencia)) {
    return <span className="small muted">Endereço inválido</span>;
  }
  return (
    <a
      className="ce-btn sec sm"
      href={material.referencia}
      target="_blank"
      rel="noopener noreferrer"
      aria-label={`Abrir ${material.titulo}`}
    >
      Abrir
    </a>
  );
}

/** Materiais da aula (aluno-aula.html), só para ler: o servidor baixa ou abre, quem edita é o professor. */
export function MateriaisDaAulaDoAluno({ materiais }: { materiais: MaterialProfessor[] }) {
  return (
    <div className="ce-card compact">
      <h2>Materiais da aula</h2>
      <div className="ce-col" style={{ gap: 10 }}>
        {materiais.length === 0 && <p className="muted">Esta aula não tem materiais.</p>}
        {materiais.map((material) => (
          <div key={material.identificador} className="mat">
            <div className="ext">{extensaoDoMaterial(material)}</div>
            <div className="grow">
              <b className="strong">{material.titulo}</b>
              <div className="small muted">{detalheDoMaterial(material)}</div>
              {material.descricao && <div className="small muted">{material.descricao}</div>}
            </div>
            <AcaoDoMaterial material={material} />
          </div>
        ))}
      </div>
    </div>
  );
}

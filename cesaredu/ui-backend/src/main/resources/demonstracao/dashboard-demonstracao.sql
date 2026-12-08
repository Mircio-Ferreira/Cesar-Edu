-- Carga para demonstrar o dashboard do gestor da trilha "atendimento" (gestor-atendimento / gestor-atendimento).
-- Complementa dados-demonstracao.sql: 36 servidores a mais, 6 cursos a mais e 12 meses de histórico, com matrículas
-- em vários estágios, aulas concluídas em datas espalhadas, tentativas de prova com notas variadas, avaliações e
-- acessos recentes ou estagnados. Nenhuma linha anterior é alterada, exceto o resumo de avaliações dos cursos.
-- Os relacionamentos são resolvidos por login e título, então nenhum identificador gerado é fixado aqui.

-- 1. Servidores a mais na trilha. A senha é a mesma de servidor-atendimento e eles não são usados para entrar.
insert into USU_USUARIO
       (USU_NOME, USU_CPF, USU_EMAIL_CONTATO, USU_PERFIL, USU_ATIVO, USU_CREDENCIAL_CODIFICADA,
        USU_ALTERACAO_CREDENCIAL_PENDENTE)
select concat(array_get(array['Alice', 'Bernardo', 'Clara', 'Davi', 'Eduarda', 'Fabiano', 'Giovana', 'Heitor',
                              'Ingrid', 'Jonas', 'Karina', 'Leandro', 'Manuela', 'Nicolas', 'Olívia', 'Paulo',
                              'Quésia', 'Rafael', 'Sabrina', 'Tales', 'Úrsula', 'Valter', 'Wanessa', 'Yuri'],
                        mod(r.X - 1, 24) + 1),
              ' ',
              array_get(array['Silva', 'Santos', 'Oliveira', 'Souza', 'Pereira', 'Costa', 'Rodrigues', 'Almeida',
                              'Nascimento', 'Lima', 'Araújo', 'Fernandes', 'Carvalho', 'Gomes', 'Martins', 'Rocha',
                              'Ribeiro', 'Alves', 'Monteiro', 'Mendes'],
                        mod((r.X - 1) * 7 + (r.X - 1) / 24 * 5, 20) + 1)),
       concat('91000', lpad(cast(r.X as varchar), 6, '0')),
       concat('painel.', lpad(cast(r.X as varchar), 2, '0'), '@demo.cesaredu.local'),
       'SERVIDOR',
       true,
       (select USU_CREDENCIAL_CODIFICADA from USU_USUARIO where USU_EMAIL_CONTATO = 'servidor-atendimento'),
       false
  from system_range(1, 36) r;

insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA)
select u.USU_ID, t.TDA_ID, true
  from USU_USUARIO u
 cross join TDA_TRILHA_APRENDIZAGEM t
 where u.USU_EMAIL_CONTATO like 'painel.%@demo.cesaredu.local'
   and t.TDA_NOME = 'atendimento';

-- 2. Seis cursos a mais do professor da trilha, cada um com dois módulos, quatro aulas e uma prova de três questões.
insert into CUR_CURSO (CUR_TITULO, CUR_DESCRICAO, CUR_SITUACAO, CUR_PROFESSOR)
select n.TITULO, n.DESCRICAO, 'PUBLICADO', cast(p.USU_ID as varchar)
  from (values
        ('Atendimento Digital', 'Canais online, chat e protocolo eletrônico no atendimento ao cidadão.'),
        ('Ouvidoria e Reclamações', 'Como receber, registrar e responder manifestações do cidadão no prazo.'),
        ('Comunicação Não Violenta', 'Técnicas de diálogo respeitoso em situações de conflito no balcão.'),
        ('Acessibilidade e Inclusão', 'Atendimento a pessoas com deficiência, idosos e grupos prioritários.'),
        ('Gestão de Documentos', 'Protocolo, arquivo e tramitação de documentos na Prefeitura.'),
        ('Qualidade e Satisfação', 'Pesquisas de satisfação e indicadores de qualidade do atendimento.')
       ) as n(TITULO, DESCRICAO)
 cross join USU_USUARIO p
 where p.USU_EMAIL_CONTATO = 'professor-atendimento'
   and not exists (select 1 from CUR_CURSO c
                    where c.CUR_TITULO = n.TITULO and c.CUR_PROFESSOR = cast(p.USU_ID as varchar));

insert into MOD_MODULO (CUR_ID, MOD_TITULO, MOD_DESCRICAO, MOD_POSICAO)
select c.CUR_ID,
       case pos.POSICAO when 1 then 'Fundamentos' else 'Prática' end,
       concat('Módulo ', pos.POSICAO, ' do curso ', c.CUR_TITULO, '.'),
       pos.POSICAO
  from CUR_CURSO c
 cross join (values (1), (2)) as pos(POSICAO)
 where c.CUR_PROFESSOR = (select cast(USU_ID as varchar) from USU_USUARIO where USU_EMAIL_CONTATO = 'professor-atendimento')
   and not exists (select 1 from MOD_MODULO m where m.CUR_ID = c.CUR_ID);

insert into AUL_AULA
       (MOD_ID, AUL_TITULO, AUL_DESCRICAO, AUL_DURACAO_MINUTOS, AUL_CONTEUDO, AUL_POSICAO, AUL_SITUACAO)
select m.MOD_ID,
       concat('Aula ', m.MOD_POSICAO, '.', pos.POSICAO, ' · ', c.CUR_TITULO),
       concat('Conteúdo da aula ', m.MOD_POSICAO, '.', pos.POSICAO, ' de ', c.CUR_TITULO, '.'),
       30 + 5 * mod(c.CUR_ID * 3 + m.MOD_POSICAO * 2 + pos.POSICAO * 5, 7),
       'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4',
       pos.POSICAO,
       'ATIVA'
  from MOD_MODULO m
  join CUR_CURSO c on c.CUR_ID = m.CUR_ID
 cross join (values (1), (2)) as pos(POSICAO)
 where c.CUR_PROFESSOR = (select cast(USU_ID as varchar) from USU_USUARIO where USU_EMAIL_CONTATO = 'professor-atendimento')
   and not exists (select 1 from AUL_AULA a where a.MOD_ID = m.MOD_ID);

insert into PRO_PROVA (CUR_ID, PRO_NOTA_CORTE)
select c.CUR_ID, 70
  from CUR_CURSO c
 where c.CUR_PROFESSOR = (select cast(USU_ID as varchar) from USU_USUARIO where USU_EMAIL_CONTATO = 'professor-atendimento')
   and not exists (select 1 from PRO_PROVA p where p.CUR_ID = c.CUR_ID);

insert into QUE_QUESTAO (PRO_ID, QUE_INDICE, QUE_ENUNCIADO)
select p.PRO_ID, q.INDICE,
       case q.INDICE
            when 0 then concat('Qual é o objetivo principal do curso ', c.CUR_TITULO, '?')
            when 1 then 'Qual postura se espera do servidor no contato com o cidadão?'
            else 'O que fazer quando a demanda não é da sua área?'
       end
  from PRO_PROVA p
  join CUR_CURSO c on c.CUR_ID = p.CUR_ID
 cross join (values (0), (1), (2)) as q(INDICE)
 where not exists (select 1 from QUE_QUESTAO x where x.PRO_ID = p.PRO_ID);

insert into ALT_ALTERNATIVA (QUE_ID, ALT_INDICE, ALT_TEXTO, ALT_CORRETA)
select q.QUE_ID, a.INDICE,
       case when a.INDICE = mod(q.QUE_INDICE, 3) then 'Atender com clareza, respeito e eficiência'
            when a.INDICE = mod(q.QUE_INDICE + 1, 3) then 'Priorizar a rapidez, mesmo sem orientar'
            else 'Deixar a demanda para outro momento' end,
       a.INDICE = mod(q.QUE_INDICE, 3)
  from QUE_QUESTAO q
 cross join (values (0), (1), (2)) as a(INDICE)
 where not exists (select 1 from ALT_ALTERNATIVA x where x.QUE_ID = q.QUE_ID);

-- 3. Matrículas nos cursos. Os servidores entram em cerca de 60% dos cursos, com mais matrículas nos meses recentes.
-- A idade da matrícula e a duração "típica" do curso definem o avanço: as mais antigas tendem a estar concluídas,
-- as recentes em andamento, e algumas ficam paradas ou sem início.
set @BASE = (select coalesce(max(MTC_ID), 0) from MTC_MATRICULA_CURSO);

insert into MTC_MATRICULA_CURSO
       (CUR_ID, MTC_SERVIDOR, MTC_SITUACAO, MTC_PERCENTUAL_CONCLUSAO, MTC_DATA_MATRICULA)
select y.CUR_ID,
       y.SERVIDOR,
       case when y.PCT >= 100 then 'CONCLUIDA' else 'ATIVA' end,
       y.PCT,
       dateadd('HOUR', 9, cast(y.DATA_MAT as timestamp))
  from (select x.CUR_ID, x.SERVIDOR, x.DATA_MAT,
               case when mod(x.H1, 11) = 0 or mod(x.SRN, 9) = 0 then 0
                    when mod(x.H2, 9) = 0 and mod(x.SRN, 4) <> 0
                         then least(60, cast(5 * floor(least(100, 100.0 * x.IDADE / x.DURACAO) / 5) as integer))
                    else cast(5 * floor(least(100, 100.0 * x.IDADE / x.DURACAO) / 5) as integer)
               end as PCT
          from (select w.CUR_ID, w.SERVIDOR, w.DATA_MAT, w.H1, w.H2, w.SRN, w.DURACAO,
                       datediff('DAY', w.DATA_MAT, current_date) as IDADE
                  from (select v.CUR_ID, v.SERVIDOR, v.H1, v.H2, v.SRN, v.DURACAO,
                               dateadd('DAY',
                                       -1 * least(v.DIA, case when v.MESES = 0 then extract(day from current_date) - 1
                                                              else 27 end),
                                       dateadd('MONTH', -1 * v.MESES, current_date)) as DATA_MAT
                          from (select c.CUR_ID,
                                       cast(s.USU_ID as varchar) as SERVIDOR,
                                       s.RN as SRN,
                                       mod(s.RN * 31 + c.RN * 17, 101) as H1,
                                       mod(s.RN * 13 + c.RN * 29, 103) as H2,
                                       25 + mod(s.RN * 7, 30) + c.RN * 12 as DURACAO,
                                       mod(s.RN * 19 + c.RN * 7, 28) as DIA,
                                       cast(floor(12 * power(mod(s.RN * 37 + c.RN * 19 + 7, 100) / 100.0, 1.25))
                                            as integer) as MESES
                                  from (select u.USU_ID, row_number() over (order by u.USU_ID) as RN
                                          from USU_USUARIO u
                                          join MTR_MATRICULA_TRILHA mt on mt.USU_ID = u.USU_ID and mt.MTR_ATIVA = true
                                          join TDA_TRILHA_APRENDIZAGEM t on t.TDA_ID = mt.TDA_ID
                                         where t.TDA_NOME = 'atendimento' and u.USU_PERFIL = 'SERVIDOR') s
                                 cross join (select c0.CUR_ID, row_number() over (order by c0.CUR_ID) as RN
                                               from CUR_CURSO c0
                                              where c0.CUR_PROFESSOR = (select cast(USU_ID as varchar) from USU_USUARIO
                                                                         where USU_EMAIL_CONTATO = 'professor-atendimento')) c
                                 where mod(s.RN * 7 + c.RN * 5, 10) < case mod(s.RN, 5) when 0 then 2 when 1 then 3 else 7 end) v) w) x) y
 where not exists (select 1 from MTC_MATRICULA_CURSO e
                    where e.CUR_ID = y.CUR_ID and e.MTC_SERVIDOR = y.SERVIDOR);

-- 4. Uma linha de progresso por aula; as aulas concluídas se espalham entre a matrícula e hoje.
insert into PRA_PROGRESSO_AULA (MTC_ID, AUL_ID, PRA_CONCLUIDA, PRA_DATA_CONCLUSAO)
select a.MTC_ID,
       a.AUL_ID,
       a.K <= a.FEITAS,
       case when a.K = a.FEITAS and a.FEITAS < a.N
            then greatest(a.DATA_MAT, dateadd('DAY', -1 * mod(a.MTC_ID, 8), current_date))
            when a.K <= a.FEITAS
            then least(current_date, dateadd('DAY', cast(floor(a.IDADE * ((a.K - 1) / (a.N * 1.0) * 0.5 + 0.5 * power(a.K / (a.N + 1.0), 0.5))) as integer), a.DATA_MAT))
            else null end
  from (select mtc.MTC_ID, au.AUL_ID,
               cast(mtc.MTC_DATA_MATRICULA as date) as DATA_MAT,
               datediff('DAY', cast(mtc.MTC_DATA_MATRICULA as date), current_date) as IDADE,
               row_number() over (partition by mtc.MTC_ID order by mo.MOD_POSICAO, au.AUL_POSICAO) as K,
               count(*) over (partition by mtc.MTC_ID) as N,
               floor(count(*) over (partition by mtc.MTC_ID) * mtc.MTC_PERCENTUAL_CONCLUSAO / 100.0) as FEITAS
          from MTC_MATRICULA_CURSO mtc
          join MOD_MODULO mo on mo.CUR_ID = mtc.CUR_ID
          join AUL_AULA au on au.MOD_ID = mo.MOD_ID
         where mtc.MTC_ID > @BASE) a;

-- 5. Acessos: a maioria acessou nos últimos dias; um em cada seis está parado há mais de um mês (evasão).
insert into LES_LOG_ESTUDO (LES_SERVIDOR, LES_DATA)
select cast(s.USU_ID as varchar),
       case when mod(s.RN, 6) = 0 then dateadd('DAY', -1 * (30 + mod(s.RN * 3, 40)), current_date)
            else dateadd('DAY', -1 * mod(s.RN, 10), current_date) end
  from (select u.USU_ID, row_number() over (order by u.USU_ID) as RN
          from USU_USUARIO u
         where u.USU_EMAIL_CONTATO like 'painel.%@demo.cesaredu.local') s;

-- 6. Provas: a primeira tentativa de quem passou da metade do curso; quem não atingiu o corte tenta de novo.
insert into TEN_TENTATIVA_PROVA (PRO_ID, MTC_ID, TEN_NUMERO, TEN_NOTA, TEN_NOTA_CORTE_APLICADA, TEN_ENVIADA_EM)
select p.PRO_ID, m.MTC_ID, 1,
       case when mod(m.MTC_ID, 11) = 0 then mod(m.MTC_ID * 5, 55)
            else least(100, 25 + mod(m.MTC_ID * 13, 30) + mod(m.MTC_ID * 7, 30) + mod(m.MTC_ID * 11, 30)
                              + mod(m.MTC_ID * 3, 20)) end,
       p.PRO_NOTA_CORTE,
       least(dateadd('HOUR', -2, current_timestamp),
             dateadd('DAY', cast(floor(0.6 * datediff('DAY', cast(m.MTC_DATA_MATRICULA as date), current_date)) as integer),
                     m.MTC_DATA_MATRICULA))
  from MTC_MATRICULA_CURSO m
  join PRO_PROVA p on p.CUR_ID = m.CUR_ID
 where m.MTC_ID > @BASE and m.MTC_PERCENTUAL_CONCLUSAO >= 50;

insert into TEN_TENTATIVA_PROVA (PRO_ID, MTC_ID, TEN_NUMERO, TEN_NOTA, TEN_NOTA_CORTE_APLICADA, TEN_ENVIADA_EM)
select t.PRO_ID, t.MTC_ID, 2,
       least(100, t.TEN_NOTA + 18 + mod(t.MTC_ID * 7, 30)),
       t.TEN_NOTA_CORTE_APLICADA,
       least(dateadd('HOUR', -1, current_timestamp), dateadd('DAY', 2, t.TEN_ENVIADA_EM))
  from TEN_TENTATIVA_PROVA t
 where t.MTC_ID > @BASE and t.TEN_NUMERO = 1 and t.TEN_NOTA < t.TEN_NOTA_CORTE_APLICADA and mod(t.MTC_ID, 2) = 0;

insert into TEN_TENTATIVA_PROVA (PRO_ID, MTC_ID, TEN_NUMERO, TEN_NOTA, TEN_NOTA_CORTE_APLICADA, TEN_ENVIADA_EM)
select t.PRO_ID, t.MTC_ID, 3,
       least(100, t.TEN_NOTA + 15 + mod(t.MTC_ID * 5, 20)),
       t.TEN_NOTA_CORTE_APLICADA,
       least(current_timestamp, dateadd('DAY', 3, t.TEN_ENVIADA_EM))
  from TEN_TENTATIVA_PROVA t
 where t.MTC_ID > @BASE and t.TEN_NUMERO = 2 and t.TEN_NOTA < t.TEN_NOTA_CORTE_APLICADA and mod(t.MTC_ID, 3) = 0;

-- 7. Avaliações de quem avançou bastante e o resumo por curso (recalculado com as avaliações de todos).
insert into AVC_AVALIACAO_CURSO (MTC_ID, AVC_NOTA, AVC_COMENTARIO, AVC_ATUALIZADO_EM)
select m.MTC_ID,
       case when mod(m.MTC_ID, 10) = 0 and mod(m.MTC_ID, 3) = 0 then 2
            when mod(m.MTC_ID, 10) in (1, 2) then 3
            when mod(m.MTC_ID, 10) in (3, 4, 5) then 4
            else 5 end,
       array_get(array['Conteúdo claro e objetivo.', 'Os exemplos ajudaram na minha rotina.',
                       'Gostei das aulas, mas faltou um pouco de prática.', 'Muito bom para quem atende o público.',
                       'Recomendo para toda a equipe.'], mod(m.MTC_ID, 5) + 1),
       least(current_timestamp,
             dateadd('DAY', cast(floor(0.8 * datediff('DAY', cast(m.MTC_DATA_MATRICULA as date), current_date)) as integer),
                     m.MTC_DATA_MATRICULA))
  from MTC_MATRICULA_CURSO m
 where m.MTC_ID > @BASE and m.MTC_PERCENTUAL_CONCLUSAO >= 75 and mod(m.MTC_ID, 3) <> 0;

delete from RAC_RESUMO_AVALIACAO_CURSO
 where CUR_ID in (select CUR_ID from CUR_CURSO
                   where CUR_PROFESSOR = (select cast(USU_ID as varchar) from USU_USUARIO
                                           where USU_EMAIL_CONTATO = 'professor-atendimento'));

insert into RAC_RESUMO_AVALIACAO_CURSO (CUR_ID, RAC_MEDIA, RAC_TOTAL)
select m.CUR_ID, avg(cast(a.AVC_NOTA as double)), count(*)
  from AVC_AVALIACAO_CURSO a
  join MTC_MATRICULA_CURSO m on m.MTC_ID = a.MTC_ID
 where m.CUR_ID in (select CUR_ID from CUR_CURSO
                     where CUR_PROFESSOR = (select cast(USU_ID as varchar) from USU_USUARIO
                                             where USU_EMAIL_CONTATO = 'professor-atendimento'))
 group by m.CUR_ID;

-- 8. Visualização salva com todo o histórico, a meta mensal de horas e o registro de auditoria. É o marcador da carga.
insert into DGC_DASHBOARD_CONFIGURACAO
       (DGC_GESTOR, DGC_NOME, DGC_TRILHA, DGC_CURSO, DGC_PERIODO, DGC_STATUS,
        DGC_LAYOUT, DGC_META_HORAS_MENSAIS, DGC_ATUALIZADO_EM)
select g.USU_ID,
       'Demonstração - painel de gráficos',
       cast(t.TDA_ID as varchar),
       '',
       'todos',
       '',
       '{"ordem":["indicadores","cursos","servidores"]}',
       40,
       current_timestamp
  from USU_USUARIO g
  join TDA_TRILHA_APRENDIZAGEM t on t.USU_ID = g.USU_ID
 where g.USU_EMAIL_CONTATO = 'gestor-atendimento';

insert into DGL_DASHBOARD_LOG_CONSULTA (DGL_GESTOR, DGL_PARAMETROS, DGL_INSTANTE, DGL_TEMPO_RESPOSTA_MS)
select g.USU_ID,
       concat('trilha=&curso=&periodo=', array_get(array['30', '90', 'ano', 'todos'], mod(r.X, 4) + 1), '&status=',
              array_get(array['', 'andamento', 'concluido', 'nao_iniciado'], mod(r.X, 3) + 1)),
       dateadd('HOUR', -1 * (r.X * 7), current_timestamp),
       30 + mod(r.X * 13, 90)
  from USU_USUARIO g
 cross join system_range(1, 12) r
 where g.USU_EMAIL_CONTATO = 'gestor-atendimento';

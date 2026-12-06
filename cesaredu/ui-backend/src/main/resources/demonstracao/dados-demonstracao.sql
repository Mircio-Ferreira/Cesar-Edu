-- Carga de atividade para as contas documentadas em CONTAS-DE-SERVIDORES.md.
-- Os relacionamentos são resolvidos pelos logins, portanto nenhum identificador gerado é fixado no script.

-- Todos os servidores são matriculados no curso de sua área. A posição na equipe distribui avanços e períodos
-- diferentes, permitindo demonstrar indicadores recentes e históricos sem perder a coerência entre as telas.
insert into MTC_MATRICULA_CURSO
       (CUR_ID, MTC_SERVIDOR, MTC_SITUACAO, MTC_PERCENTUAL_CONCLUSAO, MTC_DATA_MATRICULA)
select equipe.CUR_ID,
       cast(equipe.USU_ID as varchar),
       case when equipe.POSICAO in (1, 6) then 'CONCLUIDA' else 'ATIVA' end,
       case equipe.POSICAO
            when 1 then 100
            when 2 then 75
            when 3 then 50
            when 4 then 25
            when 5 then 0
            when 6 then 100
            else 50
       end,
       dateadd('DAY',
               case equipe.POSICAO
                    when 1 then -28
                    when 2 then -21
                    when 3 then -16
                    when 4 then -10
                    when 5 then -5
                    when 6 then -90
                    else -210
               end,
               current_timestamp)
  from (select c.CUR_ID,
               s.USU_ID,
               row_number() over (partition by t.TDA_ID order by s.USU_ID) as POSICAO
          from TDA_TRILHA_APRENDIZAGEM t
          join VPT_VINCULO_PROFESSOR_TRILHA v on v.TDA_ID = t.TDA_ID
          join CUR_CURSO c on c.CUR_PROFESSOR = cast(v.USU_ID as varchar)
          join MTR_MATRICULA_TRILHA m on m.TDA_ID = t.TDA_ID and m.MTR_ATIVA = true
          join USU_USUARIO s on s.USU_ID = m.USU_ID and s.USU_PERFIL = 'SERVIDOR') equipe;

-- Há um registro de progresso para cada aula, inclusive as ainda não concluídas.
insert into PRA_PROGRESSO_AULA (MTC_ID, AUL_ID, PRA_CONCLUIDA, PRA_DATA_CONCLUSAO)
select mtc.MTC_ID,
       a.AUL_ID,
       ((mo.MOD_POSICAO - 1) * 2 + a.AUL_POSICAO) <= (mtc.MTC_PERCENTUAL_CONCLUSAO / 25),
       case when ((mo.MOD_POSICAO - 1) * 2 + a.AUL_POSICAO) <= (mtc.MTC_PERCENTUAL_CONCLUSAO / 25)
            then dateadd('DAY', -1 * (6 - ((mo.MOD_POSICAO - 1) * 2 + a.AUL_POSICAO)), current_date)
            else null end
  from MTC_MATRICULA_CURSO mtc
  join MOD_MODULO mo on mo.CUR_ID = mtc.CUR_ID
  join AUL_AULA a on a.MOD_ID = mo.MOD_ID;

-- Quem já iniciou o curso tem acessos nos últimos três dias; quem está em 0% exemplifica uma pessoa estagnada.
insert into LES_LOG_ESTUDO (LES_SERVIDOR, LES_DATA)
select mtc.MTC_SERVIDOR, dateadd('DAY', -dias.DIA, current_date)
  from MTC_MATRICULA_CURSO mtc
 cross join (values (0), (1), (2)) as dias(DIA)
 where mtc.MTC_PERCENTUAL_CONCLUSAO > 0
union all
select mtc.MTC_SERVIDOR, dateadd('DAY', -20, current_date)
  from MTC_MATRICULA_CURSO mtc
 where mtc.MTC_PERCENTUAL_CONCLUSAO = 0;

-- Certificados para todas as matrículas concluídas.
insert into CER_CERTIFICADO (MTC_ID, CER_DATA_EMISSAO)
select MTC_ID, dateadd('DAY', -1, current_date)
  from MTC_MATRICULA_CURSO
 where MTC_PERCENTUAL_CONCLUSAO = 100;

-- Tentativas para quem chegou à metade do curso. As notas possíveis refletem as três questões de cada prova.
insert into TEN_TENTATIVA_PROVA
       (PRO_ID, MTC_ID, TEN_NUMERO, TEN_NOTA, TEN_NOTA_CORTE_APLICADA, TEN_ENVIADA_EM)
select p.PRO_ID,
       mtc.MTC_ID,
       1,
       case mtc.MTC_PERCENTUAL_CONCLUSAO when 100 then 100 when 75 then 67 else 33 end,
       p.PRO_NOTA_CORTE,
       dateadd('HOUR', -12, current_timestamp)
  from MTC_MATRICULA_CURSO mtc
  join PRO_PROVA p on p.CUR_ID = mtc.CUR_ID
 where mtc.MTC_PERCENTUAL_CONCLUSAO >= 50;

-- Cópia das respostas para a tela de revisão de prova.
insert into RTP_RESPOSTA_TENTATIVA
       (TEN_ID, RTP_INDICE, RTP_ENUNCIADO, RTP_MARCADA, RTP_CORRETA, RTP_ACERTOU)
select t.TEN_ID,
       q.QUE_INDICE,
       q.QUE_ENUNCIADO,
       case when q.QUE_INDICE < case t.TEN_NOTA when 100 then 3 when 67 then 2 else 1 end
            then correta.ALT_TEXTO else incorreta.ALT_TEXTO end,
       correta.ALT_TEXTO,
       q.QUE_INDICE < case t.TEN_NOTA when 100 then 3 when 67 then 2 else 1 end
  from TEN_TENTATIVA_PROVA t
  join QUE_QUESTAO q on q.PRO_ID = t.PRO_ID
  join ALT_ALTERNATIVA correta on correta.QUE_ID = q.QUE_ID and correta.ALT_CORRETA = true
  join ALT_ALTERNATIVA incorreta
    on incorreta.ALT_ID = (select min(a2.ALT_ID)
                             from ALT_ALTERNATIVA a2
                            where a2.QUE_ID = q.QUE_ID and a2.ALT_CORRETA = false);

-- Avaliações para os alunos mais avançados e seus resumos por curso.
insert into AVC_AVALIACAO_CURSO (MTC_ID, AVC_NOTA, AVC_COMENTARIO, AVC_ATUALIZADO_EM)
select mtc.MTC_ID,
       case mod(s.USU_ID, 3) when 0 then 4 else 5 end,
       concat('O curso ', c.CUR_TITULO, ' trouxe exemplos úteis para a rotina de trabalho.'),
       dateadd('HOUR', -8, current_timestamp)
  from MTC_MATRICULA_CURSO mtc
  join USU_USUARIO s on cast(s.USU_ID as varchar) = mtc.MTC_SERVIDOR
  join CUR_CURSO c on c.CUR_ID = mtc.CUR_ID
 where mtc.MTC_PERCENTUAL_CONCLUSAO >= 75;

insert into RAC_RESUMO_AVALIACAO_CURSO (CUR_ID, RAC_MEDIA, RAC_TOTAL)
select mtc.CUR_ID, avg(cast(avc.AVC_NOTA as double)), count(*)
  from AVC_AVALIACAO_CURSO avc
  join MTC_MATRICULA_CURSO mtc on mtc.MTC_ID = avc.MTC_ID
 group by mtc.CUR_ID;

-- Cada servidor deixa um tópico na primeira aula, seguido pela resposta do professor responsável.
insert into COM_COMENTARIO
       (AUL_ID, COM_AUTOR, COM_ID_PAI, COM_CONTEUDO, COM_EDITADO, COM_INSTANTE)
select a.AUL_ID,
       cast(s.USU_ID as varchar),
       null,
       case mod(s.USU_ID, 3)
            when 0 then concat('Consegui relacionar a primeira aula de ', c.CUR_TITULO,
                               ' com uma situação que acompanhei no trabalho.')
            when 1 then concat('Há algum exemplo adicional sobre o conteúdo inicial de ', c.CUR_TITULO, '?')
            else concat('Qual material você recomenda para aprofundar a primeira aula de ', c.CUR_TITULO, '?')
       end,
       false,
       dateadd('HOUR', -30, current_timestamp)
  from MTC_MATRICULA_CURSO mtc
  join USU_USUARIO s on cast(s.USU_ID as varchar) = mtc.MTC_SERVIDOR
  join CUR_CURSO c on c.CUR_ID = mtc.CUR_ID
  join MOD_MODULO mo on mo.CUR_ID = c.CUR_ID and mo.MOD_POSICAO = 1
  join AUL_AULA a on a.MOD_ID = mo.MOD_ID and a.AUL_POSICAO = 1;

insert into COM_COMENTARIO
       (AUL_ID, COM_AUTOR, COM_ID_PAI, COM_CONTEUDO, COM_EDITADO, COM_INSTANTE)
select pai.AUL_ID,
       cast(p.USU_ID as varchar),
       pai.COM_ID,
       'Sim. Consulte o guia e o link complementar anexados à aula; depois, deixe aqui suas dúvidas.',
       false,
       dateadd('HOUR', -26, current_timestamp)
  from COM_COMENTARIO pai
  join AUL_AULA a on a.AUL_ID = pai.AUL_ID
  join MOD_MODULO mo on mo.MOD_ID = a.MOD_ID
  join CUR_CURSO c on c.CUR_ID = mo.CUR_ID
  join USU_USUARIO p on cast(p.USU_ID as varchar) = c.CUR_PROFESSOR
  join USU_USUARIO s on cast(s.USU_ID as varchar) = pai.COM_AUTOR
 where pai.COM_ID_PAI is null
   and s.USU_PERFIL = 'SERVIDOR';

-- Três cenários de solicitação a outra trilha: pendente, aprovada e rejeitada.
insert into SAT_SOLICITACAO_ACESSO_TRILHA
       (USU_ID, TDA_ID, SAT_JUSTIFICATIVA, SAT_SITUACAO, SAT_PARECER)
select s.USU_ID, t.TDA_ID,
       'Quero aprender sobre serviços digitais para aplicar no atendimento ao cidadão.',
       'PENDENTE', null
  from USU_USUARIO s
 cross join TDA_TRILHA_APRENDIZAGEM t
 where s.USU_EMAIL_CONTATO = 'servidor-atendimento' and t.TDA_NOME = 'tecnologia'
union all
select s.USU_ID, t.TDA_ID,
       'Preciso melhorar a redação dos documentos dos processos que acompanho.',
       'APROVADA', 'Acesso aprovado por estar relacionado às atividades do servidor.'
  from USU_USUARIO s
 cross join TDA_TRILHA_APRENDIZAGEM t
 where s.USU_EMAIL_CONTATO = 'servidor-processos' and t.TDA_NOME = 'redacao'
union all
select s.USU_ID, t.TDA_ID,
       'Gostaria de conhecer melhor as rotinas de gestão de pessoas.',
       'REJEITADA', 'Priorize primeiro a conclusão da trilha de licitações.'
  from USU_USUARIO s
 cross join TDA_TRILHA_APRENDIZAGEM t
 where s.USU_EMAIL_CONTATO = 'servidor-licitacoes' and t.TDA_NOME = 'pessoas';

-- A solicitação aprovada também gera o vínculo ativo com a nova trilha.
insert into MTR_MATRICULA_TRILHA (USU_ID, TDA_ID, MTR_ATIVA)
select s.USU_ID, t.TDA_ID, true
  from USU_USUARIO s
 cross join TDA_TRILHA_APRENDIZAGEM t
 where s.USU_EMAIL_CONTATO = 'servidor-processos' and t.TDA_NOME = 'redacao';

-- Notificações iniciais e os retornos dos pedidos de acesso.
insert into NOT_NOTIFICACAO (USU_ID, NOT_MENSAGEM, NOT_INSTANTE, NOT_LIDA)
select USU_ID,
       'Sua trilha já tem um curso disponível. Continue de onde parou.',
       dateadd('HOUR', -5, current_timestamp),
       false
  from USU_USUARIO
 where USU_PERFIL = 'SERVIDOR';

insert into NOT_NOTIFICACAO (USU_ID, NOT_MENSAGEM, NOT_INSTANTE, NOT_LIDA)
select u.USU_ID,
       'Há uma nova solicitação de acesso aguardando sua análise.',
       dateadd('HOUR', -2, current_timestamp),
       false
  from USU_USUARIO u
 where u.USU_EMAIL_CONTATO = 'gestor-tecnologia'
union all
select u.USU_ID,
       'Sua solicitação de acesso à trilha redacao foi aprovada.',
       dateadd('DAY', -2, current_timestamp),
       true
  from USU_USUARIO u
 where u.USU_EMAIL_CONTATO = 'servidor-processos'
union all
select u.USU_ID,
       'Sua solicitação de acesso à trilha pessoas foi rejeitada. Consulte o parecer do gestor.',
       dateadd('DAY', -1, current_timestamp),
       false
  from USU_USUARIO u
 where u.USU_EMAIL_CONTATO = 'servidor-licitacoes';

-- Uma visualização e um registro de auditoria por gestor tornam o dashboard demonstrável logo no primeiro acesso.
insert into DGC_DASHBOARD_CONFIGURACAO
       (DGC_GESTOR, DGC_NOME, DGC_TRILHA, DGC_CURSO, DGC_PERIODO, DGC_STATUS,
        DGC_LAYOUT, DGC_META_HORAS_MENSAIS, DGC_ATUALIZADO_EM)
select g.USU_ID,
       'Demonstração - visão geral',
       cast(t.TDA_ID as varchar),
       cast(c.CUR_ID as varchar),
       'todos',
       '',
       '{"ordem":["indicadores","cursos","servidores"]}',
       12,
       current_timestamp
  from USU_USUARIO g
  join TDA_TRILHA_APRENDIZAGEM t on t.USU_ID = g.USU_ID
  join VPT_VINCULO_PROFESSOR_TRILHA v on v.TDA_ID = t.TDA_ID
  join CUR_CURSO c on c.CUR_PROFESSOR = cast(v.USU_ID as varchar)
 where g.USU_EMAIL_CONTATO like 'gestor-%';

insert into DGL_DASHBOARD_LOG_CONSULTA
       (DGL_GESTOR, DGL_PARAMETROS, DGL_INSTANTE, DGL_TEMPO_RESPOSTA_MS)
select USU_ID,
       'trilha=&curso=&periodo=30&status=',
       dateadd('HOUR', -1, current_timestamp),
       42
  from USU_USUARIO
 where USU_EMAIL_CONTATO like 'gestor-%';

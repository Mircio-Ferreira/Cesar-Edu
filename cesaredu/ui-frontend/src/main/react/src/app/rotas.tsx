import { createBrowserRouter, Navigate } from 'react-router';
import { exigirAutenticacao, RotaProtegida } from '../d5';
import { exigirServidor } from './aluno/exigir-servidor';
import { exigirProfessor } from './professor/exigir-professor';
import { exigirGestor } from './gestor/exigir-gestor';
import { ErroRota } from '../d5/bootstrap/ErroRota';
import { App } from './App';

export const rotas = [
  {
    path: '/',
    Component: App,
    // Caminhos que não correspondem a nenhuma rota
    ErrorBoundary: ErroRota,
    children: [
      {
        // Tela inicial pública; quem já tem sessão segue para a plataforma.
        index: true,
        handle: { semBarra: true },
        lazy: async () => {
          const modulo = await import('./aluno/paginas/PaginaInicial');
          return {
            Component: modulo.PaginaInicial,
            loader: modulo.redirecionarSeAutenticado,
          };
        },
      },
      {
        path: 'login',
        handle: { semBarra: true },
        lazy: async () => ({ Component: (await import('./login/Login')).Login }),
      },
      {
        // Adicione aqui as rotas de cada agregado, dentro desta rota protegida.
        Component: RotaProtegida,
        // Erros dos loaders das rotas filhas, exibidos dentro do layout, com o menu
        ErrorBoundary: ErroRota,
        loader: exigirAutenticacao,
        children: [
          {
            // Área do servidor (AMANDA-F1, F2 e F3), no visual do protótipo de telas.
            path: 'aluno',
            handle: { semBarra: true },
            loader: exigirServidor,
            lazy: async () => ({
              Component: (await import('./aluno/componentes/LayoutAluno')).LayoutAluno,
            }),
            children: [
              { index: true, element: <Navigate to="trilhas" replace /> },
              {
                path: 'trilhas',
                lazy: async () => ({
                  Component: (await import('./aluno/paginas/Trilhas')).Trilhas,
                }),
              },
              {
                path: 'avisos',
                lazy: async () => ({
                  Component: (await import('./aluno/paginas/Avisos')).Avisos,
                }),
              },
              {
                path: 'solicitar',
                lazy: async () => ({
                  Component: (await import('./aluno/paginas/SolicitarAcesso')).SolicitarAcesso,
                }),
              },
              {
                path: 'cursos/:curso',
                lazy: async () => ({
                  Component: (await import('./aluno/paginas/Curso')).Curso,
                }),
              },
              {
                path: 'cursos/:curso/avaliar',
                lazy: async () => ({
                  Component: (await import('./aluno/paginas/AvaliarCurso')).AvaliarCurso,
                }),
              },
              {
                path: 'cursos/:curso/aulas/:aula',
                lazy: async () => ({
                  Component: (await import('./aluno/paginas/Aula')).Aula,
                }),
              },
              {
                path: 'cursos/:curso/aulas/:aula/comentarios',
                lazy: async () => ({
                  Component: (await import('./aluno/paginas/ComentariosDaAula')).ComentariosDaAula,
                }),
              },
              {
                path: 'cursos/:curso/prova',
                lazy: async () => ({
                  Component: (await import('./aluno/paginas/Prova')).Prova,
                }),
              },
              {
                path: 'cursos/:curso/prova/tentativa',
                lazy: async () => ({
                  Component: (await import('./aluno/paginas/FazerProva')).FazerProva,
                }),
              },
              {
                path: 'cursos/:curso/prova/tentativas/:tentativa',
                lazy: async () => ({
                  Component: (await import('./aluno/paginas/ResultadoDaProva')).ResultadoDaProva,
                }),
              },
            ],
          },
          {
            // Área do professor (GABRIEL-F1 a F4, MIRCIO-F1 e F2), no visual do protótipo de telas.
            path: 'professor',
            handle: { semBarra: true },
            loader: exigirProfessor,
            lazy: async () => ({
              Component: (await import('./professor/componentes/LayoutProfessor')).LayoutProfessor,
            }),
            children: [
              { index: true, element: <Navigate to="cursos" replace /> },
              {
                path: 'cursos',
                lazy: async () => ({
                  Component: (await import('./professor/paginas/MeusCursos')).MeusCursos,
                }),
              },
              {
                path: 'cursos/:curso',
                lazy: async () => ({
                  Component: (await import('./professor/paginas/ModulosDoCurso')).ModulosDoCurso,
                }),
              },
              {
                path: 'cursos/:curso/modulos/:modulo',
                lazy: async () => ({
                  Component: (await import('./professor/paginas/AulasDoModulo')).AulasDoModulo,
                }),
              },
              {
                path: 'cursos/:curso/modulos/:modulo/aulas/:aula',
                lazy: async () => ({
                  Component: (await import('./professor/paginas/AulaDoProfessor')).AulaDoProfessor,
                }),
              },
              {
                path: 'cursos/:curso/prova',
                lazy: async () => ({
                  Component: (await import('./professor/paginas/ProvaDoCurso')).ProvaDoCurso,
                }),
              },
              {
                path: 'cursos/:curso/prova/nova',
                lazy: async () => ({
                  Component: (await import('./professor/paginas/NovaProva')).NovaProva,
                }),
              },
              {
                path: 'cursos/:curso/prova/edicao',
                lazy: async () => ({
                  Component: (await import('./professor/paginas/EdicaoDaProva')).EdicaoDaProva,
                }),
              },
            ],
          },
          {
            path: 'inicio',
            lazy: async () => ({ Component: (await import('./inicio/Inicio')).Inicio }),
          },
          {
            path: 'conteudo',
            lazy: async () => ({ Component: (await import('./conteudo/Conteudo')).Conteudo }),
          },
          {
            path: 'gestor',
            handle: { semBarra: true },
            loader: exigirGestor,
            lazy: async () => ({
              Component: (await import('./gestor/LayoutGestor')).LayoutGestor,
            }),
            children: [
              { index: true, element: <Navigate to="dashboard" replace /> },
              {
                path: 'dashboard',
                lazy: async () => ({ Component: (await import('./gestor/Dashboard')).Dashboard }),
              },
              {
                path: 'homologacao',
                lazy: async () => ({ Component: (await import('./gestor/Homologacao')).Homologacao }),
              },
              {
                path: 'avisos',
                lazy: async () => ({
                  Component: (await import('./gestor/AvisosDoGestor')).AvisosDoGestor,
                }),
              },
              {
                path: 'professores',
                lazy: async () => ({
                  Component: (await import('./gestor/CadastroProfessor')).CadastroProfessor,
                }),
              },
              {
                path: 'alunos',
                lazy: async () => ({
                  Component: (await import('./gestor/CadastroAluno')).CadastroAluno,
                }),
              },
              { path: 'contas', element: <Navigate to="/gestor/professores" replace /> },
            ],
          },
          {
            path: 'trocar-credencial',
            handle: { semBarra: true },
            lazy: async () => ({
              Component: (await import('./usuario/TrocarCredencial')).TrocarCredencial,
            }),
          },
        ],
      },
    ],
  },
];

export const roteador = createBrowserRouter(rotas);

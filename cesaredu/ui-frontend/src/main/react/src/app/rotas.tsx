import { createBrowserRouter, Navigate } from 'react-router';
import { exigirAutenticacao, RotaProtegida } from '../d5';
import { exigirServidor } from './aluno/exigir-servidor';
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
            path: 'gestor/contas',
            lazy: async () => ({ Component: (await import('./gestor/Contas')).Contas }),
          },
          {
            path: 'trocar-credencial',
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

import { createBrowserRouter } from 'react-router';
import { exigirAutenticacao, RotaProtegida } from '../d5';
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

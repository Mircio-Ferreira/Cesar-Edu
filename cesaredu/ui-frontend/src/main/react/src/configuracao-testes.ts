import '@testing-library/jest-dom/vitest';
import { configure } from '@testing-library/react';

// Com a máquina carregada, as telas demoram mais de 1 s (o padrão) para aparecer e o teste falha sem motivo.
configure({ asyncUtilTimeout: 4000 });

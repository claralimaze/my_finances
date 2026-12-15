# Finanças pessoais

Receitas, despesas, recorrências, orçamento mensal e relatórios. Spring Boot 4.1 (Java 21), PostgreSQL 17, React + TypeScript e Recharts.

## Rodar com Docker

```bash
cp .env.example .env      # troque os dois valores
docker compose up --build
```

Abra http://localhost:3000 e crie uma conta. Para parar: `docker compose down` (os dados ficam no volume `dados`).

## Rodar para desenvolver

Precisa de Java 21, Maven e Node 22.12 ou mais novo.

```bash
docker compose up -d db

cd backend
export DATABASE_PASSWORD=a-senha-do-seu-.env
export JWT_SECRET=qualquer-texto-com-mais-de-32-caracteres
mvn spring-boot:run       # http://localhost:8080

cd frontend               # em outro terminal
npm install
npm run dev               # http://localhost:5173, com /api apontando para o Spring
```

No PowerShell, use `$env:JWT_SECRET="..."` no lugar de `export`.

## Testes

```bash
cd backend && mvn test    # cálculos, recorrências e exportação; não precisa de banco
cd frontend && npm test
```

`FluxoCompletoTest` exercita a API inteira em um PostgreSQL e só roda com `DATABASE_URL` definida. No GitHub, o workflow de CI faz isso a cada push.

## Onde está cada etapa

| Etapa | Onde olhar |
|---|---|
| Banco e relacionamentos | `backend/src/main/resources/db/migration/V1__estrutura_inicial.sql` |
| Regras de negócio | `backend/.../dominio` (Java puro) e `Recorrencia.java` |
| Autenticação e autorização | `config/SegurancaConfig.java`, `usuario/AuthService.java` |
| Movimentações e categorias | `movimentacao/`, `categoria/` |
| Filtros | `movimentacao/FiltroMovimentacao.java` |
| Gráficos e painel | `frontend/src/paginas/Painel.tsx`, `frontend/src/componentes/` |
| Testes dos cálculos | `backend/src/test/java/br/com/financas/dominio` |
| Exportação | `relatorio/ExportadorPdf.java`, `relatorio/ExportadorCsv.java` |

## Regras de negócio

- **Dinheiro** é `BigDecimal` no Java e `NUMERIC(14,2)` no banco.
- **Percentuais por categoria** sempre somam 100,0% (método dos maiores restos).
- **Orçamento**: atenção a partir de 80% do limite, ultrapassado acima de 100%. Mostra quanto dá para gastar por dia até o fim do mês.
- **Recorrência** conta sempre a partir da primeira data: dia 31 vira 28 em fevereiro e volta ao 31 em março. A rotina roda às 00:05 e ao iniciar. Rodar duas vezes não duplica, e um lançamento apagado não volta.
- **Retomar** uma recorrência pausada não cria os lançamentos do período de pausa.
- **Categoria em uso** é arquivada em vez de apagada, para o histórico não mudar.
- **Isolamento**: toda consulta filtra pelo usuário do token, e o banco recusa uma movimentação com categoria de outra pessoa.

## API

| Método | Caminho |
|---|---|
| POST | `/api/auth/cadastro`, `/api/auth/login` |
| GET, POST, PUT, DELETE | `/api/categorias`, `/api/movimentacoes`, `/api/recorrencias` |
| POST | `/api/categorias/{id}/restaurar` |
| GET, PUT, DELETE | `/api/orcamentos?mes=2026-12` |
| POST | `/api/orcamentos/copiar-anterior?mes=2026-12` |
| GET | `/api/relatorios/mensal?mes=2026-12`, `/mensal/pdf`, `/mensal/csv` |

Filtros de `/api/movimentacoes`: `inicio`, `fim`, `tipo`, `categoriaId`, `busca`, `pagina`, `tamanho`.

## Publicar na internet

O `Dockerfile` da raiz junta telas e API em um contêiner só, e o `render.yaml` descreve o serviço para o Render. O banco fica no Neon. Variáveis:

| Variável | Valor |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://HOST/BANCO?sslmode=require`, com o host direto (sem `-pooler`) |
| `DATABASE_USER`, `DATABASE_PASSWORD` | usuário e senha do banco |
| `JWT_SECRET` | o Render gera sozinho |
| `CADASTRO_ABERTO` | `true` para criar sua conta; depois `false` |

Cinco senhas erradas bloqueiam o login do e-mail por 15 minutos. Ainda não há recuperação de senha nem confirmação de e-mail.

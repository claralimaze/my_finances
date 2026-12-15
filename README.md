# Minhas finanças

[![CI](https://github.com/claralimaze/my_finances/actions/workflows/ci.yml/badge.svg)](https://github.com/claralimaze/my_finances/actions/workflows/ci.yml)

Plataforma de finanças pessoais com receitas, despesas, recorrências, orçamento mensal e relatórios.

**No ar:** https://minhas-financas-wvd8.onrender.com

O primeiro acesso pode levar um minuto ou mais, porque a hospedagem gratuita desliga o site quando ninguém usa. O cadastro de novas contas está fechado; para testar, rode o projeto no seu computador.

## O que faz

- Painel mensal com saldo, comparação com o mês anterior e previsão do que ainda vai vencer
- Movimentações com filtros por período, tipo, categoria e descrição
- Recorrências semanais, mensais e anuais, lançadas automaticamente
- Orçamento geral e por categoria, com aviso a partir de 80% do limite
- Categorias personalizadas
- Relatório mensal em PDF e CSV
- Contas separadas, com login por e-mail e senha

## Tecnologias

| Parte | Tecnologias |
|---|---|
| API | Java 21, Spring Boot 4.1, Spring Security (JWT), Spring Data JPA, Flyway, OpenPDF |
| Telas | React 19, TypeScript, Vite, Recharts |
| Banco | PostgreSQL 17 |
| Testes | JUnit, MockMvc com PostgreSQL real, Vitest |
| Publicação | Docker, GitHub Actions, Render e Neon |

## Rodar com Docker

```bash
git clone https://github.com/claralimaze/my_finances.git
cd my_finances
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
cd backend && mvn test    # não precisa de banco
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
- **Recorrência** conta sempre a partir da primeira data: dia 31 vira 28 em fevereiro e volta ao 31 em março. Rodar a rotina duas vezes não duplica, e um lançamento apagado não volta.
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

## Versão online

```
Navegador  ->  Render (telas e API no mesmo contêiner)  ->  Neon (PostgreSQL)
```

- O `Dockerfile` da raiz junta telas e API, e o `render.yaml` descreve o serviço. Render e Neon ficam na mesma região (Virgínia) para as consultas serem rápidas.
- Cada push na `main` publica uma nova versão e roda o CI, que testa a API, testa a leitura de valores e datas, compila as telas e liga a imagem online com 512 MB, o limite do plano gratuito.
- O Flyway atualiza as tabelas quando o app liga.
- Cinco senhas erradas bloqueiam o login do e-mail por 15 minutos.

Variáveis do Render:

| Variável | Valor |
|---|---|
| `DATABASE_URL` | `jdbc:postgresql://HOST/BANCO?sslmode=require`, com o host direto (sem `-pooler`) |
| `DATABASE_USER`, `DATABASE_PASSWORD` | usuário e senha do banco |
| `JWT_SECRET` | o Render gera sozinho |
| `CADASTRO_ABERTO` | `false` no dia a dia; `true` só enquanto alguém cria uma conta |

## O que ainda falta

- Recuperação de senha e confirmação de e-mail
- Excluir a conta pelo site
- Testes automáticos das telas
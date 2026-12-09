# Sistema de Moeda Estudantil

Projeto acadêmico da **PUC Minas**, curso de Engenharia de Software, disciplina **Projeto de Software**, professora **Milena Menezes Adão**. Laboratórios 3 a 5 — segundo semestre de 2026.

O sistema reconhece o mérito estudantil com moedas virtuais. Professores distribuem moedas aos alunos, que podem trocá-las por produtos ou descontos de empresas parceiras. Cada professor recebe **1.000 moedas por semestre**, acumuladas com seu saldo restante. As trocas geram cupons enviados por email ao aluno e à empresa.

## Integrantes

- Guilherme Horta Dias
- Lucas Batista Duarte
- Rafael Abras

## O que está pronto

A aplicação implementa os cadastros de aluno/empresa, o acesso dos três perfis, o crédito semestral, o envio e o extrato de moedas, as vantagens com foto, o resgate e os cupons com emails para aluno e empresa. A arquitetura segue MVC, com persistência JPA e migrações Flyway.

**[Abrir os entregáveis e a aplicação no SUMÁRIO](SUMARIO.md).**

**Entrega atual — Release 3 (Lab05S01), na branch `Release_03`.** Inclui ciclo de vida dos resgates, comprovantes por categoria e políticas de benefício. [Interações e padrões](docs/modelagem/interacoes.md#lab05s01--interações-da-release-3) · [Índice dos diagramas](docs/modelagem/diagramas/README.md)

| Material | Onde conferir |
| --- | --- |
| Diagrama de implantação e configuração da Sprint 2 | [Implantação](docs/modelagem/implantacao.md) e [configuração Render](render.yaml) |
| Sequências e visão geral UML, com fontes editáveis e imagens | [Interações e rastreabilidade](docs/modelagem/interacoes.md) |
| Professor, crédito semestral, reconhecimento e extrato | [Serviços de mérito](backend/src/main/java/br/pucminas/moedaestudantil/merito/) e [área da conta](frontend/src/ContaArea.tsx) |
| Vantagens com foto, resgate, cupom e emails | [Serviços de mérito](backend/src/main/java/br/pucminas/moedaestudantil/merito/) e [área de vantagens](frontend/src/VantagensArea.tsx) |
| Cadastros existentes e separação entre requisitos e decisões | [Requisitos e decisões](docs/modelagem/requisitos.md) |

Na Sprint 1 (Lab04S01), a modelagem de interações cobriu UC01–UC12 e a aplicação ganhou melhorias na validação de vantagens, na consistência de saldo e extrato e na recuperação de operações de moedas. A avaliação de outro projeto pertence à Sprint 3 (Lab04S03).

[Relatório da sprint 1](docs/entrega-sprint-1/Lab03S01-Sistema-de-Moeda-Estudantil.pdf) · [Roteiro da sprint 1](docs/entrega-sprint-1/ROTEIRO_APRESENTACAO.md). Esses arquivos preservam a entrega histórica da primeira etapa; os modelos atuais ficam em `docs/modelagem/`.

Java 21 · Spring Boot 4.1.1 · Maven Wrapper · React 19/TypeScript · Vite 8 · PostgreSQL 17.11 · JPA/Hibernate · Spring Data JPA · Flyway · Spring Security.

| Perfil | Funções |
| --- | --- |
| Aluno | Cadastro próprio, edição/inativação, saldo, extrato, catálogo, cotação, resgate com cupom e cancelamento conforme a situação |
| Professor | Dados institucionais, saldo/extrato, seleção de aluno e envio com motivo obrigatório |
| Empresa | Cadastro próprio, edição/inativação, publicação de vantagem com foto, categoria e política de benefício, lista das próprias ofertas e confirmação de uso do cupom |

Cadastro inicial e login são públicos; demais operações exigem sessão e perfil autorizado. Exclusão significa inativação, conservando o histórico. Professores são preparados pela instituição, sem cadastro público. O vínculo professor–aluno é aproximado pela mesma instituição, conforme [decisão D09](docs/modelagem/requisitos.md).

Aluno inicia com zero moedas; empresa não tem carteira. O professor recebe 1.000 por semestre, somadas ao saldo restante, com processamento interno na inicialização e em janeiro/julho. Envio e resgate confirmam saldos, histórico e intenção de email juntos. Identificação de comando e bloqueio de contas protegem contra repetição do débito.

As implementações foram compiladas e passaram por uma verificação básica de integração. **A campanha completa de testes fica para a próxima etapa**, conforme decisão do grupo. Slides e tutorial da apresentação final são entregas acadêmicas separadas do código.

## Executar no Windows

Pré-requisitos: **JDK 21**, **Node 24 LTS** e **Docker Desktop** com mecanismo Linux iniciado. O Maven Wrapper baixa o Maven usado pelo projeto, sem instalação global. O script encontra o JDK pelo `javac`, evitando um Java 8 antigo no PATH; se necessário, passe `-JavaHome 'caminho/do/jdk-21'`.

Na primeira execução, prepare a configuração local, o banco, o Mailpit e as dependências:

```powershell
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
./scripts/dev.ps1 -Acao ambiente
```

Em dois terminais separados, também na raiz:

```powershell
./scripts/dev.ps1 -Acao backend
./scripts/dev.ps1 -Acao frontend
```

Abra **http://127.0.0.1:5173**. Por padrão, a API usa 8080, PostgreSQL usa 5432 e o Mailpit recebe SMTP em 1025 e mostra os emails em **http://127.0.0.1:8025**. As portas ficam configuráveis em `.env`; o banco conserva dados em volume Docker e recebe as migrações na inicialização.

A ação `ambiente` gera `.local/institucional.json` quando esse arquivo não existe: instituição PUC Minas, departamento e **professor fictício** com login `professor.demo` e senha aleatória. Consulte a senha nesse arquivo local; ela não é impressa nem versionada. Alunos e empresas se cadastram pela interface.

Para usar a lista institucional real, preencha uma cópia privada do [exemplo JSON](backend/config/institucional.exemplo.json), substitua `SENHA_PLACEHOLDER` e informe `INSTITUCIONAL_ARQUIVO` em `.env` ou `-ArquivoInstitucional` ao script. A importação é transacional e idempotente: não duplica contas nem redefine senhas existentes; divergências de identidade interrompem a importação. Os dados oficiais e credenciais não devem ser colocados no Git.

Se as portas estiverem ocupadas, ajuste os pares `DB_PORT`/porta em `DB_URL`, `SERVER_PORT`/`VITE_API_TARGET` e `MAILPIT_SMTP_PORT`/`SMTP_PORT`; a interface do Mailpit usa `MAILPIT_HTTP_PORT`. O script carrega `.env` antes de iniciar cada serviço. O backend usa `DB_URL`, `DB_USER` e `DB_PASSWORD`; a credencial padrão do banco serve apenas ao desenvolvimento local. Altere-a antes de criar o volume; mudar `.env` depois não altera a senha já gravada no PostgreSQL.

Para parar o banco, use `docker compose stop`. Para iniciá-lo novamente, use `docker compose up -d --wait`.

## Compilar nesta etapa

Compile Java/React e confira lint e formatação, **sem executar suítes de testes**:

```powershell
./scripts/dev.ps1 -Acao compilar
```

A ação `verificar` e os testes existentes foram preservados para execução posterior. O backend usa PostgreSQL temporário via Testcontainers. Para executar os testes de navegador futuramente, com o backend iniciado:

```powershell
cd frontend
npx.cmd playwright install chromium
npm.cmd run test:e2e
```

Playwright inicia o frontend quando necessário e percorre os dois CRUDs contra a API real. Cria cadastros sintéticos `e2e-` e termina inativando-os; o histórico permanece no banco local. GitHub Actions executa build/lint/formatação em push/PR; as suítes existentes são opcionais em `workflow_dispatch`, com `executar_testes=true`.

Em macOS/Linux, a mesma compilação básica pode ser feita com os comandos abaixo (Java 21 e Node instalados):

```sh
cd backend
sh mvnw -B -DskipTests package
cd ../frontend
npm ci
npm run build
npm run lint
npm run format:check
```

### Conferência básica da Release 02 — Sprint 1

Em 18/11/2026, passaram: pacote Java com `-DskipTests`, build React, lint, formatação, sintaxe/exportação UML e links locais desta entrega. A compilação Java usou JDK 25 com alvo Java 21; o frontend usou Node 24. A verificação básica executou a API com PostgreSQL 18 temporário e SMTP local de captura, sem alterar a base de desenvolvimento nem entregar emails externos. O ambiente Docker documentado continua usando PostgreSQL 17.11.

Foram conferidos os três perfis, CSRF, campos obrigatórios de vantagens, crédito inicial, envio, resgate, repetição do mesmo comando e emails com cupom. No navegador, uma resposta de resgate foi suprimida após confirmação no servidor: recarregar a página e confirmar novamente recuperou o cupom sem outro débito. **Não foram executadas as suítes completas de integração ou E2E**, reservadas para a etapa posterior de testes.

Para demonstrar o fluxo em uma base local nova, com o ambiente iniciado:

1. Cadastre aluno e empresa pela interface; use PUC Minas para o aluno. Entre como empresa e publique uma vantagem com foto e custo de 30 moedas.
2. Entre com o professor institucional; confira as 1.000 moedas e envie 120 ao aluno, preenchendo o motivo. O saldo do professor passa a 880.
3. Entre como aluno; confira o recebimento e o motivo no extrato. Resgate a vantagem de 30 moedas: o saldo passa a 90 e o cupom aparece na confirmação e no extrato.
4. Abra o Mailpit e confira um email de reconhecimento e dois emails de resgate, estes com o mesmo código. Use DS04, DS06 e DS08 para explicar a transação e o envio posterior.
5. Mostre Meu cadastro e DS09 para explicar que editar/inativar é uma ação do próprio titular e que o histórico é preservado. Abra DVI01 para relacionar os fluxos humanos aos jobs internos.

## Preparação da Release 02 — Sprint 2 (Lab04S02)

A interface React existente atende à parte de interface da seção 4.5 do enunciado. Esta entrega inclui o diagrama DI01, o Dockerfile do backend e as configurações para uma implantação futura. O requisito acadêmico de publicar a aplicação na nuvem continua pendente. [Enunciado](LABORATORIO_4_LAB_DESENVOLVIMENTO_DE_SOFTWARE%20%281%29.pdf) · [DI01](docs/modelagem/implantacao.md)

Para compilar e conferir os artefatos localmente, na raiz do repositório:

```sh
docker build -t moeda-estudantil:lab04s02 backend
cd frontend
npm ci
BACKEND_ORIGIN=https://api.example.invalid npm run build:vercel
npm run lint
npm run format:check
```

No PowerShell, use `$env:BACKEND_ORIGIN = 'https://api.example.invalid'` antes de `npm run build:vercel`. O domínio `.invalid` serve apenas para validar a geração de `.vercel/output`. A URL do backend fica na configuração do proxy, fora do JavaScript enviado ao navegador.

A conferência local validou o build Docker com Java 21, o artefato do frontend, lint, formatação, os arquivos de configuração e o diagrama. Com PostgreSQL 17 temporário e TLS, o backend iniciou no perfil `prod`, aplicou as migrações e respondeu `UP` no health check. Também foram conferidos cadastro, login, logout, atributos do cookie de sessão e recusa de escrita sem CSRF. O roteamento público e a entrega de emails externos ficam para a conferência em nuvem.

Quando a equipe decidir publicar, use estas configurações:

1. No Render, crie um Blueprint a partir da branch `Release_02` usando o [render.yaml](render.yaml). A configuração vincula a API Docker ao PostgreSQL privado e ativa o perfil `prod`. O Render fornece `PORT`, e o Blueprint injeta `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` e `DB_PASSWORD` a partir do banco. O health check é `GET /actuator/health/readiness`. [Blueprints do Render](https://render.com/docs/infrastructure-as-code)
2. Configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD` e `SMTP_FROM` no painel do Render. O perfil `prod` usa autenticação e exige STARTTLS. O Mailpit do ambiente local apenas captura emails. No plano gratuito do Render, as portas de saída 25, 465 e 587 são bloqueadas. Use uma porta alternativa com STARTTLS se o seu provedor oferecer, ou avalie outro plano. O serviço gratuito pode entrar em suspensão e seu banco expira após 30 dias. [Limites do Render Free](https://render.com/docs/free)
3. Para ativar o acesso de professores, adicione `institucional.json` como **Secret File** no Render e configure `INSTITUCIONAL_ARQUIVO=/etc/secrets/institucional.json`. Use uma cópia privada do exemplo e mantenha fora do Git o JSON preenchido e as credenciais. [Exemplo institucional](backend/config/institucional.exemplo.json) · [Secret Files no Render](https://render.com/docs/docker-secrets)
4. Para uma publicação manual na Vercel, vincule o diretório `frontend/` ao projeto. Rode `npm run build:vercel` com Node 24, as dependências instaladas e `BACKEND_ORIGIN` definido como a origem HTTPS da API, por exemplo `https://nome-do-servico.onrender.com`. O artefato pode ser publicado com `vercel deploy --prebuilt`. Os deploys automáticos por push estão desativados para `Release_02` na configuração da Vercel e no Blueprint do Render. [Build Output API](https://vercel.com/docs/build-output-api) · [Deploy de artefato Vercel](https://vercel.com/docs/cli/deploy#prebuilt)
5. Na URL do frontend, confira catálogo, login, logout, cookie `Secure` e uma escrita protegida por CSRF. Depois, execute a demonstração da Sprint 1 para conferir moedas, cupons e emails. O health check deve responder `200` com `UP` na API.

## Atualizar os diagramas UML

O [índice dos diagramas](docs/modelagem/diagramas/README.md) organiza as fontes PlantUML e as exportações SVG/PNG por contexto. Execute o script na raiz do repositório com PowerShell e Java disponíveis.

```powershell
./scripts/renderizar-diagramas.ps1
```

O script verifica o SHA-256 do PlantUML 1.2026.8 e grava as exportações na pasta da fonte. Para limitar a geração, informe os nomes sem extensão. A opção `-SomenteValidar` confere a sintaxe sem reexportar as imagens.

```powershell
./scripts/renderizar-diagramas.ps1 -Diagramas estados-resgate,visao-geral-ciclo-resgate
./scripts/renderizar-diagramas.ps1 -SomenteValidar
```

No macOS e Linux, os mesmos comandos funcionam em uma sessão do PowerShell (`pwsh`). Também é possível validar e renderizar com Java e o JAR verificado pelo script.

```sh
find docs/modelagem/diagramas -name '*.puml' -type f \
  -exec java -Djava.awt.headless=true -jar .tools/plantuml-java8-1.2026.8.jar -charset UTF-8 -checkonly {} +
for formato in svg png; do
  find docs/modelagem/diagramas -name '*.puml' -type f \
    -exec java -Djava.awt.headless=true -jar .tools/plantuml-java8-1.2026.8.jar -charset UTF-8 -failfast2 "-t$formato" {} +
done
```

A renderização de alguns modelos pode exigir Graphviz instalado.

## Emails

Spring Mail envia as notificações registradas após a confirmação da operação. O worker tenta o envio periodicamente e conserva falhas para repetição, sem movimentar moedas de novo. No desenvolvimento, Mailpit captura os emails; não os entrega a caixas externas.

Para entrega externa, configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD`, `SMTP_FROM`, `SMTP_AUTH` e `SMTP_STARTTLS` conforme o provedor. Os dois emails de resgate usam o mesmo código, disponível no extrato. Na Release 3, o aceite SMTP da mensagem ao aluno libera o uso por sete dias. Na troca presencial, a empresa responsável confirma o código no portal. Cupons da base anterior mantêm a conferência presencial pelo email.

## API

| Recurso | Operações |
| --- | --- |
| `/api/alunos` e `/api/empresas` | `POST` cadastro público; `GET` lista somente o cadastro do titular |
| `/api/alunos/{id}` e `/api/empresas/{id}` | `GET` consulta, `PUT` atualização e `DELETE` inativação, somente pelo titular |
| `/api/instituicoes` | `GET` lista para o cadastro do aluno |
| `/api/auth/csrf` | `GET` token e nome do header para operações que alteram estado |
| `/api/auth/login` | `POST` formulário com `username` e `password` |
| `/api/auth/me` | `GET` sessão atual |
| `/api/auth/logout` | `POST` encerra a sessão |
| `/api/professores/me` | `GET` dados do professor autenticado |
| `/api/professores/alunos` | `GET` alunos ativos da instituição do professor |
| `/api/conta` | `GET` saldo e extrato do aluno/professor |
| `/api/moedas/envios` | `POST` `{ alunoId, quantidade, motivo, requisicaoId }`, somente professor |
| `/api/moedas/resgates` | `POST` `{ vantagemId, requisicaoId, custoEsperado }`, somente aluno. Retorna o código e a situação. `custoEsperado` é obrigatório para políticas com desconto. |
| `/api/moedas/resgates/{id}/cancelamento` | `POST` cancela um resgate elegível do aluno titular e devolve as moedas. |
| `/api/moedas/resgates/confirmacoes` | `POST` `{ codigo }`, somente a empresa responsável. Confirma a utilização de cupom ativo. |
| `/api/vantagens` | `GET` catálogo do aluno ou ofertas próprias da empresa. `POST` multipart com descrição, custo, foto e campos da categoria e da política, somente empresa. |
| `/api/vantagens/{id}/cotacao` | `GET` retorna o custo efetivo e informa se o saldo é suficiente, somente aluno. |
| `/api/vantagens/{id}/foto` | `GET` foto da vantagem, com sessão autorizada |

Cadastro recebe `{ login, senha, dados }`; atualização recebe apenas `dados`. Campos e restrições estão em `CadastrosDtos.java`. Sucesso no cadastro retorna `201` e `Location`; inativação retorna `204`; validação `400`; ausência de sessão `401`; acesso indevido/CSRF `403`; duplicidade `409`. A [documentação de persistência](docs/modelagem/persistencia.md) registra as decisões e limitações.

Envio/resgate usam `requisicaoId` UUID: repetir o mesmo comando retorna o registro original; reutilizar a identificação para outro comando gera conflito. A interface guarda a identificação antes do pedido e a conserva em falhas de conexão, timeout ou resposta sem confirmação; uma nova tentativa usa o mesmo comando. A foto precisa ser PNG/JPEG válido de até 2 MB e 8 megapixels. O multipart de vantagens é validado pelo DTO `VantagemEntrada` na API e no service. O valor resgatado e a descrição da vantagem são preservados no histórico. A consulta de saldo/extrato usa uma única visão consistente do banco.

## Entrega local da Sprint 2

A implementação inicial em SQLite/SQLAlchemy está preservada em [sprint2/](sprint2/). Consulte a [documentação da Sprint 2](docs/entrega-sprint-2/README.md), o [modelo ER](docs/entrega-sprint-2/MODELO_ER.md) e o [roteiro de apresentação](docs/entrega-sprint-2/ROTEIRO_APRESENTACAO.md).

## Organização

| Local | Conteúdo | Uso |
| --- | --- | --- |
| [docs/modelagem/](docs/modelagem/) | Modelos atuais, requisitos e decisões | Material alinhado à implementação |
| [Índice dos diagramas](docs/modelagem/diagramas/README.md) | Fontes PlantUML e imagens dos modelos UML e ER | Editar ou visualizar os modelos |
| [docs/insumos/](docs/insumos/README.md) | Resumo das referências usadas na elaboração | Consulta opcional sobre a origem das escolhas |
| `backend/` e `frontend/` | Código executável e testes existentes | Aplicação |
| `compose.yaml` e `scripts/dev.ps1` | Banco local e comandos de ambiente | Executar e verificar o projeto |
| [AGENTS.md](AGENTS.md) | Orientações curtas para assistentes de IA | Manter escopo, arquitetura e verificação nas próximas alterações |

Os arquivos `.puml` contêm o **código editável dos diagramas**. SVG e PNG são imagens desses mesmos diagramas. As histórias do usuário estão em Markdown.

A arquitetura modelada segue **MVC**, conforme o enunciado. As [decisões propostas e definições pendentes](docs/modelagem/requisitos.md) estão separadas das exigências do PDF.

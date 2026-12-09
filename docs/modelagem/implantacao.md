# Release 02 — Sprint 2: implantação (Lab04S02)

[Sumário](../../SUMARIO.md) · [Componentes](componentes.md) · [Persistência](persistencia.md) · [Requisitos e decisões](requisitos.md)

A seção 4.5 do [enunciado](../../LABORATORIO_4_LAB_DESENVOLVIMENTO_DE_SOFTWARE%20%281%29.pdf) exige um diagrama de implantação UML e a aplicação publicada na nuvem, preferencialmente em Vercel e Render. A interface React já existe. **Nesta etapa, por orientação do usuário, a entrega prepara o código, as configurações e o diagrama e os envia ao GitHub; não publica serviços.** A implantação efetiva continua pendente para atender integralmente à exigência acadêmica.

## DI01 — Diagrama de implantação

[Fonte PlantUML](diagramas/implantacao/implantacao.puml) · [SVG](diagramas/implantacao/implantacao.svg) · [PNG](diagramas/implantacao/implantacao.png)

![Implantação prevista](diagramas/implantacao/implantacao.svg)

O diagrama mostra dispositivos, ambientes de execução, artefatos e canais de comunicação. Distingue a aplicação no navegador, a distribuição do frontend, o processo Java, o banco e o SMTP. Os nós na nuvem representam a implantação prevista.

## Correspondência com a configuração

| Elemento | Arquivo e responsabilidade |
| --- | --- |
| Contêiner Java 21 | [Dockerfile](../../backend/Dockerfile): compila com Maven Wrapper e executa o JAR em JRE, sem usuário root; [.dockerignore](../../backend/.dockerignore) limita o contexto de build |
| API em produção | [application-prod.properties](../../backend/src/main/resources/application-prod.properties): porta do provedor, PostgreSQL, TLS, cookie seguro, health check e SMTP externo |
| Recursos Render | [render.yaml](../../render.yaml): API e PostgreSQL 17 na mesma região, credenciais referenciadas pelo provedor, branch `Release_02` e uma instância |
| Frontend e proxy | [vercel.json](../../frontend/vercel.json) e [preparar-vercel.mjs](../../frontend/scripts/preparar-vercel.mjs): artefato estático e encaminhamento de `/api` para `BACKEND_ORIGIN`, sem cache |
| Verificação de build | [GitHub Actions](../../.github/workflows/ci.yml): compila Java/React, verifica lint/formatação e prepara os artefatos, sem publicar |
| Pré-cadastro institucional | JSON privado montado em `/etc/secrets/institucional.json`, com caminho configurado em `INSTITUCIONAL_ARQUIVO`; usa o importador existente |

O navegador continua usando URLs relativas em `/api`, inclusive nas fotos. A Vercel encaminha essas requisições por HTTPS ao Render; a sessão permanece associada à origem acessada pelo navegador. Cookies não fixam domínio, e o proxy deve transportar `Cookie`, `Set-Cookie` e o header CSRF. As respostas de API não são armazenadas pelo CDN. O health check público expõe apenas o estado da aplicação e do banco, sem detalhes internos; os demais endpoints Actuator permanecem protegidos.

O backend mantém a arquitetura MVC: controllers HTTP, services com autorização e transações e repositories JPA. Flyway aplica as migrações existentes ao iniciar; o Hibernate apenas valida. Não há nova migração nesta sprint. Fotos, cupons e a fila de emails ficam no banco, sem depender do disco efêmero do contêiner.

## Decisões de operação

- Uma instância da API mantém a sessão em memória. Reinício ou nova versão encerra sessões, mas conserva cadastros, moedas, cupons e notificações no PostgreSQL. Escala horizontal exigiria outra estratégia de sessão.
- O worker de emails e o crédito semestral usam o processo Java existente. Não se introduz um serviço de worker separado ou um ator administrativo.
- O plano gratuito do Render é uma opção de demonstração: pode suspender a API por inatividade e o banco tem prazo de expiração. Enquanto a API está suspensa, jobs não executam; o crédito verifica o semestre corrente na retomada. Os limites e o SMTP devem ser conferidos antes da publicação.
- Mailpit continua sendo captura local. Produção usa as variáveis SMTP existentes, com autenticação e STARTTLS. Nenhuma credencial é embutida no frontend, na imagem ou no Git.

Comandos, variáveis e passos para a publicação futura ficam no [README](../../README.md#preparação-da-release-02--sprint-2-lab04s02).

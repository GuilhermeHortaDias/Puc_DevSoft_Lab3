# Sumário

[Contexto e integrantes](README.md) · [Índice dos diagramas](docs/modelagem/diagramas/README.md)

## Entrega atual — Release 3 / Lab05S01

A branch `Release_03` inclui o ciclo de vida dos resgates (2.3), os comprovantes por categoria (2.4) e as políticas de benefícios (2.2). Cada funcionalidade tem um diagrama de estados e uma visão geral, com justificativa GoF e GRASP. [Interações da Release 3](docs/modelagem/interacoes.md#lab05s01--interações-da-release-3) · [Diagramas da Lab05S01](docs/modelagem/diagramas/README.md#release-3--lab05s01)

## Release 02 / Sprint 2 / Lab04S02

**[Diagrama UML e preparação da implantação](docs/modelagem/implantacao.md)** · [Comandos e configuração](README.md#preparação-da-release-02--sprint-2-lab04s02)

A Sprint 2 entrega o diagrama DI01 e prepara o backend Docker, o PostgreSQL no Render e o frontend React com proxy para a API. A publicação efetiva na nuvem ficou pendente por decisão do grupo. A análise crítica e as refatorações de outro projeto pertencem à Lab04S03.

## Release 02 / Sprint 1 / Lab04S01

**[Diagramas de sequência, visão geral de interação e correspondência com o código](docs/modelagem/interacoes.md#lab04s01--interações-da-release-02)**

A seção 4.4 do [enunciado do laboratório 4](LABORATORIO_4_LAB_DESENVOLVIMENTO_DE_SOFTWARE%20%281%29.pdf) exige os diagramas UML e os casos de uso restantes. A entrega, consolidada na branch **`Release_02`**, contém nove diagramas de sequência (UC01–UC12 e manutenção dos cadastros), um diagrama de visão geral de interação e a rastreabilidade para os fluxos implementados no backend/React. Fontes PlantUML e exportações SVG/PNG estão em `docs/modelagem/diagramas/`. A [conferência básica e o roteiro de demonstração](README.md#conferência-básica-da-release-02--sprint-1) registram os limites desta etapa; a campanha completa de testes fica para depois.

## Entrega histórica — Lab03S02 / Sprint 2

**[Entrega, escopo e instruções para executar](docs/entrega-sprint-2/README.md)** · [Modelo ER](docs/entrega-sprint-2/MODELO_ER.md) · [Roteiro de apresentação](docs/entrega-sprint-2/ROTEIRO_APRESENTACAO.md)

O código executável está em [sprint2/](sprint2/). A aplicação inclui CRUD inicial de aluno e empresa parceira, interface web, API JSON, SQLAlchemy ORM e DAOs sobre SQLite.

## Entregáveis de modelagem — Lab03S01 / Sprint 1

Este é o material para revisar com o grupo, entregar na disciplina e usar como base para o desenvolvimento.

**[Relatório completo da sprint 1 em PDF](docs/entrega-sprint-1/Lab03S01-Sistema-de-Moeda-Estudantil.pdf)** · [Entrega e geração do relatório](docs/entrega-sprint-1/README.md) · [Roteiro de apresentação](docs/entrega-sprint-1/ROTEIRO_APRESENTACAO.md)

| Entregável | O que contém | Abrir |
| --- | --- | --- |
| Casos de uso | Diagrama, atores, objetivos e fluxos | [Casos de uso](docs/modelagem/casos-de-uso.md) |
| Histórias do usuário | Necessidades dos perfis e critérios de aceitação | [Histórias](docs/modelagem/historias-do-usuario.md) |
| Classes | Diagrama de domínio, relações e restrições | [Classes](docs/modelagem/classes.md) |
| Componentes | Diagrama da arquitetura MVC e responsabilidades | [Componentes](docs/modelagem/componentes.md) |

[Requisitos e decisões](docs/modelagem/requisitos.md): referência única para conferir o que veio do enunciado, quais escolhas foram propostas e quais definições ainda precisam ser confirmadas.

Cada documento de diagrama contém sua imagem e os links para a fonte `.puml` e as exportações SVG/PNG.

## Aplicação atual e base de persistência

| Entregável | O que contém | Abrir |
| --- | --- | --- |
| Modelo ER e persistência | Relações, esquema implementado, ORM e transações | [Modelo ER e estratégia](docs/modelagem/persistencia.md) |
| Backend | Cadastros, acesso dos três perfis, moedas, vantagens, cupons, SMTP e JPA | [Código Java](backend/src/) |
| Frontend | Cadastros, professor, saldo/extrato, reconhecimento, catálogo e resgate | [Código React](frontend/src/) |

O ER de base retrata a Release 02. A [persistência](docs/modelagem/persistencia.md#migrações-da-release-3) documenta as migrações seguintes. Comandos de execução e compilação ficam no [README](README.md). A apresentação de base está disponível em [PowerPoint editável](docs/apresentacao/Sistema-de-Moeda-Estudantil.pptx), com notas de fala, e em [PDF](docs/apresentacao/Sistema-de-Moeda-Estudantil.pdf). São 16 slides sobre tecnologias, modelos, código e demonstração do fluxo de moedas. O [índice dos diagramas](docs/modelagem/diagramas/README.md) reúne os caminhos atuais das fontes e imagens citadas na apresentação. Para gerar novamente, instale `python-pptx` e `reportlab<5` e execute `python scripts/gerar-apresentacao.py`.

## Insumos de elaboração — consulta opcional

[Referências utilizadas](docs/insumos/README.md): resumo do enunciado como fonte, aplicações semelhantes e documentação técnica consultada. Esse material explica a origem da modelagem; não faz parte dos quatro entregáveis nem acrescenta funcionalidades.

## Atualizar os diagramas

Edite o `.puml` correspondente e, com Java no PATH, execute na raiz do repositório:

```powershell
./scripts/renderizar-diagramas.ps1
```

O [script de renderização](scripts/renderizar-diagramas.ps1) usa PlantUML 1.2026.8, verifica sua distribuição e gera novamente as imagens SVG/PNG.

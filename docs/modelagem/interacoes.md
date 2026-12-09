# Diagramas de interação e estados

[Sumário](../../SUMARIO.md) · [Índice dos diagramas](diagramas/README.md) · [Casos de uso](casos-de-uso.md) · [Requisitos e decisões](requisitos.md)

## Lab05S01 — Interações da Release 3

As três funcionalidades ampliam os fluxos do catálogo, do resgate e dos emails. Os diagramas de estados mostram as transições e seus eventos. As visões gerais identificam os responsáveis, as decisões e os resultados alternativos. Em cada diagrama, o quadro `ref` destaca uma interação do fluxo.

| Funcionalidade | Estados | Visão geral |
| --- | --- | --- |
| **2.3** · Ciclo de vida dos resgates | [Resgate](diagramas/estados-resgate/estados-resgate.svg) | [Da solicitação à confirmação, ao cancelamento ou à expiração](diagramas/visao-geral-ciclo-resgate/visao-geral-ciclo-resgate.svg) |
| **2.4** · Cupons e comprovantes por categoria | [Notificação do comprovante](diagramas/estados-comprovante/estados-comprovante.svg) | [Cadastro, emissão e envio](diagramas/visao-geral-comprovante/visao-geral-comprovante.svg) |
| **2.2** · Políticas de concessão de benefícios | [Cotação no portal](diagramas/estados-cotacao/estados-cotacao.svg) | [Configuração da política, cotação e confirmação](diagramas/visao-geral-beneficios/visao-geral-beneficios.svg) |

### 2.3 · Ciclo de vida dos resgates

Registrar o débito e o código deixou de ser suficiente para controlar a utilização do cupom. **GoF State** concentra em `EstadoResgate` as transições permitidas em cada estado. Pelo **GRASP Especialista da Informação**, `Resgate` usa o estado e o prazo que possui para determinar o efeito de cada evento. Pelo **GRASP Controlador**, `ResgateService` autoriza a empresa ou o aluno, bloqueia o resgate e coordena a transação com o repositório e a conta.

O pedido aceito compromete débito, código, estado inicial e notificações na mesma transação. O primeiro aceite SMTP da mensagem do aluno habilita a utilização por sete dias. Só a empresa responsável pode confirmar o uso. O aluno titular pode cancelar enquanto o resgate estiver solicitado ou aguardando utilização dentro do prazo. Expiração e cancelamento gravam a transição e um único crédito de devolução, ligado ao débito original.

### 2.4 · Cupons e comprovantes por categoria

O portal precisa emitir documentos com campos próprios sem concentrar a instanciação no serviço de moedas. **GoF Factory Method** define `EmissorComprovante.emitir` para montar o conteúdo comum e delega `criarDocumento` ao emissor da categoria. Pelo **GRASP Criador**, cada emissor constrói seu comprovante a partir dos dados que conhece. Os formatos implementados são cupom geral, cupom de restaurante, comprovante de mensalidade e voucher de produto.

O React apresenta os campos da categoria e o backend valida a combinação. Ao resgatar, o serviço seleciona o emissor, grava a categoria no resgate e persiste duas notificações com o conteúdo emitido e o mesmo código. Cada tentativa de envio tem sua própria transação. Uma falha de SMTP agenda nova tentativa com o conteúdo já gravado. O estado `DISPENSADA` encerra o envio quando o resgate deixou de admitir a notificação.

### 2.2 · Políticas de concessão de benefícios

O custo efetivo varia conforme a oferta e, na política progressiva, conforme o saldo. **GoF Strategy** encapsula as regras de custo fixo, desconto fixo em moedas e desconto progressivo por faixa de saldo. Pelo **GRASP Polimorfismo**, cada opção de `PoliticaBeneficio` implementa o mesmo cálculo e valida seus parâmetros. `Vantagem` delega o cálculo à política cadastrada.

O React pede uma prévia à API. Na confirmação, `MoedasService` calcula novamente com a conta bloqueada. Se o custo mudou, devolve conflito para que o aluno confira a nova cotação. Uma requisição já efetivada devolve o mesmo resgate. A cotação é transitória e o extrato registra o custo debitado.

## Lab04S01 — Interações da Release 02

Este documento reúne a primeira entrega da Release 02, identificada como **Lab04S01** na seção 4.4 do [enunciado do laboratório 4](../../LABORATORIO_4_LAB_DESENVOLVIMENTO_DE_SOFTWARE%20%281%29.pdf). O arquivo mantém o cabeçalho “Laboratório 3”, mas acrescenta as etapas Lab04S01–Lab04S03. A entrega pede diagramas de sequência, diagrama de visão geral de interação em UML e implementação dos casos de uso restantes da release anterior.

A Release 02 consolidou o acesso do professor, o crédito semestral, o reconhecimento, o saldo/extrato, as vantagens com foto, o resgate, o cupom e as notificações. Os diagramas a seguir registram esse recorte e incluem os cadastros existentes para cobrir UC01–UC12. A implantação pertence à **Lab04S02** e a análise crítica de outro projeto à **Lab04S03**.

## Visão geral de interação

[Fonte PlantUML](diagramas/visao-geral-interacao/visao-geral-interacao.puml) · [SVG](diagramas/visao-geral-interacao/visao-geral-interacao.svg) · [PNG](diagramas/visao-geral-interacao/visao-geral-interacao.png)

![Visão geral de interação](diagramas/visao-geral-interacao/visao-geral-interacao.svg)

O diagrama usa fluxo de controle de atividades, nó inicial/final, decisões com guardas e quadros **ref** de uso de interação. Cada quadro referencia um DS da tabela abaixo; não representa uma classe ou componente. A escolha de origem representa disparos independentes: ação humana, processamento de crédito ou worker de email. Assim, o processamento interno não exige login nem fica subordinado ao percurso de uma tela.

O login é precondição das funções protegidas. Uma sessão permite várias operações do próprio perfil. As recusas e os efeitos transacionais aparecem nos diagramas de sequência; o percurso geral retorna à escolha de operação quando a sessão continua. O envio externo de email não faz parte da transação financeira: DS04/DS06 persistem a intenção, e DS08 processa os registros confirmados.

O percurso humano inclui correção do cadastro inicial e manutenção do próprio cadastro em DS09. Após inativação confirmada, a sessão já está encerrada; DVI01 não exige outro logout. Uma resposta incerta em envio/resgate permite repetir a interação com o mesmo `requisicaoId`, como detalhado em DS04/DS06.

## Diagramas de sequência e rastreabilidade

| Diagrama | Casos de uso / requisitos | Implementação correspondente |
| --- | --- | --- |
| [DS01 — Cadastros](#ds01--cadastros) | UC01, UC02; RF01, RF02, RF10, RF16 | `CadastrosController`, `CadastrosService`, repositories de cadastros e `PasswordEncoder` |
| [DS02 — Autenticação](#ds02--autenticação) | UC03; RF16, RF03 como precondição | `SecurityConfig`, `UsuarioRepository`, sessão em `CadastrosController`/`CadastrosService` |
| [DS03 — Vantagens](#ds03--vantagens) | UC04, UC05; RF09, RF11 | `MeritoController`, `CatalogoService`, `VantagemRepository` |
| [DS04 — Reconhecimento](#ds04--reconhecimento) | UC06 inclui UC10; RF05, RF06 | `ProfessorService`, `MoedasService.enviar`, repositories de contas, movimentos e notificações |
| [DS05 — Saldo e extrato](#ds05--saldo-e-extrato) | UC07; RF07, RF08 | `MeritoController`, `MoedasService.consultar` |
| [DS06 — Resgate e cupom](#ds06--resgate-e-cupom) | UC08 inclui UC11 e UC12; RF12–RF15 | `MoedasService.resgatar`, `Movimentacao.resgate`, `NotificacaoRepository` |
| [DS07 — Crédito semestral](#ds07--crédito-semestral) | UC09; RF04 | `CreditoSemestralJob`, `CreditoSemestralService` |
| [DS08 — Emails](#ds08--emails) | UC10, UC12; RF06, RF14, RF15 | `EmailJob`, `EmailService`, `NotificacaoRepository`, `NotificacaoEmail`, `JavaMailSender` |
| [DS09 — Manutenção do cadastro](#ds09--manutenção-do-cadastro) | Complemento de UC01/UC02; D15 e CRUDs preservados da Release 01 | `CadastrosController`, `CadastrosService`, handlers de logout do Spring Security |

Os fontes Java estão nos pacotes [cadastro](../../backend/src/main/java/br/pucminas/moedaestudantil/cadastro/), [merito](../../backend/src/main/java/br/pucminas/moedaestudantil/merito/) e [config](../../backend/src/main/java/br/pucminas/moedaestudantil/config/). A interface fica em [frontend/src](../../frontend/src/). RF identifica o enunciado; os detalhes de autorização, concorrência, semestre e persistência seguem as decisões D01–D15, sem tratá-las como exigências literais da disciplina.

### Convenções

- Linhas de vida representam atores e instâncias dos componentes existentes; os repositories agrupados são uma simplificação visual, não uma nova classe de acesso a dados.
- Setas contínuas indicam chamadas/mensagens; tracejadas indicam retorno. `alt`, `opt` e `loop` representam alternativas, comportamento opcional e repetição. `ref` referencia outra interação.
- Os grupos de transação abrangem o método de service interceptado pelo Spring. O commit ocorre antes do retorno ao controller; exceções revertem os efeitos da operação. Entidades gerenciadas têm alterações persistidas por JPA no flush/commit.
- Controllers recebem e retornam DTOs; React apresenta os resultados. Spring Security trata sessão, perfil e CSRF; services revalidam usuário ativo e regras. Repositories acessam PostgreSQL via JPA.
- As chamadas de autorização e consultas auxiliares podem agrupar acessos internos para manter os diagramas legíveis. Os fluxos não substituem o código nem constituem evidência de execução de testes.

### DS01 — Cadastros

[Fonte](diagramas/sequencia-cadastros/sequencia-cadastros.puml) · [SVG](diagramas/sequencia-cadastros/sequencia-cadastros.svg) · [PNG](diagramas/sequencia-cadastros/sequencia-cadastros.png)

![Sequência de cadastros](diagramas/sequencia-cadastros/sequencia-cadastros.svg)

Preserva os cadastros da Release 01: aluno seleciona instituição existente e recebe conta zerada; empresa não recebe carteira. A senha é transformada em hash BCrypt e não aparece no DTO de saída. Consulta, alteração e inativação do titular estão detalhadas em DS09; exclusão conserva o histórico. Professores são pré-cadastrados por importação institucional, fora do cadastro público.

### DS02 — Autenticação

[Fonte](diagramas/sequencia-autenticacao/sequencia-autenticacao.puml) · [SVG](diagramas/sequencia-autenticacao/sequencia-autenticacao.svg) · [PNG](diagramas/sequencia-autenticacao/sequencia-autenticacao.png)

![Sequência de autenticação](diagramas/sequencia-autenticacao/sequencia-autenticacao.svg)

O processamento do login é do Spring Security. A interface obtém CSRF, envia formulário de credenciais e consulta o perfil da sessão. Antes de cada operação de escrita, busca o token novamente, inclusive após autenticação. Credenciais inválidas e cadastro inativo recebem resposta genérica. Não há controller fictício de autenticação de senha.

### DS03 — Vantagens

[Fonte](diagramas/sequencia-catalogo/sequencia-catalogo.puml) · [SVG](diagramas/sequencia-catalogo/sequencia-catalogo.svg) · [PNG](diagramas/sequencia-catalogo/sequencia-catalogo.png)

![Sequência de vantagens](diagramas/sequencia-catalogo/sequencia-catalogo.svg)

A empresa autenticada publica vantagem em seu próprio nome. O multipart é vinculado ao `VantagemEntrada`, com Bean Validation na API e no service para descrição, custo positivo e presença da foto. O service verifica o conteúdo PNG/JPEG de até 2 MiB e 8 megapixels. O aluno vê ofertas de empresas ativas; a empresa lista somente suas ofertas. Consulta e seleção não debitam saldo.

### DS04 — Reconhecimento

[Fonte](diagramas/sequencia-envio-moedas/sequencia-envio-moedas.puml) · [SVG](diagramas/sequencia-envio-moedas/sequencia-envio-moedas.svg) · [PNG](diagramas/sequencia-envio-moedas/sequencia-envio-moedas.png)

![Sequência de envio de moedas](diagramas/sequencia-envio-moedas/sequencia-envio-moedas.svg)

O professor escolhe aluno ativo da mesma instituição (D09) e informa quantidade e motivo obrigatório. A transação bloqueia contas em ordem do UUID da conta, verifica novamente a identificação do comando e confirma débito, crédito, movimento e notificação juntos. Repetir um comando com o mesmo conteúdo retorna o registro original; reutilizar o UUID com conteúdo diferente gera conflito. O envio SMTP fica em DS08.

React guarda os dados e a identificação antes de enviar. Falha de rede, timeout de 20 segundos ou resposta sem confirmação conserva a pendência para repetir o mesmo comando, inclusive após recarregar a página. O timeout do cliente não cancela uma transação já confirmada no servidor. A entrada também é validada no service para impedir envio com motivo vazio fora do controller.

### DS05 — Saldo e extrato

[Fonte](diagramas/sequencia-extrato/sequencia-extrato.puml) · [SVG](diagramas/sequencia-extrato/sequencia-extrato.svg) · [PNG](diagramas/sequencia-extrato/sequencia-extrato.png)

![Sequência de saldo e extrato](diagramas/sequencia-extrato/sequencia-extrato.svg)

O usuário consulta somente a própria conta. A transação de leitura usa `REPEATABLE_READ`: saldo e extrato representam o mesmo snapshot do PostgreSQL, mesmo com movimentações simultâneas. O extrato distingue crédito semestral, reconhecimento enviado/recebido e resgate, incluindo motivo e código do cupom quando cabíveis. Empresa não tem conta; a API não permite escolher o id de outra pessoa.

### DS06 — Resgate e cupom

[Fonte](diagramas/sequencia-resgate/sequencia-resgate.puml) · [SVG](diagramas/sequencia-resgate/sequencia-resgate.svg) · [PNG](diagramas/sequencia-resgate/sequencia-resgate.png)

![Sequência de resgate](diagramas/sequencia-resgate/sequencia-resgate.svg)

O service bloqueia a conta do aluno, revalida idempotência, disponibilidade e saldo, debita o custo e cria uma movimentação com código UUID, custo e descrição históricos. O cupom é um campo dessa movimentação; não há entidade separada nem crédito para a empresa. As duas intenções de email contêm o mesmo código e integram a transação do resgate. Falha de persistência desfaz toda a operação. Uma colisão do código é recusada pela restrição única do banco; a implementação atual não faz nova geração automática dentro da mesma tentativa.

A recuperação no React segue a mesma identificação persistida de DS04. Uma falha ao limpar o armazenamento local depois de receber sucesso não oculta o cupom confirmado; eventual repetição retorna o mesmo resgate.

### DS07 — Crédito semestral

[Fonte](diagramas/sequencia-credito-semestral/sequencia-credito-semestral.puml) · [SVG](diagramas/sequencia-credito-semestral/sequencia-credito-semestral.svg) · [PNG](diagramas/sequencia-credito-semestral/sequencia-credito-semestral.png)

![Sequência de crédito semestral](diagramas/sequencia-credito-semestral/sequencia-credito-semestral.svg)

Processamento interno na inicialização e em janeiro/julho, em `America/Sao_Paulo` (D04). Cada professor ativo é tratado em transação própria: bloqueio da conta, verificação do crédito do período e soma de 1.000 ao saldo restante. Não existe endpoint administrativo de crédito. Reexecução ignora créditos já confirmados.

### DS08 — Emails

[Fonte](diagramas/sequencia-emails/sequencia-emails.puml) · [SVG](diagramas/sequencia-emails/sequencia-emails.svg) · [PNG](diagramas/sequencia-emails/sequencia-emails.png)

![Sequência de emails](diagramas/sequencia-emails/sequencia-emails.svg)

O worker consulta até dez notificações elegíveis por lote, bloqueadas com `SKIP LOCKED`. Cada mensagem tem resultado individual; falha de SMTP agenda nova tentativa sem novo débito ou cupom. O reconhecimento produz um email para o aluno; o resgate produz dois, para aluno e empresa. O envio oferece repetição de tentativas, não garantia de email exatamente uma vez: queda após aceite SMTP e antes do commit pode repetir a mensagem. Mailpit captura mensagens locais; entrega externa depende da configuração SMTP.

### DS09 — Manutenção do cadastro

[Fonte](diagramas/sequencia-manutencao-cadastro/sequencia-manutencao-cadastro.puml) · [SVG](diagramas/sequencia-manutencao-cadastro/sequencia-manutencao-cadastro.svg) · [PNG](diagramas/sequencia-manutencao-cadastro/sequencia-manutencao-cadastro.png)

![Sequência de manutenção do cadastro](diagramas/sequencia-manutencao-cadastro/sequencia-manutencao-cadastro.svg)

Detalha os CRUDs preservados da Release 01. Aluno e empresa consultam, editam e inativam somente o próprio cadastro; usuário ativo e titularidade são revalidados pelo service. A inativação confirma `ativo=false` antes de encerrar a sessão e conserva o histórico financeiro. Não acrescenta ator administrativo, exclusão física, edição de credenciais ou CRUD público de professor. A manutenção é uma decisão D15 e uma entrega anterior do laboratório, sem criar um novo requisito RF.

## Conferência e apresentação

Verificações concluídas em 18/11/2026: sintaxe PlantUML dos dez diagramas (nove sequências e DVI01), exportações SVG/PNG, revisão das imagens alteradas, links locais, build Java com testes ignorados, build React, lint e formatação. Também passou uma conferência básica com PostgreSQL temporário e SMTP local: autenticação dos perfis, CSRF, validação de vantagens, crédito, envio, resgate, idempotência e três emails com o cupom compartilhado. No navegador, a recuperação de uma resposta perdida após recarga preservou o saldo e o resgate original. Ambiente, comandos e roteiro de demonstração estão no [README](../../README.md#conferência-básica-da-release-02--sprint-1).

Essas verificações não substituem a campanha completa de testes, que permanece para a etapa posterior definida pelo grupo. Não houve implantação na nuvem nesta sprint.

Para apresentar: abrir DVI01 para explicar os três tipos de disparo; mostrar DS04 e DS06 para justificar transações e idempotência; mostrar DS08 para separar confirmação financeira de entrega de email; usar a tabela de rastreabilidade para localizar os demais casos no código. Os comandos de execução, verificação e atualização dos diagramas ficam no [README](../../README.md).

Referência de notação do DVI: [documentação de visão geral de interação do draw.io](https://www.drawio.com/docs/diagram-types/uml/interaction-overview/). A sintaxe dos diagramas de sequência segue a [documentação do PlantUML](https://plantuml.com/sequence-diagram).

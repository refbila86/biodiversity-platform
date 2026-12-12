# Changelog

Todas as mudanças importantes deste projecto vão ficar registadas aqui.

O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/)
e o versionamento segue o [Semantic Versioning](https://semver.org/lang/pt-BR/):
`MAJOR.MINOR.PATCH` — `1.1.0`

- `PATCH` — correcção de bug, sem funcionalidade nova
- `MINOR` — funcionalidade nova, sem quebrar o que já existe
- `MAJOR` — mudança que quebra o que já existe

---

## [Unreleased]
### Adicionado
- (aqui vai o que estás a fazer agora — quando fechares a versão, passa para uma secção nova com data)

---

## [1.5.1] - 2026-12-10
### Adicionado

#### Utilizadores e Perfis (`UserAccount` / `Role`)
- Entidade `RoleEntity` com código, nome, descrição, estado e auditoria
- Perfis disponíveis:
  Administrador, Editor Institucional, Validador, Visualizador Técnico, Decisor
- Entidade `UserAccountEntity` com instituição, perfil, nome, email, username, palavra-passe, NUIT, estado, último login e auditoria
- Campo **NUIT** com 9 caracteres no cadastro do utilizador
- Tela `users.xhtml` (lista) + `user-account-include.xhtml` (formulário) no padrão `institutions.xhtml` / `institution-include.xhtml`
- Tela de utilizadores com cards, como as outras telas
- CRUD completo: criar, listar, editar, eliminar, activar / inactivar
- Listagem de utilizadores **filtrada pela instituição logada**
- Na tela de utilizadores, primeiro lista as instituições, depois o utilizador preenche os dados cadastrais
- `UserAccountBean` com Spring `@Component` + `@Scope("session")`, sem Lombok
- Repositórios e serviços `Role` e `UserAccount` no padrão Repository
- Pesquisa de utilizador por email, username e NUIT

#### Segurança — Palavra-passe
- Palavra-passe gravada com **BCrypt** (`BCryptPasswordEncoder`)
- Palavra-passe nunca gravada em texto simples
- Campo `last_login_at` com `nullable = true`

#### Header — Utilizador Logado
- Dados do utilizador logado alinhados à **esquerda** no header / topbar
- Lado direito só com idioma, notificações e logout
- Exibição da instituição logada com **nome completo, sem corte**
- Exibição do **nome do perfil**, não do código
- Exibição do **nome completo** e do **NUIT** do utilizador logado
- `LoggedUserBean` com instituição, perfil, nome e NUIT do utilizador logado

#### Acções — Visibilidade por UGB
- Listagem de acções filtrada pela UGB logada
- Regra da super-UGB **35A000141**: vê **todas** as acções, de **todas** as UGBs, incluindo `35A004241`
- Outra UGB só vê as suas próprias acções
- Lista de UGBs no formulário da Acção filtrada pela mesma regra
- Na criação, a UGB é preenchida automaticamente com a UGB logada, quando não é a super-UGB
- Totais, contadores por estado e totais planificado / orçamentado a respeitar a visibilidade da UGB logada

#### Acções — Código Único por UGB
- Código da Acção **único por UGB**
- A mesma sequência pode existir em UGBs diferentes
  Ex: `35A000141` e `35A004241` podem ter ambas `ACTI. AGR20260001` / `PROJ. AGR2026OF01`
- Sequência da Acção calculada **só dentro da UGB** que está a gravar
- Constraint `UNIQUE(code, ugb_id)` na tabela da Acção
- `ActionEntity` com `JOIN FETCH` para `ugb`, `subprogram` e `productIndicator`

#### Execução da Acção (`action-execution.xhtml`)
- Contadores por estado na tela de execução: Criada, Em Curso, Planificada, Atrasada, Concluído, Orçamentada, Executada
- Diálogo **Mudar Estado** na linha da tabela
- Lista de estados no diálogo a partir de `ActionEstadoEnum`
- Fonte de financiamento por acção na lista, a partir de `ActionBudget`
- Botão Guardar do diálogo de estado com fecho e actualização da lista

#### Dashboard
- Painel 1 — 2 gráficos:
  Orçamento vs. Execução por Trimestre + Acções por Estado
- Painel 2 — 2 gráficos:
  Acções por UGB x Instrumento + Metas por Instrumento
- Gráfico **Acções por UGB x Instrumento** em linha, com uma linha por instrumento estratégico
- Gráfico **Metas por Instrumento** em linha, com total de metas por instrumento estratégico
- Painel 3 — **Mapa + Indicadores no mesmo painel**:
  Mapa de Moçambique + Indicadores Utilizados
- Mapa de Moçambique com as 11 províncias numeradas e legenda clicável
- Secção Indicadores Utilizados com Metas, Instrumentos e Metas por Acção
- Gráficos com controlos: tipo (linha / barras / donut / circular / polar / empilhado), mostrar valores e mostrar legenda
- Filtro por ano no dashboard com actualização dos gráficos
- Contadores animados nos cards do dashboard
- Filtro de Actividades Recentes por estado ao clicar num segmento do gráfico

---

## [1.5.0] - 2026-12-08
### Adicionado

#### Anos Fiscais (`FiscalYear`)
- Entidade `FiscalYearEntity` com ano, descrição e estado
- Tela `fiscal-year.xhtml` com diálogo de inclusão / edição na mesma página
- CRUD completo: criar, listar, editar, eliminar, activar / inactivar
- Contadores automáticos: Total / Activos / Inactivos
- Ligação no menu Administração → Anos Fiscais
- Conversor `FiscalYearConverter` com `Long` IDs
- `hashCode` / `equals` com `getId()`

#### Moedas (`Currency`)
- Entidade `CurrencyEntity` com país e símbolo
- Tela `currency.xhtml` com diálogo de inclusão / edição na mesma página
- CRUD completo: criar, listar, editar, eliminar, activar / inactivar
- Contadores automáticos: Total / Activos / Inactivos
- Ligação no menu Administração → Moedas, depois de Anos Fiscais
- Conversor com `Long` IDs
- `hashCode` / `equals` com `getId()`

#### Acção Orçamental (`ActionBudget`)
- Entidade `ActionBudgetEntity` com acção, fonte de financiamento, ano fiscal, instrumento de planificação, valor orçamentado e estado
- Fluxo em 3 ecrãs a partir da Acção: Acção → Acção Orçamental → Confirmar
- 1º ecrã: dados da acção (meta, planificada) só para consulta
- 2º ecrã: campos específicos do orçamento, sem redefinir a planificada
- 3º ecrã: confirmar todos os dados e só lá é que grava
- Botão **Adicionar Acção Orçamental** na lista de Acções
- Tela `action-budget.xhtml` + `action-budget-data.xhtml` + `action-budget-data-confirm.xhtml` no padrão da Acção Planificada
- Ano do orçamento vindo do Ano Fiscal, sem campo ano no formulário
- Conversores `FundingSourceConverter` e `StrategicInstrumentConverter` com `Long` IDs
- `hashCode` / `equals` com `getId()` nas entidades usadas nos conversores

#### Estado da Acção (`ActionEstadoEnum`)
- Enum `ActionEstadoEnum` com:
  Em curso, Planificada, Atrasada, Concluído, Orçamentado
- Cada valor do enum com `code` e `label`
- Campo `estado` na `ActionEntity` com `@Enumerated(EnumType.STRING)`
- Lista de Acções sem a coluna Localização
- Lista de Acções com a coluna Estado a mostrar o enum, com cores por estado

#### Actualização Automática do Estado da Acção
- Ao gravar a Meta da Acção (`ActionTarget`), a acção passa automaticamente para **Em curso**
- Ao gravar a Acção Planificada (`ActionPlanned`), a acção passa automaticamente para **Planificada**
- Ao gravar a Acção Orçamental (`ActionBudget`), a acção passa automaticamente para **Orçamentado**
- Actualização do estado só na confirmação / gravação, não ao adicionar à grelha

---

## [1.4.0] - 2026-12-04
### Adicionado

#### Acção Planificada (`ActionPlanned`)
- Entidade `ActionPlannedEntity` com acção, meta da acção, valor planificado, ano, estado e status
- Tela `action-planned.xhtml` com dados da acção no topo
- Grelha com `actionTarget.target.description` e campo de valor planificado
- Valor planificado por meta, com campo alinhado à direita
- Botão Adicionar na mesma linha dos campos, sem compressão
- Tela de confirmar `action-planned-confirm.xhtml` — só lá é que grava
- Ao gravar a Acção Planificada grava o ano e o id do utilizador logado
- Auditoria com `CREATED_BY_ID` / `UPDATED_BY_ID` e `CREATED_AT` / `UPDATED_AT`

#### Metas da Acção (`ActionTarget`)
- Entidade `ActionTargetEntity` com acção, meta, meta financeira, contribuição esperada, ano, estado e status
- Tela `action-target.xhtml` com hero verde e cards no padrão `focal-point-include`
- Selecção de **uma meta de cada vez** por `selectOneMenu`
- Botão Adicionar na mesma linha: Meta | Meta Financeira | Contribuição Esperada | Botão
- Campo Meta Financeira alinhado à direita, com símbolo `MT`, separador decimal `,` e milhar `.`
- Adicionar lista na grelha por baixo **sem persistir**
- Bloqueio de metas duplicadas por acção com mensagem `Esta meta já foi adicionada a esta acção`
- Metas na grelha vindas de `ActionTarget` ligado à acção, não de todas as metas do sistema
- Botão Próximo Ecrã abre a tela de confirmar
- Tela de confirmar `action-target-confirm.xhtml` — só lá é que grava
- Ao gravar grava o ano e o id do utilizador logado
- Editar e Eliminar na grelha, com diálogo de confirmação para eliminar

#### Ver Acção (`action-view.xhtml`)
- Tela de ver Acção completa, com tudo sobre a acção
- Campos no estilo profissional `codigo: XXXXX` / `nome: XXXXX`
- Layout ponta a ponta, com header a ocupar toda a largura
- Secção de Metas da Acção ligadas
- Secção de Acção Planificada
- Sem botão Editar na tela de ver
- Botões Voltar no topo e no rodapé

---

## [1.3.0] - 2026-12-03
### Adicionado

#### Metas (`Target`)
- Entidade `TargetEntity` com código, descrição, instrumento estratégico, ano, estado e status
- Código da Meta **automático e não editável**
- Tela `targets.xhtml` (lista) com estrutura `focal-point-include`
- Tela `target-include.xhtml` (formulário) com hero verde `#0b3d2e` para `#0f5c40` `55%` para `#178a5c`, `inst-card`, `inst-section-title`, `inst-grid`, `inst-field`
- CRUD completo: criar, listar, editar, ver, eliminar, activar / inactivar
- Navegação a partir da lista: `targetBean.prepareNew()` para `/pages/strategy/target-include`
- Associação Meta ↔ Instrumento Estratégico

---

## [1.2.0] - 2026-12-02
### Adicionado

#### Acções (`Action`)
- Entidade `ActionEntity` com código, descrição, subprograma, tipo de acção, datas, ano, estado e status
- Enum `ActionTypeEnum` com `ACTIVIDADE` e `PROJECTO` para tipo de acção
- `ActionRepositoryImpl` como única implementação do repositório
- `NamedQueries` na entidade: `findAll`, `findAllOrdered`, `countAll`
- Associação com instituição via `ugb`, não por `institutionId`
- Código da Acção com pré-visualização: código do programa + sufixo
- Tela `action.xhtml` (lista) + `action-include.xhtml` (formulário)
- CRUD completo: criar, listar, editar, ver, eliminar, activar / inactivar
- Ao gravar a Acção grava o ano e o id do utilizador logado
- Auditoria com `CREATED_BY_ID` / `UPDATED_BY_ID` e `CREATED_AT` / `UPDATED_AT`
- `ActionBean` com Spring `@Component` + `@Scope("session")`, sem Lombok
- Conversores com `Long` IDs, não com entidades inteiras
- `hashCode` / `equals` com `getId()`

---

## [1.1.0] - 2026-12-01
### Adicionado

#### Unificação dos Indicadores — Classe Base
- Nova classe base `AbstractIndicatorEntity` com `@MappedSuperclass`
- Campos comuns a todos os indicadores, escritos **1 só vez** na base:
  `id`, `code`, `name`, `description`, `measureUnit`, `active`, `status`, `year`, `createdAt`
- Getters / setters explícitos, sem Lombok, variáveis e métodos em inglês
- Relação `measureUnit` com `LAZY`
- **Bean, Repository, Service e XHTML não mudaram** —
  `getCode()`, `getName()`, `getDescription()`, `getMeasureUnit()`, `getActive()` continuam iguais,
  agora herdados da base

#### Indicadores a Herdar da Base
- `ImpactIndicatorEntity` → tabela `impact_indicators`
- `ResultIndicatorEntity` → tabela `result_indicators`
- `ProductIndicatorEntity` → tabela `product_indicators`
- `PriorityIndicatorEntity` → tabela `priority_indicators`
- Cada entidade ficou só com `@Entity`, `@Table`, `@NamedQueries` e, no caso do Prioritário, o campo próprio
- `NamedQueries` em cada entidade: `findAll`, `findOnlyActive`, `findByCode`
    + `findByDimension` no Prioritário

#### Indicador Prioritário — Campo Enum
- `PriorityIndicatorEntity` mantém o campo diferente: `dimension`
- `dimension` com `@Enumerated(EnumType.STRING)` + `@Column(name = "dimension")`
- Enum `Dimension` com 8 valores:
  Ecossistemas críticos, Áreas de conservação, Espécies ameaçadas e endémicas,
  Espécies invasoras, Poluição e ecossistemas, Conhecimento e dados,
  Fornecimento e orçamento, Género e comunidades
- Cada valor do enum com `label` — usado no accordion por Dimensão na tela
- `getDimension()` / `setDimension()` na entidade

---

## [1.0.0] - 2026-12-01
### Adicionado

#### Tela de Ver Subprograma (`subprograms-view.xhtml`)
- Tela de ver Subprograma completa, com dados do subprograma:
  código, descrição, programa, tipo, data de início, data de fim e estado
- Secção **Objectivos Específicos** com contador de registos
- Secção **Indicadores de Produto** com contador, nome, descrição e unidade de medida
- Secção **UGBs / Unidades Associadas** com contador, código, nome (`CÓDIGO - Nome`), ano e estado (Activo / Inactivo)
- Botões **Voltar** e **Editar** no topo e no rodapé
- Navegação a partir da lista: `SubprogramBean.goToView()` envia `?subprogramId=...`

#### SubprogramBean — Tela de Ver
- `viewSubprogramId` recebido por `f:viewParam name="subprogramId"`
- `initView(ComponentSystemEvent)` carrega subprograma + programa + validade do programa
- `viewSpecificObjectives` carregados por `findBySubprogram()`
- `viewProductIndicators` carregados por `findBySubprogram()`
- `viewSubprogramUnits` (UGBs) carregados por `loadViewSubprogramUnits()`
- `goBackFromView()` limpa `viewSubprogramId`, objectivos, indicadores e UGBs e volta para a lista

#### Unidades do Subprograma (`subprogram-units.xhtml`)
- Tela de Unidades / Instituições associadas ao subprograma
- Cabeçalho com subprograma seleccionado: descrição, código, programa e validade
- **3 cards a contar em tempo real:**
  Total de Unidades / Adicionadas / Disponíveis
- **PickList** esquerda / direita:
  Instituições Disponíveis → Instituições Seleccionadas
- PickList com `DualListModel<String>` — **sem converter**
- Rótulo com código em todo o lado: `CÓDIGO - Nome da Instituição`
- **DataTable com checklist** por baixo da PickList:
  check, #, código, instituição, estado (Seleccionada / Disponível)
- Checklist e PickList sincronizados nos 2 sentidos
- Filtros na PickList e na tabela
- Botões **Voltar** e **Próximo** em baixo — **Próximo só monta o preview, não grava**

#### Confirmar Unidades (`subprogram-unit-confirm.xhtml`)
- Página de confirmar **não editável**, com o mesmo layout da página de unidades
- Mesmos cards, mesmos dados do subprograma, mesma PickList — mas bloqueada (`disabled="true"`)
- Tabela só a mostrar o que vai ser gravado: código, instituição, ano, estado
- Botões **Voltar** (volta para as unidades sem gravar) e **Confirmar** (grava de verdade)
- `SubprogramUnitBean.goToConfirm()` monta o preview sem gravar
- `SubprogramUnitBean.confirm()` grava: apaga as removidas e grava as novas, com `year`, `status=ACTIVE` e `createdAt`

#### Objectivos Específicos do Subprograma
- Tela `subprogram-specific-objectives.xhtml` com PickList + Confirmar
- Tela de confirmar `subprogram-specific-objectives-confirm.xhtml`

#### Indicadores de Produto do Subprograma
- Tela `subprogram-product-indicator.xhtml` com PickList + Confirmar
- Tela de confirmar dos indicadores
- Associação Subprograma ↔ Indicador de Produto com `ProductIndicator` + `MeasureUnit`

#### Versionamento do Sistema
- `version.properties` — a versão vive num só sítio: `app.version=1.0.0`, `app.build=1`
- `VersionBean` (`@Component("versionBean")`, `@Scope("singleton")`) lê o `version.properties`
- `footer.xhtml` novo, com a versão em todas as páginas
- `main-template.xhtml` com o `footer.xhtml` activo
- `CHANGELOG.md` criado na raiz do projecto
- Regra de commits: `fix:` → PATCH, `feat:` → MINOR, `feat!:` → MAJOR
    + tag git por versão

---

## [0.9.0] - 2026-11-30
### Adicionado
#### Subprogramas
- Entidade `SubprogramEntity` com código, descrição, objectivo geral, tipo, programa, datas, ano, estado e status
- Código do subprograma com máscara: código do programa + 2 dígitos `01` a `99`
  Ex: programa `AGR01` + `01` = subprograma `AGR0101`
- `SubprogramTypeEnum` com os tipos de subprograma
- CRUD completo: criar, listar, editar, ver, eliminar, activar / inactivar
- Validação: datas do subprograma têm de ficar dentro da validade do programa pai
- Validação: código duplicado não é permitido
- Tela `subprograms.xhtml` (lista) + `subprogram-include.xhtml` (formulário) + `subprograms-view.xhtml` (ver)
- Botões por baixo da grelha: **Adicionar Objectivos Específicos** e **Adicionar Indicadores de Produto**

---

## [0.8.0] - 2026-11-28
### Adicionado
#### Programas
- Entidade `ProgramEntity` com código, descrição, objectivo, datas, instituição responsável, ano, estado e status
- Código do programa com máscara `###NN`: 3 letras maiúsculas + 2 dígitos `01` a `99`
  Ex: `AGR01`
- CRUD completo: criar, listar, editar, ver, eliminar, activar / inactivar
- Contadores automáticos: Total / Activos / Inactivos
- Cardinalidade: 1 programa = 1 instituição responsável / 1 instituição = 1 ou vários programas
- Tela `programs.xhtml` + `program-include.xhtml` + `program-view.xhtml`
- Associação Programa ↔ Indicadores de Resultado (`ProgramResultIndicator`)

---

## [0.7.0] - 2026-11-26
### Adicionado
#### Indicadores Prioritários
- Entidade `PriorityIndicatorEntity` mapeada para a tabela `priority_indicators`
- Enum `Dimension` com 8 valores
- Indicadores com tipos: **Impacto**, **Resultado** e **Produto**
- Tela `priority-indicators.xhtml` com indicadores agrupados por Dimensão
- Accordion por Dimensão — expande ao clicar
- Coluna Dimensão em **bold + bullet**, descrição em peso normal

#### Indicadores de Biodiversidade
- Entidade `BiodiversityIndicatorEntity` + `biodiversity-indicator.xhtml`
- Associação Indicador ↔ Unidade de Medida
- Associação Indicador ↔ Pilar / Dimensão

---

## [0.6.0] - 2026-11-24
### Adicionado
#### Instrumentos Estratégicos
- Entidade `StrategicInstrumentEntity` + telas `strategic-instruments.xhtml`
- Padrão `institution-include`: lista separada do formulário
- CRUD completo

#### Pontos Focais
- Entidade `FocalPointEntity` + telas `focal-points.xhtml`
- Associação Ponto Focal ↔ Instituição
- CRUD completo

---

## [0.5.0] - 2026-11-22
### Adicionado
#### Instituições
- Entidade `InstitutionEntity` com código, nome, sigla (acronym), tipo, entidade pública, unidade central, contactos e estado
- Sigla (acronym) obtida via `main_unit -> sector_id -> sector.acronym`
- **Unidade Central:** habilitada se `public_entity = true`, desabilitada e limpa se for `false`
- **Unidade Principal (Main Unit):** `MainUnitEntity` com `id` a iniciar em `100`, código, descrição, `sector_id`
- Telas `institutions.xhtml` + `institution.xhtml` + `institution-include.xhtml`
- CRUD completo com activar / inactivar e contadores automáticos

---

## [0.4.0] - 2026-11-20
### Adicionado
#### Sectores
- Entidade `SectorEntity` com código, sigla (acronym), descrição e estado
- Tela `sector.xhtml` — página de referência para o padrão lista + formulário
- CRUD completo

---

## [0.3.0] - 2026-11-18
### Adicionado
#### Unidades de Medida
- Entidade `MeasureUnitEntity` + tela `measure-units.xhtml`
- CRUD completo

---

## [0.2.0] - 2026-11-15
### Adicionado
#### Pilares
- Entidade `PillarEntity` + tela `pillar.xhtml`
- CRUD completo de pilares
- Hero verde no topo + botões verdes `institution-create-button`

---

## [0.1.0] - 2026-11-10
### Adicionado
#### Base do Sistema
- Projecto Java / Jakarta Faces + Spring Boot + JPA / Hibernate
- Template principal `main-template.xhtml` com sidebar, header, conteúdo e rodapé
- Template de login com perfil
- Exibição do utilizador logado no **header / topbar**
- Backing beans com Spring `@Component` + `@Scope("session")`
- Entidades sem Lombok, getters / setters explícitos, variáveis e métodos em inglês
- Relações JPA `LAZY`, `NamedQueries` nas entidades
- Padrão Repository: SQL / JPQL só na camada Repository
- Padrão `institution-include`: lista e formulário em páginas separadas
- UI padronizada: hero verde + botões verdes `institution-create-button`
# Changelog

Todas as mudanças importantes deste projecto vão ficar registadas aqui.

O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/)
e o versionamento segue o [Semantic Versioning](https://semver.org/lang/pt-BR/):
`MAJOR.MINOR.PATCH` — `1.0.0`

- `PATCH` — correcção de bug, sem funcionalidade nova
- `MINOR` — funcionalidade nova, sem quebrar o que já existe
- `MAJOR` — mudança que quebra o que já existe

---

## [Unreleased]
### Adicionado
- (aqui vai o que estás a fazer agora — quando fechares a versão, passa para uma secção nova com data)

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
- Checklist e PickList sincronizados nos 2 sentidos:
  marcar check → vai para a direita / mandar para a direita → marca o check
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
- Navegação `SubprogramSpecificObjectiveBean.goToConfirm()` com redirect directo

#### Indicadores de Produto do Subprograma
- Tela `subprogram-product-indicator.xhtml` com PickList + Confirmar
- Tela de confirmar dos indicadores
- Associação Subprograma ↔ Indicador de Produto com `ProductIndicator` + `MeasureUnit`

#### Versionamento do Sistema
- `version.properties` — a versão vive num só sítio: `app.version=1.0.0`, `app.build=1`
- `VersionBean` (`@Component("versionBean")`, `@Scope("singleton")`) lê o `version.properties`
- `footer.xhtml` novo, com a versão em todas as páginas:
  `Plataforma de Gestão de Biodiversidade — v1.0.0 (build 1)`
- `main-template.xhtml` com o `footer.xhtml` activo (antes estava comentado)
- `CHANGELOG.md` criado na raiz do projecto
- Regra de commits: `fix:` → PATCH, `feat:` → MINOR, `feat!:` → MAJOR
    + tag git por versão: `git tag -a v1.0.0 -m "Versão 1.0.0"`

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
- Validação: cada subprograma tem **uma** instituição responsável
- Tela `subprograms.xhtml` (lista) com contadores Total / Activos / Inactivos
- Tela `subprogram-include.xhtml` (formulário) com prefixo do programa + sufixo de 2 dígitos
- Tela `subprograms-view.xhtml` (ver) — primeira versão
- Botões por baixo da grelha: **Adicionar Objectivos Específicos** e **Adicionar Indicadores de Produto**
- Associação Subprograma ↔ Objectivos Específicos (`SubprogramSpecificObjective`)
- Associação Subprograma ↔ Indicadores de Produto (`SubprogramProductIndicator`)
  com o mesmo padrão do `ProgramResultIndicator`: Entity + NamedQueries + IRepository + Impl + IService + Impl + Bean + XHTML lista + confirmar

---

## [0.8.0] - 2026-11-28
### Adicionado
#### Programas
- Entidade `ProgramEntity` com código, descrição, objectivo, datas, instituição responsável, ano, estado e status
- Código do programa com máscara `###NN`: 3 letras maiúsculas + 2 dígitos `01` a `99`
  Ex: `AGR01`
- CRUD completo: criar, listar, editar, ver, eliminar, activar / inactivar
- Contadores automáticos: Total / Activos / Inactivos — actualizam ao activar / inactivar
- Cardinalidade: 1 programa = 1 instituição responsável / 1 instituição = 1 ou vários programas
- Tela `programs.xhtml` (lista) + `program-include.xhtml` (formulário) + `program-view.xhtml` (ver)
- Botões por baixo da grelha: **Adicionar Objectivos** e **Adicionar Indicadores de Resultado**
- Associação Programa ↔ Indicadores de Resultado (`ProgramResultIndicator`)
- Associação Programa ↔ Objectivos

---

## [0.7.0] - 2026-11-26
### Adicionado
#### Indicadores Prioritários
- Entidade `PriorityIndicatorEntity` mapeada para a tabela `priority_indicators`
- Enum `Dimension` com 8 valores:
  Ecossistemas críticos, Áreas de conservação, Espécies ameaçadas e endémicas,
  Espécies invasoras, Poluição e ecossistemas, Conhecimento e dados,
  Fornecimento e orçamento, Género e comunidades
- Indicadores com tipos: **Impacto**, **Resultado** e **Produto**
  com entidades separadas para cada tipo, no modelo clássico
- Tela `priority-indicators.xhtml` com indicadores agrupados por Dimensão
- Accordion por Dimensão — expande ao clicar
- Coluna Dimensão em **bold + bullet**, descrição em peso normal
- CRUD completo de indicadores prioritários

#### Indicadores de Biodiversidade
- Entidade `BiodiversityIndicatorEntity` + `biodiversity-indicator.xhtml`
- Associação Indicador ↔ Unidade de Medida
- Associação Indicador ↔ Pilar / Dimensão

---

## [0.6.0] - 2026-11-24
### Adicionado
#### Instrumentos Estratégicos
- Entidade `StrategicInstrumentEntity` + telas `strategic-instruments.xhtml`
- Padrão `institution-include`: página de lista separada da página de formulário
- Página de lista + página de formulário, usando a página de Sectores como referência
- CRUD completo: criar, listar, editar, ver, eliminar, activar / inactivar
- Associação Instrumento ↔ Instituição / Sector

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
  e não por substring do código do sector
- **Unidade Central:** habilitada se `public_entity = true`, desabilitada e limpa se for `false`
- **Unidade Principal (Main Unit):**
  Entidade `MainUnitEntity` com `id` a iniciar em `100`, código, descrição, `sector_id`
  e campos de lifecycle, associada via `sector_id` a `Sector`
- `IMainUnitRepository` + Impl + `IMainUnitService` + Impl + `MainUnitBean`
- Telas `institutions.xhtml` + `institution.xhtml` + `institution-include.xhtml`
- CRUD completo de instituições com activar / inactivar e contadores automáticos
- Associação Instituição ↔ Sector via Unidade Principal

---

## [0.4.0] - 2026-11-20
### Adicionado
#### Sectores
- Entidade `SectorEntity` com código, sigla (acronym), descrição e estado
- Tela `sector.xhtml` — página de referência para o padrão lista + formulário
- CRUD completo: criar, listar, editar, eliminar, activar / inactivar
- Associação Sector ↔ Instituições via Unidade Principal

---

## [0.3.0] - 2026-11-18
### Adicionado
#### Unidades de Medida
- Entidade `MeasureUnitEntity` + tela `measure-units.xhtml`
- CRUD completo de unidades de medida
- Associação Unidade de Medida ↔ Indicadores

---

## [0.2.0] - 2026-11-15
### Adicionado
#### Pilares
- Entidade `PillarEntity` + tela `pillar.xhtml`
- CRUD completo de pilares
- Pilares como estrutura base para Programas, Subprogramas e Indicadores
- Hero verde no topo das páginas + botões verdes com a classe `institution-create-button`

---

## [0.1.0] - 2026-11-10
### Adicionado
#### Base do Sistema
- Projecto Java / Jakarta Faces + Spring Boot + JPA / Hibernate
- Template principal `main-template.xhtml` com sidebar, header, conteúdo e rodapé
- Template de login com perfil (ADMIN / TEACHER / outros perfis)
- Exibição do utilizador logado (nome / avatar) no **header / topbar**, não no dashboard
- Backing beans com Spring `@Component` + `@Scope("session")` — sem CDI `@Named`
- Entidades sem Lombok, com getters / setters explícitos, variáveis e métodos em inglês
- Relações JPA `LAZY` — listas podem crescer
- `NamedQueries` nas entidades
- Padrão Repository: SQL / JPQL só na camada Repository (`mz.co.sge.repository.impl`)
- Padrão `institution-include`: lista e formulário em páginas separadas
- UI padronizada: hero verde no topo + botões verdes `institution-create-button`
- Menu por perfil / role (ADMIN / TEACHER)
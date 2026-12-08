# 💰 FinanPlane – Controle Financeiro e Previsão de Gastos

![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)
![Java](https://img.shields.io/badge/Java-17-blue)
![MySQL](https://img.shields.io/badge/MySQL-8-orange)
![Versão](https://img.shields.io/badge/vers%C3%A3o-5.0-green)

## 📌 Status do projeto

🚧 **Em desenvolvimento** – Projeto Integrador I do curso Técnico em Desenvolvimento de Sistemas (Senac).
## 🎯 Objetivo do software

O **FinanPlane** é uma aplicação desktop de controle financeiro pessoal. Ele serve para que a pessoa
registre suas receitas e despesas, organize os gastos por categoria, defina limites mensais (orçamentos)
e metas de economia, e acompanhe a saúde das suas finanças por meio de relatórios e de uma
**previsão de gastos** para o mês seguinte, calculada com base no histórico dos últimos meses.

O objetivo é ajudar o usuário a entender para onde vai o dinheiro, evitar gastar além do planejado
e tomar decisões financeiras com mais segurança.

## ⚙️ Funcionalidades do sistema (requisitos)

### Requisitos funcionais

| Código | Requisito funcional |
|---|---|
| RF01 | Cadastrar usuário (nome, e-mail, renda mensal e senha) |
| RF02 | Autenticar usuário por e-mail e senha (senha armazenada com hash SHA-256) |
| RF03 | Editar perfil e alterar senha |
| RF04 | Cadastrar, editar, excluir e listar categorias de receita e de despesa |
| RF05 | Registrar lançamentos (receitas e despesas) com valor, data, categoria e forma de pagamento |
| RF06 | Editar e excluir lançamentos |
| RF07 | Consultar lançamentos com filtros por mês, ano, tipo, categoria e descrição, com totais |
| RF08 | Exibir painel com saldo geral, receitas e despesas do mês e últimos lançamentos |
| RF09 | Definir orçamento (limite mensal) por categoria e acompanhar o percentual utilizado |
| RF10 | Cadastrar metas de economia e acompanhar o progresso |
| RF11 | Gerar relatório mensal com gráfico de despesas por categoria |
| RF12 | Prever receitas, despesas e saldo do próximo mês (média dos últimos 3 meses) |
| RF13 | Exportar os lançamentos do mês para arquivo CSV |

### Requisitos não funcionais

| Código | Requisito não funcional |
|---|---|
| RNF01 | Interface desktop em português, com mensagens de erro claras |
| RNF02 | Arquitetura em camadas: MVC com padrão DAO |
| RNF03 | Acesso ao banco com `PreparedStatement` (proteção contra SQL Injection) |
| RNF04 | Senhas nunca armazenadas em texto puro (hash SHA-256) |
| RNF05 | Validação dos campos antes de gravar no banco |
| RNF06 | Código-fonte versionado no GitHub |

## 🛠️ Tecnologias aplicadas

- **Java 17** – linguagem de programação (orientação a objetos)
- **Java Swing** – interface gráfica desktop
- **JDBC** (MySQL Connector/J) – conexão do Java com o banco de dados
- **MySQL 8** – banco de dados relacional
- **MySQL Workbench** – modelagem e criação do banco
- **Apache NetBeans** (projeto Maven) – IDE de desenvolvimento
- **UML** – diagrama de classes
- **Figma** – protótipo de telas (UX/UI)
- **Git, Git Bash e GitHub** – versionamento de código

## 👩‍💻 Time de desenvolvedores

| Nome | Função | GitHub |
|---|---|---|
| Thayná Souza de Melo | Desenvolvedora (análise, banco de dados, programação e documentação) | [@ThaynaMelo](https://github.com/ThaynaMelo) |

## ▶️ Como executar

1. No MySQL Workbench, abra e execute o script `database/finanplane.sql`
   (cria o banco `finanplane` com dados de teste).
2. Ajuste usuário e senha do MySQL em `src/main/resources/db.properties`, se necessário.
3. No NetBeans: *File > Open Project* → selecione a pasta do projeto.
4. Execute com **F6**. Login de teste: `thayna@finanplane.com` / senha `123456`.

## 📁 Estrutura do projeto

```
finanplane/
├── README.md                     → este arquivo
├── .gitignore                    → arquivos que o Git não versiona (build, NetBeans)
├── pom.xml                       → configuração do projeto (dependência do driver MySQL)
├── database/finanplane.sql       → script do banco + dados de teste
└── src/main/
    ├── resources/db.properties   → dados de acesso ao MySQL
    └── java/br/com/finanplane/
        ├── Main.java             → ponto de entrada
        ├── conexao/              → conexão JDBC
        ├── model/                → classes de domínio
        ├── dao/                  → acesso a dados (CRUD)
        ├── service/              → regra da previsão de gastos
        ├── util/                 → formatação, segurança e sessão
        └── view/                 → telas Swing
```

## 🔀 Versionamento

O projeto é versionado com **Git** e hospedado no **GitHub**. Fluxo usado no desenvolvimento:

```bash
git pull origin main          # atualiza a cópia local
git add .                     # prepara as alterações
git commit -m "mensagem"      # registra a alteração
git push origin main          # envia para o GitHub
```

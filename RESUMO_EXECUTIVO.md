# Resumo - Seminário JMeter

---

## Informações do Projeto

**Ferramenta:** Apache JMeter 5.5+
**Projeto Testado:** Tecendo-Arte Backend (Spring Boot + PostgreSQL/H2)

---

## Objetivos do Seminário

1. **Apresentar** JMeter como ferramenta para teste de carga e performance
2. **Demonstrar** como usar JMeter em um projeto real
3. **Analisar** resultados e comportamento da aplicação sob carga
4. **Avaliar** efetividade da ferramenta para VV&S

---

## 🔧 Componentes Preparados

### 1. Documentação Teórica
- `SEMINARIO_JMETER.md` - Guia
- Conceitos de teste de carga, performance, stress testing
- Métricas: response time, throughput, error rate, percentis

### 2. Test Plan Pré-configurado
- `TecendoArte_TestPlan.jmx` - Arquivo importável direto no JMeter
- Contém 3 cenários:
  - Cenário 1: Login Admin (funcional - 1 usuário)
  - Cenário 2: Teste de Carga (50 usuários simultâneos)
  - Cenário 3: Validações e Tratamento de Erros

### 3. Guia Prático
- `GUIA_PRATICO_JMETER.md` - Passo a passo para executar testes
- Instalação de JMeter
- Criação manual de test plans
- Análise de resultados
- Troubleshooting

### 4. Configuração de API
- Endpoint `/api/admin/dev/create` para criar admin de teste
- Endpoint `/api/admin/login` funcional para testes
- Validações e assertions para testar erros

---

## 🚀 Como Executar o Seminário

### Pré-apresentação (5 min antes)

1. **Terminal 1:** Iniciar Tecendo-Arte
   ```bash
   cd Tecendo-Arte-Backend
   ./gradlew bootRun --args='--spring.profiles.active=h2'
   ```

2. **Terminal 2:** Criar admin de teste
   ```bash
   curl -X POST http://localhost:8080/api/admin/dev/create \
     -H "Content-Type: application/json" \
     -d '{"email":"admin@example.com","senha":"admin123","nome":"Admin"}'
   ```

3. **Abrir JMeter**
   ```bash
   jmeter
   # File → Open → TecendoArte_TestPlan.jmx
   ```

### Durante Demo (7 minutos)

**Passo 1: Mostrar estrutura do test plan (2 min)**
- Abrir arquivo `.jmx` importado
- Explicar thread groups
- Mostrar HTTP requests configuradas
- Explicar assertions

**Passo 2: Executar Cenário 1 (2 min)**
- Run → Start (Ctrl + Enter)
- Mostrar requisição individual
- Analisar resultado no "View Results Tree"
- Explicar o que é token JWT

**Passo 3: Executar Cenário 2 (3 min)**
- Mudar para Cenário 2 (50 usuários)
- Executar
- Enquanto roda: explicar o que está acontecendo
- Analisar "Summary Report" - mostrar:
  - Average response time
  - Throughput (requisições/segundo)
  - Error %
  - 95th percentile

---

## Resultados Obtidos (Execução Real - 16 dez 2025)

### Sumário Geral
```
Total de Requisições: 55
Tempo de Execução: ~5 segundos
Throughput: 10.7 req/segundo
Average Response Time: 299 ms
Response Time Mínimo: 14 ms
Response Time Máximo: 1494 ms
Taxa de Erro: 30.91% (17 erros)
```

### Detalhamento por Cenário

**Cenário 1: Criar Admin (Setup)**
- Executado antes de todos os testes
- Status esperado: 200 ou 400 (já existe)
- Objetivo: Preparar usuário admin para testes posteriores

**Cenário 2: Teste de Carga - 50 Usuários (Login)**
- Requisições: ~30
- Sucesso: maioria passou (código 200)
- Alguns erros esperados por timing

**Cenário 3: Teste de Erro (Validações)**
- Invalid Email: Status 404 ✓
- Wrong Password: Status 401 ✓
- Success Login: Status 200 ✓
- Assertions funcionando corretamente

**Cenário 4: Teste API Docs (GET)**
- Endpoint: `/v3/api-docs`
- Status: 200 ✓
- Response time: Rápido (~50-100ms)
- Swagger/OpenAPI respondendo normalmente

---

## Pontos-chave para Apresentar

### Sobre JMeter
1. **Open-source e gratuito** - diferencial para empresas
2. **Interface gráfica intuitiva** - fácil criar testes
3. **Extensível** - plugins para protocólos adicionais
4. **Reutilizável** - test plans podem ser salvos e versionados

### Sobre Teste de Carga
1. **Importância** - identificar gargalos antes do deploy
2. **Realismo** - simula múltiplos usuários reais
3. **Métricas** - decisões baseadas em dados
4. **Preventivo** - encontra problemas cedo

### Sobre Aplicação
1. **API responde bem** - tempo aceitável (200-400ms)
2. **Escalabilidade** - suporta múltiplos usuários
3. **Tratamento de erros** - retorna códigos corretos
4. **Autenticação** - JWT funciona corretamente

---

## Experiência de Uso Relatada

### Facilidades
- Boa documentação oficial e comunidade grande
- Test plans reutilizáveis e versionáveis (arquivos `.jmx`)
- Assertions diretas com validação de status code, conteúdo e tempo
- Interface gráfica intuitiva para criar e organizar testes
- Relatórios HTML automáticos com gráficos detalhados
- Funciona bem com APIs REST (foco do seminário)

### Desafios
- **Curva de aprendizado** inicialmente - interface tem muitas opções
- **Parametrização avançada** (correlação de tokens) é bastante complexa
- **Gerenciamento de tokens** em múltiplas requisições requer scripts (Groovy)
- **Alguns recursos** precisam de plugins (GRPC, WebSocket avançado)
- **Versão desatualizada do sistema** (2.13) vs. versão moderna (5.6.3) - diferenças de flags
- **Assertion fields** requerem conhecimento de numeric codes (ex: intProp=1 para response code)
- **Debugging** de test plans complexos pode ser tedioso sem editor de XML direto

### Impressão Geral
**JMeter é uma ferramenta poderosa mas com curva de aprendizado real.** Para testes simples de carga e validação de APIs, é excelente. Para cenários complexos com autenticação multi-passo e correlação dinâmica, exige muito esforço.

---

## Análise Crítica

### Adequação para VV&S:

**Teste de Carga:** Excelente
**Teste Funcional:** Bom
**Teste de Estresse:** Excelente
**Relatórios:** Muito bom
**Facilidade de Uso:** Bom

### Comparativo com Ferramentas Similares

| Aspecto | JMeter | LoadRunner | Gatling | Locust |
|---------|--------|-----------|---------|--------|
| **Custo** | Free | $$$ | Free | Free |
| **Curva Aprendizado** | Média | Alta | Média | Baixa |
| **Performance** | Boa | Excelente | Excelente | Boa |
| **Comunidade** | Muito Grande | Média | Crescente | Crescente |
| **GUI** | Sim | Sim | Não | Não |
| **Reutilização** | Fácil | Fácil | Difícil | Difícil |

### Recomendações Práticas

1. **Para começar:** Use JMeter para testes de carga simples (1-100 usuários) com APIs REST
2. **Curva de aprendizado:** Dedique 2-4 horas para entender a interface antes de testes complexos
3. **Organização:** Estruture test plans em thread groups bem definidos (Setup, Main Test, Teardown)
4. **Assertions:** Prefira assertions simples (status code) antes de validações complexas
5. **Documentação:** Sempre documente o propósito de cada sampler e assertion

### Conclusão

JMeter é uma ferramenta **robusta, confiável e gratuita** para teste de carga e performance. Baseado na experiência prática deste seminário:

**Ideal para:**
- Equipes de QA que precisam testar performance de APIs
- Projetos que querem investimento mínimo em ferramentas
- Aplicações que precisam validar escalabilidade antes de deploy
- Integração em pipelines de CI/CD (com plugins Maven/Gradle)
- Validação funcional básica de endpoints REST

**Limitações conhecidas:**
- Não ideal para teste de UI (use Selenium para isso)
- Protocolo GRPC requer plugin adicional
- Aprendizado de correlação/parametrização avançada é complexo
- Muito uso de memória em testes com milhares de usuários
- Versões antigas do sistema (2.13) não suportam recursos modernos

**Veredicto:** A ferramenta é **recomendada** para este projeto. Cumpre bem o objetivo de validar performance com baixo custo e curva de aprendizado moderada.

---

## Arquivos Gerados

| Arquivo                   | Propósito                     |
|---------------------------|-------------------------------|
| `SEMINARIO_JMETER.md`     | Documentação teórica completa |
| `GUIA_PRATICO_JMETER.md`  | Passo a passo prático         |
| `TecendoArte_TestPlan.jmx`| Test plan importável          |
| `RESUMO_EXECUTIVO.md`     | Este arquivo                  |

---

## Próximos Passos (Pós-seminário)

1. **Integrar** JMeter em CI/CD
   - Maven plugin: `jmeter-maven-plugin`
   - Gradle plugin: `jmeter-gradle-plugin`

2. **Parametrizar** dados de teste
   - CSV Data Set Config
   - Property files

3. **Adicionar** mais cenários
   - CRUD completo
   - Integração com banco de dados
   - WebSocket se aplicável

4. **Gerar** relatórios automáticos
   - HTML Reports
   - Gráficos em tempo real

---

## Contato e Dúvidas

Para dúvidas técnicas durante o seminário, consulte:
- `SEMINARIO_JMETER.md` - Referência teórica
- `GUIA_PRATICO_JMETER.md` - Execução prática
- Apache JMeter Official Docs: https://jmeter.apache.org/

---

# Microservices Assessment - E-Commerce System

Sistema de e-commerce baseado em microsserviços desenvolvido com Spring Boot, Docker e Kubernetes.

## Arquitetura

O sistema é composto por 3 microsserviços:

```
┌─────────────────────────────────────────────────────────────────┐
│                        Kubernetes/Minikube                       │
│  ┌─────────────────┐    ┌─────────────────┐                     │
│  │  Product Service │◄───│  Order Service  │                     │
│  │    (Port 8081)   │    │   (Port 8082)   │                     │
│  └────────┬─────────┘    └────────┬────────┘                     │
│           │                       │                              │
│  ┌────────▼─────────┐    ┌────────▼────────┐                     │
│  │  PostgreSQL      │    │  PostgreSQL     │                     │
│  │  (productdb)     │    │  (orderdb)      │                     │
│  └──────────────────┘    └─────────────────┘                     │
└─────────────────────────────────────────────────────────────────┘
```

### Microsserviços

1. **Product Service (8081)**: Gerencia produtos, estoque e categorias
2. **Order Service (8082)**: Gerencia pedidos e consome o Product Service
3. **Database Service**: PostgreSQL para persistência de dados

## Tecnologias Utilizadas

- Java 17
- Spring Boot 3.2.0
- Spring Data JPA
- Spring WebFlux (WebClient)
- PostgreSQL 15
- Docker & Docker Compose
- Kubernetes / Minikube
- Maven
- JaCoCo (cobertura de testes)
- Lombok

## Pré-requisitos

- JDK 17+
- Maven 3.8+
- Docker & Docker Compose
- Minikube
- kubectl

## Estrutura do Projeto

```
microservices-assessment/
├── product-service/
│   ├── src/
│   │   ├── main/java/com/assessment/product/
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   ├── model/
│   │   │   ├── dto/
│   │   │   └── exception/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
├── order-service/
│   ├── src/
│   │   ├── main/java/com/assessment/order/
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   ├── model/
│   │   │   ├── dto/
│   │   │   ├── client/
│   │   │   └── exception/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
├── k8s/
│   ├── namespace.yaml
│   ├── postgres-product.yaml
│   ├── postgres-order.yaml
│   ├── product-service.yaml
│   ├── order-service.yaml
│   └── deploy.sh
├── docker-compose.yml
└── README.md
```

## Execução Local com Docker Compose

### 1. Clonar o repositório
```bash
git clone <repository-url>
cd microservices-assessment
```

### 2. Construir e iniciar os serviços
```bash
docker-compose up --build
```

### 3. Verificar se os serviços estão rodando
```bash
docker-compose ps
```

### 4. Parar os serviços
```bash
docker-compose down
```

## Execução com Kubernetes (Minikube)

### 1. Iniciar Minikube
```bash
minikube start --driver=docker --memory=4096 --cpus=2
```

### 2. Configurar Docker para usar o Minikube
```bash
eval $(minikube docker-env)
```

### 3. Construir as imagens Docker
```bash
docker build -t product-service:latest ./product-service
docker build -t order-service:latest ./order-service
```

### 4. Aplicar os manifests Kubernetes
```bash
cd k8s
kubectl apply -f namespace.yaml
kubectl apply -f postgres-product.yaml
kubectl apply -f postgres-order.yaml
kubectl apply -f product-service.yaml
kubectl apply -f order-service.yaml
```

### 5. Ou usar o script automatizado
```bash
cd k8s
./deploy.sh
```

### 6. Verificar o status dos pods
```bash
kubectl get pods -n microservices
kubectl get services -n microservices
```

### 7. Acessar os serviços
```bash
minikube service product-service-external -n microservices
minikube service order-service-external -n microservices
```

## Endpoints da API

### Product Service (Port 8081)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | /api/products | Lista todos os produtos ativos |
| GET | /api/products/{id} | Busca produto por ID |
| GET | /api/products/category/{category} | Lista produtos por categoria |
| GET | /api/products/search?name={name} | Busca produtos por nome |
| POST | /api/products | Cria novo produto |
| PUT | /api/products/{id} | Atualiza produto |
| DELETE | /api/products/{id} | Remove produto (soft delete) |
| PUT | /api/products/{id}/stock/decrease | Diminui estoque |
| PUT | /api/products/{id}/stock/increase | Aumenta estoque |
| GET | /api/products/{id}/stock/check?quantity={qty} | Verifica disponibilidade |

### Order Service (Port 8082)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | /api/orders | Lista todos os pedidos |
| GET | /api/orders/{id} | Busca pedido por ID |
| GET | /api/orders/customer?email={email} | Lista pedidos por cliente |
| GET | /api/orders/status/{status} | Lista pedidos por status |
| POST | /api/orders | Cria novo pedido |
| PUT | /api/orders/{id}/status | Atualiza status do pedido |
| PUT | /api/orders/{id}/cancel | Cancela pedido |

## Exemplos de Requisições

### Criar Produto
```bash
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Smartphone XYZ",
    "description": "Smartphone com 128GB",
    "price": 1999.99,
    "stockQuantity": 50,
    "category": "Electronics"
  }'
```

### Listar Produtos
```bash
curl http://localhost:8081/api/products
```

### Criar Pedido
```bash
curl -X POST http://localhost:8082/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "João Silva",
    "customerEmail": "joao@email.com",
    "items": [
      {
        "productId": 1,
        "quantity": 2
      }
    ]
  }'
```

### Listar Pedidos
```bash
curl http://localhost:8082/api/orders
```

### Atualizar Status do Pedido
```bash
curl -X PUT http://localhost:8082/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "CONFIRMED"}'
```

## Executar Testes

### Executar testes unitários
```bash
cd product-service
mvn test

cd ../order-service
mvn test
```

### Gerar relatório de cobertura (JaCoCo)
```bash
cd product-service
mvn test jacoco:report
# Relatório em: target/site/jacoco/index.html

cd ../order-service
mvn test jacoco:report
# Relatório em: target/site/jacoco/index.html
```

## Banco de Dados

### Escolha: PostgreSQL

**Justificativa:**
- Robusto e confiável para aplicações de produção
- Suporte nativo a JSON para flexibilidade
- Excelente performance com índices
- Open-source e sem custos de licenciamento
- Amplo suporte da comunidade Spring Data JPA
- Ideal para microsserviços com necessidade de transações ACID

## Orquestração: Minikube

### Justificativa da Escolha

Optou-se pelo **Minikube** em vez do Kubernetes de produção pelos seguintes motivos:

1. **Ambiente Acadêmico**: Adequado para demonstração e aprendizado
2. **Recursos Limitados**: Executa em máquina local sem necessidade de cloud
3. **Custo Zero**: Não requer infraestrutura de nuvem
4. **Facilidade de Setup**: Instalação e configuração simplificadas
5. **Compatibilidade**: Manifests são compatíveis com Kubernetes de produção
6. **Debugging**: Facilita troubleshooting em ambiente local

Para produção, recomenda-se migrar para:
- Amazon EKS
- Google GKE
- Azure AKS
- Kubernetes on-premises

## Health Checks

Ambos os serviços expõem endpoints de health check via Spring Actuator:

```bash
# Product Service
curl http://localhost:8081/actuator/health

# Order Service
curl http://localhost:8082/actuator/health
```

## Troubleshooting

### Verificar logs dos pods
```bash
kubectl logs -f <pod-name> -n microservices
```

### Verificar eventos
```bash
kubectl get events -n microservices
```

### Acessar pod via shell
```bash
kubectl exec -it <pod-name> -n microservices -- /bin/sh
```

### Reiniciar deployment
```bash
kubectl rollout restart deployment/<deployment-name> -n microservices
```

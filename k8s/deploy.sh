#!/bin/bash

echo "=========================================="
echo "Deploying Microservices to Minikube"
echo "=========================================="

echo "1. Starting Minikube..."
minikube start --driver=docker --memory=4096 --cpus=2

echo "2. Setting Docker environment to Minikube..."
eval $(minikube docker-env)

echo "3. Building Docker images..."
cd ..
docker build -t product-service:latest ./product-service
docker build -t order-service:latest ./order-service
cd k8s

echo "4. Creating namespace..."
kubectl apply -f namespace.yaml

echo "5. Deploying PostgreSQL databases..."
kubectl apply -f postgres-product.yaml
kubectl apply -f postgres-order.yaml

echo "6. Waiting for databases to be ready..."
kubectl wait --for=condition=ready pod -l app=postgres-product -n microservices --timeout=120s
kubectl wait --for=condition=ready pod -l app=postgres-order -n microservices --timeout=120s

echo "7. Deploying microservices..."
kubectl apply -f product-service.yaml
kubectl apply -f order-service.yaml

echo "8. Waiting for services to be ready..."
kubectl wait --for=condition=ready pod -l app=product-service -n microservices --timeout=180s
kubectl wait --for=condition=ready pod -l app=order-service -n microservices --timeout=180s

echo "=========================================="
echo "Deployment completed!"
echo "=========================================="

echo ""
echo "To access the services, run:"
echo "  minikube service product-service-external -n microservices"
echo "  minikube service order-service-external -n microservices"
echo ""
echo "Or get the URLs with:"
echo "  minikube service product-service-external -n microservices --url"
echo "  minikube service order-service-external -n microservices --url"
echo ""
echo "To check the status:"
echo "  kubectl get pods -n microservices"
echo "  kubectl get services -n microservices"

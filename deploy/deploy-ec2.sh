#!/bin/bash

# TicketFest Backend AWS Deployment Script
# EC2에 Docker 컨테이너로 배포

set -e

# Configuration
APP_NAME="ticketfest-backend"
CONTAINER_NAME="ticketfest-backend"
PORT="8282"
IMAGE_NAME="ghcr.io/${GITHUB_REPOSITORY:-your-username/ticketfest-backend}"
IMAGE_TAG="latest"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Logging functions
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if Docker is installed
check_docker() {
    if ! command -v docker &> /dev/null; then
        log_error "Docker is not installed. Please install Docker first."
        exit 1
    fi
    log_info "Docker is installed"
}

# Pull latest image
pull_image() {
    log_info "Pulling latest image: ${IMAGE_NAME}:${IMAGE_TAG}"
    docker pull ${IMAGE_NAME}:${IMAGE_TAG}
}

# Stop and remove existing container
stop_container() {
    log_info "Stopping existing container..."
    docker stop ${CONTAINER_NAME} 2>/dev/null || true
    docker rm ${CONTAINER_NAME} 2>/dev/null || true
}

# Run new container
run_container() {
    log_info "Starting new container..."
    
    # Environment variables
    ENV_VARS=""
    if [ -n "${DB_HOST}" ]; then
        ENV_VARS="${ENV_VARS} -e DB_HOST=${DB_HOST}"
    fi
    if [ -n "${DB_NAME}" ]; then
        ENV_VARS="${ENV_VARS} -e DB_NAME=${DB_NAME}"
    fi
    if [ -n "${DB_USERNAME}" ]; then
        ENV_VARS="${ENV_VARS} -e DB_USERNAME=${DB_USERNAME}"
    fi
    if [ -n "${DB_PASSWORD}" ]; then
        ENV_VARS="${ENV_VARS} -e DB_PASSWORD=${DB_PASSWORD}"
    fi
    if [ -n "${JWT_SECRET}" ]; then
        ENV_VARS="${ENV_VARS} -e JWT_SECRET=${JWT_SECRET}"
    fi
    
    docker run -d \
        --name ${CONTAINER_NAME} \
        --restart unless-stopped \
        -p ${PORT}:${PORT} \
        -e SPRING_PROFILES_ACTIVE=prod \
        ${ENV_VARS} \
        ${IMAGE_NAME}:${IMAGE_TAG}
}

# Health check
health_check() {
    log_info "Performing health check..."
    sleep 30  # Wait for application to start
    
    max_attempts=10
    attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        if curl -f http://localhost:${PORT}/actuator/health > /dev/null 2>&1; then
            log_info "✅ Application is healthy!"
            return 0
        fi
        
        log_warn "Health check attempt $attempt/$max_attempts failed. Retrying in 10 seconds..."
        sleep 10
        ((attempt++))
    done
    
    log_error "❌ Health check failed after $max_attempts attempts"
    return 1
}

# Show container logs
show_logs() {
    log_info "Container logs:"
    docker logs ${CONTAINER_NAME}
}

# Main deployment process
main() {
    log_info "Starting ${APP_NAME} deployment..."
    
    check_docker
    pull_image
    stop_container
    run_container
    
    if health_check; then
        log_info "🎉 Deployment completed successfully!"
        log_info "Application is running at http://localhost:${PORT}"
    else
        log_error "❌ Deployment failed!"
        show_logs
        exit 1
    fi
}

# Run main function
main "$@"
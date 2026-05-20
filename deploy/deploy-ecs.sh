#!/bin/bash

# ECS Deployment Script for TicketFest Backend
# AWS ECS Fargate에 배포

set -e

# Configuration
REGION="${AWS_REGION:-ap-northeast-2}"
CLUSTER_NAME="ticketfest-cluster"
SERVICE_NAME="ticketfest-backend"
TASK_FAMILY="ticketfest-backend-task"
CONTAINER_NAME="ticketfest-backend"
IMAGE_NAME="ghcr.io/${GITHUB_REPOSITORY:-your-username/ticketfest-backend}"
IMAGE_TAG="${IMAGE_TAG:-latest}"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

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

# Check AWS CLI is installed
check_aws_cli() {
    if ! command -v aws &> /dev/null; then
        log_error "AWS CLI is not installed. Please install AWS CLI first."
        exit 1
    fi
    log_info "AWS CLI is installed"
}

# Update ECS task definition
update_task_definition() {
    log_info "Updating ECS task definition..."
    
    # Get current task definition
    CURRENT_TASK_DEF=$(aws ecs describe-task-definition \
        --task-definition ${TASK_FAMILY} \
        --region ${REGION})
    
    # Create new task definition with updated image
    NEW_TASK_DEF=$(echo ${CURRENT_TASK_DEF} | \
        jq '.taskDefinition | .containerDefinitions[0].image = "'"${IMAGE_NAME}:${IMAGE_TAG}"'" | .family = "'"${TASK_FAMILY}"'" | .requiresCompatibilities = ["FARGATE"] | .networkMode = "awsvpc" | .cpu = 256 | .memory = 512')
    
    # Register new task definition
    NEW_REVISION=$(aws ecs register-task-definition \
        --cli-input-json "${NEW_TASK_DEF}" \
        --region ${REGION} | \
        jq '.taskDefinition.revision')
    
    log_info "New task definition revision: ${NEW_REVISION}"
    echo ${NEW_REVISION}
}

# Update ECS service
update_service() {
    local new_revision=$1
    
    log_info "Updating ECS service..."
    
    aws ecs update-service \
        --cluster ${CLUSTER_NAME} \
        --service ${SERVICE_NAME} \
        --task-definition ${TASK_FAMILY}:${new_revision} \
        --region ${REGION}
    
    log_info "Service update initiated"
}

# Wait for deployment to complete
wait_for_deployment() {
    log_info "Waiting for deployment to complete..."
    
    aws ecs wait services-stable \
        --cluster ${CLUSTER_NAME} \
        --services ${SERVICE_NAME} \
        --region ${REGION}
    
    log_info "✅ Deployment completed successfully!"
}

# Get service URL
get_service_url() {
    log_info "Getting service URL..."
    
    # Get load balancer DNS name
    LB_DNS=$(aws elbv2 describe-load-balancers \
        --names ${CLUSTER_NAME}-lb \
        --region ${REGION} | \
        jq -r '.LoadBalancers[0].DNSName')
    
    if [ -n "$LB_DNS" ] && [ "$LB_DNS" != "null" ]; then
        log_info "🌐 Application is available at: http://${LB_DNS}"
    else
        log_warn "Could not retrieve load balancer DNS name"
    fi
}

# Main deployment process
main() {
    log_info "Starting ECS deployment for ${SERVICE_NAME}..."
    
    check_aws_cli
    
    NEW_REVISION=$(update_task_definition)
    update_service ${NEW_REVISION}
    wait_for_deployment
    get_service_url
    
    log_info "🎉 ECS deployment completed successfully!"
}

# Run main function
main "$@"
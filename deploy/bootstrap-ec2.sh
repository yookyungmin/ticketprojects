#!/bin/bash

set -euo pipefail

APP_ROOT="${APP_ROOT:-$HOME/apps/ticketProject}"
BACKEND_DIR="${APP_ROOT}/backend"

echo "[1/5] Installing Docker and prerequisites"
sudo apt update
sudo apt install -y docker.io curl

echo "[2/5] Enabling Docker service"
sudo systemctl enable docker
sudo systemctl start docker

echo "[3/5] Installing Docker Compose plugin if missing"
if ! docker compose version >/dev/null 2>&1; then
  sudo mkdir -p /usr/local/lib/docker/cli-plugins
  sudo curl -SL "https://github.com/docker/compose/releases/download/v2.24.7/docker-compose-linux-x86_64" \
    -o /usr/local/lib/docker/cli-plugins/docker-compose
  sudo chmod +x /usr/local/lib/docker/cli-plugins/docker-compose
fi

echo "[4/5] Preparing deployment directories"
mkdir -p "${APP_ROOT}"
mkdir -p "${BACKEND_DIR}"

echo "[5/5] Granting current user Docker access"
sudo usermod -aG docker "$USER" || true

cat <<EOF

EC2 bootstrap complete.

Next steps:
1. Reconnect to the server so Docker group changes apply.
2. Create ${BACKEND_DIR} if your deploy workflow has not run yet.
3. Push to main or trigger the GitHub Actions workflow manually.

EOF

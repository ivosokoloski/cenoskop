#!/usr/bin/env bash
# One-time setup of the demo VM (docs/plan.md, step 9). Runs as root through `az vm run-command`.
# Safe to run again.
set -euo pipefail
export DEBIAN_FRONTEND=noninteractive

# Docker and the compose plugin, from Ubuntu's own package repository.
apt-get update -q
apt-get install -y -q docker.io docker-compose-v2
systemctl enable --now docker

# 2 GB of swap: the VM has only about 1 GB of memory.
if [ ! -f /swapfile ]; then
  fallocate -l 2G /swapfile
  chmod 600 /swapfile
  mkswap /swapfile
  swapon /swapfile
  echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi

docker --version
docker compose version
free -h

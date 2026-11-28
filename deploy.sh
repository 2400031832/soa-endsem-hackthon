#!/bin/bash
set -e
echo "=== Fixing Docker permissions ==="
sudo chmod 666 /var/run/docker.sock

echo "=== Navigating to project ==="
cd /home/ec2-user/soa-endsem-hackthon

echo "=== Building and starting all services ==="
docker compose build --parallel 1
docker compose up -d

echo "=== Status ==="
docker compose ps
echo "=== DONE! Services starting at http://44.223.65.200:8761 ==="

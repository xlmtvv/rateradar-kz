#!/bin/sh
# Copies backend/ to the server and restarts the service.
# Run from the project folder:  sh backend/deploy/deploy.sh
# The nginx config and the certificate are set up once, see README.md → Backend.
set -e
HOST=${RATERADAR_HOST:-bastaxi-test}

COPYFILE_DISABLE=1 tar --no-xattrs -czf - --exclude __pycache__ backend | ssh "$HOST" '
    set -e
    sudo mkdir -p /opt/rateradar
    sudo tar -xzf - -C /opt/rateradar
    sudo cp /opt/rateradar/backend/deploy/rateradar.service /etc/systemd/system/rateradar.service
    sudo systemctl daemon-reload
    sudo systemctl enable rateradar >/dev/null 2>&1
    sudo systemctl restart rateradar
    sleep 2
    systemctl is-active rateradar
'
echo "Deployed. Check: curl https://rateradar-213-155-21-106.sslip.io/health"

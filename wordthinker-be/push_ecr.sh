REPOSITORY="${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com"

#!/bin/bash

set -euo pipefail

aws ecr get-login-password --region "$REGION" | docker login --username AWS --password-stdin "$REPOSITORY"

docker build -t "${IMAGE}:latest" .

docker tag "${IMAGE}:latest" "${REPOSITORY}/${ECR_TAG}"

docker push "${REPOSITORY}/${ECR_TAG}"
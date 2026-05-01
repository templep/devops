  docker run --rm \
    -e SONAR_HOST_URL="http://host.docker.internal:9000" \
    -e SONAR_TOKEN="sqp_6d5fb09b1103ca525a53a7d4b884f4693cad58cb" \
    -v "$(pwd):/usr/src" \
    sonarsource/sonar-scanner-cli \
    -Dsonar.projectKey=pr-devops \
    -Dsonar.sources=. \
    -Dsonar.scm.disabled=true \

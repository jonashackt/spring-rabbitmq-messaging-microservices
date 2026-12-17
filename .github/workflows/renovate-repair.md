---
name: renovate-repair
description: Repair red Renovate pull requests
on:
  bots: ["renovate[bot]", "renovate-repair[bot]"]
  workflow_run:
    workflows: ["build"]
    types: [completed]
    branches: ["renovate/**"]
if: ${{ github.event.workflow_run.conclusion == 'failure' }}
concurrency:
  group: "gh-aw-${{ github.workflow }}-${{ github.event.workflow_run.head_branch || github.run_id }}-${{ github.event.workflow_run.conclusion }}"
  cancel-in-progress: true
permissions:
  contents: read
  issues: read
  pull-requests: read
  actions: read
timeout-minutes: 30
max-ai-credits: 600
engine:
  id: claude
  model-catalog: false
  env:
    ANTHROPIC_BASE_URL: https://router.eu.requesty.ai
network:
  allowed:
    - java
tools:
  bash:
    - "mvn:*"
skills:
  - jonashackt/renovate-repair/skills/dependency-upgrade-repair@experiment-migrations
imports:
  - uses: jonashackt/renovate-repair/shared/renovate-repair.md@experiment-migrations
    with:
      stack: maven
      migrations: majors
      build_cmd: mvn package --batch-mode --no-transfer-progress
      app_description: a Spring Boot Maven multi-module application (RabbitMQ microservices)
      protected_excludes: ["/pom.xml", "/weatherbackend/pom.xml", "/weatherservice/pom.xml", "/weathershare/pom.xml"]
---

# Renovate repair

Repair the failing Renovate pull request as described in the imported instructions.

#!/usr/bin/env bash
# Publish this exact local history as real GitHub PRs. No force pushes or global account changes.
# Run only after all phases and local main are committed.
set -euo pipefail
cd "$(dirname "$0")/.."
OWNER=parsashahkar21
REPO=software-design-todo-midterm
TARGET="$OWNER/$REPO"
BRANCHES=(phase/01-domain phase/02-initial phase/03-layered phase/04-uml phase/05-git phase/06-delivery)
TITLES=("Design domain" "Implement initial CLI" "Refactor layered architecture" "Draw UML diagrams" "Configure Git and verification" "Prepare final delivery")
command -v gh >/dev/null
[[ -z "$(git status --porcelain)" ]] || { echo "Working tree must be clean"; exit 1; }
for branch in main develop "${BRANCHES[@]}"; do git show-ref --verify --quiet "refs/heads/$branch"; done
INIT="$(git rev-list --max-parents=0 main)"
[[ "$(echo "$INIT" | wc -l | tr -d ' ')" == 1 ]] || { echo "Expected a single initial commit"; exit 1; }
# Prefer the named account rather than whoever happens to be globally active.
export GH_TOKEN="$(gh auth token -h github.com -u "$OWNER")"
[[ -n "$GH_TOKEN" && "$(gh api user --jq .login)" == "$OWNER" ]] || { echo "Expected GitHub login $OWNER"; exit 1; }
if ! gh repo view "$TARGET" --json nameWithOwner --jq .nameWithOwner >/dev/null 2>&1; then
    gh repo create "$TARGET" --private --description "Individual Java To Do List software design midterm"
fi
[[ "$(gh repo view "$TARGET" --json nameWithOwner --jq .nameWithOwner)" == "$TARGET" ]] || { echo "Repository mismatch"; exit 1; }
URL="https://github.com/$TARGET.git"
if git remote get-url origin >/dev/null 2>&1; then
    [[ "$(git remote get-url origin)" == "$URL" ]] || { echo "origin points elsewhere; refusing"; exit 1; }
else
    git remote add origin "$URL"
fi
g() { git -c credential.helper= -c 'credential.helper=!gh auth git-credential' "$@"; }
g fetch origin --prune
# On a new repository seed main and develop from the original initialization commit.
# On reruns verify that the remote belongs to this project before any writes.
for branch in main develop; do
    if git show-ref --verify --quiet "refs/remotes/origin/$branch"; then
        git merge-base --is-ancestor "$INIT" "origin/$branch" || { echo "Unrelated remote $branch; refusing"; exit 1; }
    else
        g push origin "$INIT:refs/heads/$branch"
    fi
done
gh repo edit "$TARGET" --default-branch main --enable-merge-commit=true
for index in "${!BRANCHES[@]}"; do
    branch="${BRANCHES[$index]}"
    title="${TITLES[$index]}"
    g push origin "$branch:refs/heads/$branch"
    number="$(gh pr list -R "$TARGET" --base develop --head "$branch" --state all --json number,state --jq 'map(select(.state != "CLOSED")) | .[0].number // empty')"
    if [[ -z "$number" ]]; then
        gh pr create -R "$TARGET" --base develop --head "$branch" --title "$title" --body "Individual midterm: $title. See the committed implementation and documentation."
        number="$(gh pr list -R "$TARGET" --base develop --head "$branch" --state open --json number --jq '.[0].number')"
    fi
    state="$(gh pr view "$number" -R "$TARGET" --json state --jq .state)"
    if [[ "$state" != MERGED ]]; then
        gh pr merge "$number" -R "$TARGET" --merge --subject "chore: integrate $branch"
    fi
    [[ "$(gh pr view "$number" -R "$TARGET" --json state --jq .state)" == MERGED ]]
done
number="$(gh pr list -R "$TARGET" --base main --head develop --state all --json number,state --jq 'map(select(.state != "CLOSED")) | .[0].number // empty')"
if [[ -z "$number" ]]; then
    gh pr create -R "$TARGET" --base main --head develop --title "Deliver individual midterm" --body "Merge the completed Java project, UML source, report and tests into main."
    number="$(gh pr list -R "$TARGET" --base main --head develop --state open --json number --jq '.[0].number')"
fi
if [[ "$(gh pr view "$number" -R "$TARGET" --json state --jq .state)" != MERGED ]]; then
    gh pr merge "$number" -R "$TARGET" --merge --subject "chore: release final midterm"
fi
g fetch origin --prune
git diff --exit-code main origin/main
gh pr list -R "$TARGET" --state merged --limit 20
echo "Verified repository and main: https://github.com/$TARGET"
